package com.daqem.uilib.gui.component;

import com.daqem.uilib.api.component.IComponent;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.*;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Focusable component. Override vanilla listener methods using absolute GUI coordinates. */
public class InputComponent extends EmptyComponent implements GuiEventListener, NarratableEntry {
    private final Component label;
    private boolean focused;
    private boolean hovered;

    public InputComponent(int x, int y, int width, int height, Component label) {
        super(x, y, width, height);
        this.label = label;
    }

    /** Collect leaf listeners in paint order, including nested widgets. */
    public static List<GuiEventListener> listeners(List<? extends IComponent> roots) {
        List<GuiEventListener> result = new ArrayList<>();
        for (IComponent root : roots) collect(root, result);
        return result;
    }

    /** Preserve existing widget traversal on screens without interactive components. */
    public static List<? extends GuiEventListener> hitOrder(List<? extends IComponent> roots) {
        var all = listeners(roots);
        if (all.stream().anyMatch(IComponent.class::isInstance)) return all.reversed();
        return roots.stream().flatMap(root -> root.getAllWidgets().stream()).toList();
    }

    private static void collect(IComponent root, List<GuiEventListener> result) {
        for (var child : root.getComponents()) if (child.isRenderBeforeParent()) collect(child, result);
        if (root instanceof GuiEventListener listener) result.add(listener);
        for (var child : root.getComponents()) if (!child.isRenderBeforeParent()) collect(child, result);
        result.addAll(root.getWidgets());
    }

    /** Called if a screen rebuild or modal interrupts a captured gesture. */
    public void cancelPointer() {}

    @Override public boolean isFocused() { return focused; }
    @Override public void setFocused(boolean value) { focused = value; }
    @Override public ScreenRectangle getRectangle() {
        return new ScreenRectangle(getTotalX(), getTotalY(), getWidth(), getHeight());
    }
    @Override public boolean isMouseOver(double x, double y) {
        return x >= getTotalX() && y >= getTotalY() && x < getTotalX() + getWidth() && y < getTotalY() + getHeight();
    }
    @Override public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        return focused ? null : ComponentPath.leaf(this);
    }
    @Override public NarrationPriority narrationPriority(NarrationTrigger trigger) {
        return NarrationPriority.of(focused, hovered, trigger);
    }
    @Override public void updateNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, label);
    }

    @Override
    public void extractRenderStateBase(GuiGraphicsExtractor g, int x, int y, float tick, int width, int height) {
        hovered = isMouseOver(x, y);
        super.extractRenderStateBase(g, x, y, tick, width, height);
        if (focused) g.outline(getTotalX(), getTotalY(), getWidth(), getHeight(), -1);
    }
}
