package com.daqem.uilib.gui.layout;

import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.InputComponent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.function.IntConsumer;

/** Dock to the parent edge. Reserve the inner four pixels for the resize grip. */
public class DockPanel extends InputComponent {
    public enum Edge { LEFT, RIGHT, TOP, BOTTOM }

    private final Edge edge;
    private final int min, max;
    private final IntConsumer resized;
    private int extent, parentWidth, parentHeight;
    private double origin;
    private int originalSize;
    private final Theme theme;

    public DockPanel(Component label, Edge edge, int extent, int min, int max, Theme theme, IntConsumer resized) {
        super(0, 0, 0, 0, label);
        if (min < 4 || max < min) throw new IllegalArgumentException("Invalid dock limits");
        this.edge = edge;
        this.min = min;
        this.max = max;
        this.extent = Math.clamp(extent, min, max);
        this.theme = theme;
        this.resized = resized;
    }

    private boolean horizontal() { return edge == Edge.LEFT || edge == Edge.RIGHT; }
    private int sign() { return edge == Edge.LEFT || edge == Edge.TOP ? 1 : -1; }
    private int space() { return horizontal() ? parentWidth : parentHeight; }
    public int extent() { return Math.min(extent, space()); }

    @Override public void updateParentPosition(int x, int y, int w, int h) {
        parentWidth = w;
        parentHeight = h;
        setWidth(horizontal() ? extent() : w);
        setHeight(horizontal() ? h : extent());
        setPosition(edge == Edge.RIGHT ? w - getWidth() : 0, edge == Edge.BOTTOM ? h - getHeight() : 0);
        super.updateParentPosition(x, y, w, h);
    }

    public void resize(int size) {
        extent = Math.clamp(size, min, Math.max(min, Math.min(space(), max)));
        updateParentPosition(getParentX(), getParentY(), parentWidth, parentHeight);
        resized.accept(extent());
    }

    private int grip() {
        return (horizontal() ? getTotalX() : getTotalY()) + (sign() > 0 ? extent() - 4 : 0);
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        origin = horizontal() ? e.x() : e.y();
        originalSize = extent();
        return e.isLeftMouse() && origin >= grip() && origin < grip() + 4;
    }

    @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        resize(originalSize + sign() * (int) ((horizontal() ? e.x() : e.y()) - origin));
        return true;
    }

    @Override public boolean keyPressed(KeyEvent key) {
        int step = horizontal() ? (key.isRight() ? 1 : key.isLeft() ? -1 : 0)
                : (key.isDown() ? 1 : key.isUp() ? -1 : 0);
        if (step == 0) return false;
        resize(extent() + sign() * step * (key.hasShiftDown() ? 10 : 1));
        return true;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float tick, int w, int h) {
        int x = getTotalX(), y = getTotalY();
        g.fill(x, y, x + getWidth(), y + getHeight(), theme.panel());
        int color = isFocused() ? theme.accent() : theme.border();
        if (horizontal()) g.fill(grip(), y, grip() + 4, y + getHeight(), color);
        else g.fill(x, grip(), x + getWidth(), grip() + 4, color);
    }
}
