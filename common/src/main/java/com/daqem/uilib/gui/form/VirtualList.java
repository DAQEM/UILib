package com.daqem.uilib.gui.form;

import com.daqem.uilib.UILib;
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractScrollArea;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Fixed-height list or grid. One widget regardless of data size. Override drawCell for custom content.
 * Reordering commits a new immutable list on drop or Shift + arrow.
 */
public class VirtualList<T> extends AbstractScrollArea implements IWidget {
    private List<T> items = List.of();
    private final int rowHeight, columns;
    private final Function<T, Component> label;
    private final Consumer<T> action;
    private Consumer<List<T>> reordered;
    private int selected = -1, grabbed = -1, drop = -1;
    protected final Theme theme;

    public VirtualList(int width, int height, int rowHeight, int columns, Component title, Theme theme,
                       Function<T, Component> label, Consumer<T> action) {
        super(0, 0, width, height, title, defaultSettings(rowHeight));
        if (rowHeight <= 0 || columns <= 0 || width < columns + scrollbarWidth() || height < 1)
            throw new IllegalArgumentException("Invalid list dimensions");
        this.rowHeight = rowHeight;
        this.columns = columns;
        this.label = label;
        this.action = action;
        this.theme = theme;
    }

    public void setItems(List<T> values) {
        items = List.copyOf(values);
        selected = items.isEmpty() ? -1 : 0;
        grabbed = drop = -1;
        setScrollAmount(0);
    }

    public void onReorder(Consumer<List<T>> listener) { reordered = listener; }
    public List<T> items() { return items; }
    public int selectedIndex() { return selected; }
    public int firstVisible() { return (int) scrollAmount() / rowHeight * columns; }
    public int visibleEnd() { return Math.min(items.size(), (int) Math.ceil((scrollAmount() + height) / rowHeight) * columns); }

    @Override protected int contentHeight() { return Math.ceilDiv(items.size(), columns) * rowHeight; }

    private int cellWidth() { return Math.max(1, (width - scrollbarWidth()) / columns); }

    private int indexAt(double x, double y) {
        int col = (int) Math.floor((x - getX()) / cellWidth());
        int row = (int) Math.floor((y - getY() + (int) scrollAmount()) / rowHeight);
        int index = row * columns + col;
        return col < 0 || col >= columns || index < 0 || index >= items.size() ? -1 : index;
    }

    protected void drawCell(GuiGraphicsExtractor g, T value, int x, int y, int w, int h, boolean hovered) {
        var font = Minecraft.getInstance().font;
        g.text(font, font.plainSubstrByWidth(label.apply(value).getString(), Math.max(0, w - 6)), x + 3,
                y + (h - font.lineHeight) / 2, theme.text());
    }

    @Override protected void extractWidgetRenderState(GuiGraphicsExtractor g) {
        int x = getX(), y = getY();
        g.fill(x, y, x + width, y + height, theme.background());
        int hover = isHovered() ? indexAt(g.mouseX(), g.mouseY()) : -1;
        g.enableScissor(x, y, x + width, y + height);
        try {
            int w = cellWidth();
            for (int i = firstVisible(), end = visibleEnd(); i < end; i++) {
                int left = x + i % columns * w;
                int top = y + i / columns * rowHeight - (int) scrollAmount();
                if (i == hover || i == selected) g.fill(left, top, left + w, top + rowHeight, theme.panel());
                drawCell(g, items.get(i), left, top, w, rowHeight, i == hover);
                if (i == drop || i == selected && isFocused()) g.outline(left, top, w, rowHeight, theme.accent());
            }
            if (items.isEmpty()) g.centeredText(Minecraft.getInstance().font, UILib.translatable("form.empty"),
                    x + width / 2, y + height / 2 - 4, theme.text());
        } finally {
            g.disableScissor();
        }
        if (scrollable()) extractScrollbar(g);
        g.outline(x, y, width, height, isFocused() ? theme.accent() : theme.border());
    }

    public void select(int index) {
        if (items.isEmpty()) return;
        selected = Math.clamp(index, 0, items.size() - 1);
        int top = selected / columns * rowHeight;
        if (top < scrollAmount()) setScrollAmount(top);
        else if (top + rowHeight > scrollAmount() + height) setScrollAmount(top + rowHeight - height);
    }

    protected void activate(T value) { action.accept(value); }

    @Override public void onClick(MouseButtonEvent e, boolean twice) {
        if (updateScrolling(e)) return;
        int index = indexAt(e.x(), e.y());
        if (index < 0) return;
        select(index);
        if (reordered == null) activate(items.get(index));
        else grabbed = drop = index;
    }

    @Override protected void onDrag(MouseButtonEvent e, double dx, double dy) {
        if (grabbed < 0) return;
        if (e.y() < getY()) setScrollAmount(scrollAmount() - rowHeight);
        if (e.y() >= getBottom()) setScrollAmount(scrollAmount() + rowHeight);
        int target = indexAt(e.x(), Math.clamp(e.y(), getY(), getBottom() - 1));
        if (target >= 0) drop = target;
    }

    @Override public void onRelease(MouseButtonEvent e) {
        super.onRelease(e);
        int from = grabbed, to = drop;
        grabbed = drop = -1;
        if (from >= 0) {
            if (from == to) activate(items.get(from));
            else move(from, to);
        }
    }

    private void move(int from, int to) {
        if (from == to) return;
        var copy = new ArrayList<>(items);
        copy.add(to, copy.remove(from));
        items = List.copyOf(copy);
        select(to);
        reordered.accept(items);
    }

    @Override public boolean keyPressed(KeyEvent key) {
        if (selected < 0) return false;
        int delta = key.isDown() ? columns : key.isUp() ? -columns : key.isLeft() ? -1 : key.isRight() ? 1 : 0;
        if (key.isSelection()) activate(items.get(selected));
        else if (delta == 0) return false;
        else if (key.hasShiftDown() && reordered != null) move(selected, Math.clamp(selected + delta, 0, items.size() - 1));
        else select(selected + delta);
        return true;
    }

    @Override protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
        if (selected >= 0) {
            output.add(NarratedElementType.POSITION, UILib.translatable("form.position", selected + 1, items.size()));
            output.add(NarratedElementType.HINT, label.apply(items.get(selected)));
        } else output.add(NarratedElementType.HINT, UILib.translatable("form.empty"));
    }
}
