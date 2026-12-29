package com.daqem.uilib.gui;

import com.daqem.uilib.api.component.IComponent;
import com.daqem.uilib.api.screen.IScreenAccessor;
import com.daqem.uilib.gui.component.InputComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.PreeditEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Opt-in layer stack. Last pushed paints last. Modal layers isolate focus, narration and input. */
public class LayeredScreen extends AbstractScreen {
    public enum Mode { FLOATING, MODAL, POPUP }
    private record Layer(IComponent root, Mode mode, GuiEventListener previous) {}
    private final List<Layer> layers = new ArrayList<>();
    private GuiEventListener capture;
    private GuiEventListener pressed;
    private int button;

    public LayeredScreen(Component title) {
        super(title);
    }

    public void push(IComponent root, Mode mode) {
        root.updateParentPosition(0, 0, width, height);
        layers.add(new Layer(root, mode, pressed != null ? pressed : getFocused()));
        if (mode != Mode.FLOATING) {
            cancelCapture();
            setFocused(null);
            var path = nextFocusPath(new FocusNavigationEvent.TabNavigation(true));
            if (path != null) changeFocus(path);
        }
    }

    public boolean pop() {
        if (layers.isEmpty()) return false;
        Layer layer = layers.removeLast();
        cancelCapture();
        var remaining = children();
        if (layer.mode != Mode.FLOATING || !remaining.contains(getFocused())) {
            setFocused(layer.previous != null && remaining.contains(layer.previous) ? layer.previous : null);
        }
        return true;
    }

    /** True when a modal or popup owns keyboard and pointer input. */
    public boolean hasModal() { return barrier() >= 0; }

    @Override public void clear() { clearWidgets(); }

    private void cancelCapture() {
        if (capture instanceof InputComponent input) input.cancelPointer();
        releaseCapture();
    }

    private void releaseCapture() {
        capture = null;
        setDragging(false);
    }

    @Override protected void clearWidgets() {
        layers.clear();
        cancelCapture();
        setFocused(null);
        super.clearWidgets();
    }

    private int barrier() {
        for (int i = layers.size() - 1; i >= 0; i--) {
            if (layers.get(i).mode != Mode.FLOATING) return i;
        }
        return -1;
    }

    @Override public List<? extends GuiEventListener> children() {
        var result = new ArrayList<GuiEventListener>();
        int barrier = barrier();
        if (barrier < 0 && this instanceof IScreenAccessor accessor) {
            for (var renderable : accessor.uilib$getRenderables()) {
                if (renderable instanceof IComponent root) result.addAll(InputComponent.listeners(List.of(root)));
                else if (renderable instanceof GuiEventListener listener) result.add(listener);
            }
            for (var child : accessor.uilib$getChildren()) if (!result.contains(child)) result.add(child);
        }
        for (int i = Math.max(0, barrier); i < layers.size(); i++) {
            result.addAll(InputComponent.listeners(List.of(layers.get(i).root)));
        }
        return result;
    }

    @Override public Optional<GuiEventListener> getChildAt(double x, double y) {
        for (var child : children().reversed()) if (child.isMouseOver(x, y)) return Optional.of(child);
        return Optional.empty();
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        if (capture != null) return true;
        var target = getChildAt(e.x(), e.y()).orElse(null);
        if (!layers.isEmpty() && layers.getLast().mode == Mode.POPUP) {
            IComponent root = layers.getLast().root;
            if (e.x() < root.getTotalX() || e.x() >= root.getTotalX() + root.getWidth()
                    || e.y() < root.getTotalY() || e.y() >= root.getTotalY() + root.getHeight()) return pop();
        }
        boolean handled = false;
        if (target != null) {
            pressed = target.shouldTakeFocusAfterInteraction() ? target : null;
            try {
                handled = target.mouseClicked(e, twice);
            } finally {
                pressed = null;
            }
        }
        if (handled) {
            // Callbacks can replace the entire UI, including the target, synchronously.
            if (children().contains(target)) {
                if (target.shouldTakeFocusAfterInteraction()) setFocused(target);
                capture = target;
                button = e.button();
                setDragging(true);
            }
            return true;
        }
        if (target == null && barrier() < 0) setFocused(null);
        return barrier() >= 0;
    }

    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (capture != null && e.button() == button && children().contains(capture)) {
            capture.mouseDragged(e, dx, dy);
            return true;
        }
        return barrier() >= 0;
    }

    @Override public boolean mouseReleased(MouseButtonEvent e) {
        if (capture != null && e.button() == button) {
            var target = capture;
            releaseCapture();
            if (children().contains(target)) target.mouseReleased(e);
            else if (target instanceof InputComponent input) input.cancelPointer();
            return true;
        }
        return barrier() >= 0;
    }

    @Override public void mouseMoved(double x, double y) {
        getChildAt(x, y).ifPresent(child -> child.mouseMoved(x, y));
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        return super.mouseScrolled(x, y, dx, dy) || barrier() >= 0;
    }

    private void validateFocus() {
        if (getFocused() != null && !children().contains(getFocused())) setFocused(null);
    }

    @Override public boolean keyPressed(KeyEvent key) {
        validateFocus();
        if (key.isEscape() && pop()) return true;
        boolean modal = barrier() >= 0;
        return super.keyPressed(key) || modal;
    }

    @Override public boolean keyReleased(KeyEvent key) {
        validateFocus();
        return super.keyReleased(key) || barrier() >= 0;
    }

    @Override public boolean charTyped(CharacterEvent e) {
        validateFocus();
        return super.charTyped(e) || barrier() >= 0;
    }

    @Override public boolean preeditUpdated(PreeditEvent event) {
        validateFocus();
        return super.preeditUpdated(event) || hasModal();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        for (Layer layer : layers) {
            g.nextStratum();
            if (layer.mode == Mode.MODAL) g.fill(0, 0, width, height, 0x80000000);
            layer.root.extractRenderStateBase(g, g.mouseX(), g.mouseY(), g.partialTicks(), width, height);
        }
    }
}
