package com.daqem.uilib.gui.form;

import com.daqem.uilib.gui.Theme;
import net.minecraft.network.chat.Component;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/** Expandable tree with stable, unique value keys. Children are fetched only for expanded branches. */
public class VirtualTree<T> extends VirtualList<VirtualTree.Row<T>> {
    public record Row<T>(T value, int depth, boolean expanded) {}
    private final Set<T> expanded = new HashSet<>();
    private final Function<T, List<T>> children;
    private final Consumer<T> action;
    private List<T> roots = List.of();

    public VirtualTree(int width, int height, Component title, Theme theme, Function<T, Component> label,
                       Function<T, List<T>> children, Consumer<T> action) {
        super(width, height, 18, 1, title, theme, row -> Component.literal("  ".repeat(row.depth)
                + (row.expanded ? "− " : "+ ")).append(label.apply(row.value)), _ -> {});
        this.children = children;
        this.action = action;
    }

    public void setRoots(List<T> values) {
        roots = List.copyOf(values);
        expanded.clear();
        refresh();
    }

    public void refresh() {
        var rows = new ArrayList<Row<T>>();
        var seen = new HashSet<T>();
        var pending = new ArrayDeque<Row<T>>();
        enqueue(pending, roots, 0);
        while (!pending.isEmpty()) {
            var row = pending.pop();
            if (!seen.add(row.value)) continue;
            rows.add(row);
            if (row.expanded) enqueue(pending, children.apply(row.value), row.depth + 1);
        }
        setItems(rows);
    }

    private void enqueue(Deque<Row<T>> pending, List<T> values, int depth) {
        for (var value : values.reversed()) pending.push(new Row<>(value, depth, expanded.contains(value)));
    }

    @Override protected void activate(Row<T> row) {
        double scroll = scrollAmount();
        int index = selectedIndex();
        if (!expanded.remove(row.value)) expanded.add(row.value);
        refresh();
        setScrollAmount(scroll);
        select(index);
        action.accept(row.value);
    }
}
