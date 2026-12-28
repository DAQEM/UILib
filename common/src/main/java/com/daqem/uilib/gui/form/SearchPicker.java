package com.daqem.uilib.gui.form;

import com.daqem.uilib.UILib;
import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;

/** Searchable, virtualized grid. The filter uses display names and optional aliases. */
public class SearchPicker<T> extends EmptyComponent {
    @FunctionalInterface
    public interface Cell<T> {
        void draw(GuiGraphicsExtractor graphics, T value, int x, int y, int width, int height, boolean hovered);
    }

    private record Entry<T>(T value, String search) {}
    private final List<Entry<T>> index;
    private final VirtualList<T> results;
    private final EditBoxWidget search;

    public SearchPicker(Font font, int width, int height, Component title, Theme theme, List<T> values,
                        Function<T, Component> label, Function<T, String> aliases, int columns, int cellHeight,
                        Cell<T> cell, Consumer<T> choose) {
        super(0, 0, width, height);
        index = values.stream().map(t -> new Entry<>(t, (label.apply(t).getString() + " " + aliases.apply(t))
                .toLowerCase(Locale.ROOT))).toList();
        results = new VirtualList<>(width, height - 22, cellHeight, columns, title, theme, label, choose) {
            @Override protected void drawCell(GuiGraphicsExtractor g, T value, int x, int y, int w, int h, boolean hovered) {
                if (cell == null) super.drawCell(g, value, x, y, w, h, hovered);
                else cell.draw(g, value, x, y, w, h, hovered);
                if (hovered) g.setTooltipForNextFrame(label.apply(value), g.mouseX(), g.mouseY());
            }
        };
        results.setY(22);
        results.setItems(values);
        search = new EditBoxWidget(font, width, 20, title) {
            @Override public boolean keyPressed(KeyEvent key) {
                if (key.isUp() || key.isDown() || key.isConfirmation()) return results.keyPressed(key);
                return super.keyPressed(key);
            }
        };
        search.setHint(UILib.translatable("form.search"));
        search.setMaxLength(256);
        search.setResponder(this::filter);
        addWidget(search);
        addWidget(results);
    }

    public EditBoxWidget search() { return search; }
    public VirtualList<T> results() { return results; }

    public void filter(String query) {
        String text = query.strip().toLowerCase(Locale.ROOT);
        results.setItems(index.stream().filter(e -> e.search.contains(text)).map(Entry::value).toList());
    }

    /** Registry id or tag id. # is a display/search prefix only. */
    public record Choice(Identifier id, boolean tag) {
        @Override public String toString() { return (tag ? "#" : "") + id; }
    }

    /** Snapshot the current client registry. Recreate after a data reload to refresh tags. */
    public static <T> SearchPicker<Choice> registry(Font font, int width, int height, Component title, Theme theme,
            Registry<T> registry, boolean tags, Function<T, Component> name, Function<T, ItemStack> icon,
            Consumer<Choice> choose) {
        var choices = new ArrayList<Choice>();
        registry.keySet().stream().sorted().forEach(id -> choices.add(new Choice(id, false)));
        if (tags) registry.getTags().map(tag -> tag.key().location()).sorted().forEach(id -> choices.add(new Choice(id, true)));
        Function<Choice, Component> labels = c -> c.tag ? Component.literal(c.toString())
                : name.apply(registry.getValue(c.id)).copy().append(" (" + c.id + ")");
        return new SearchPicker<>(font, width, height, title, theme, choices, labels, Choice::toString,
                Math.max(1, (width - 6) / 80), 22, (g, c, x, y, w, h, hovered) -> {
                    var stack = c.tag ? ItemStack.EMPTY : icon.apply(registry.getValue(c.id));
                    if (!stack.isEmpty()) Theme.item(g, stack, x + 3, y + 3, 16);
                    int left = stack.isEmpty() ? 3 : 22;
                    String path = (c.tag ? "#" : "") + c.id.getPath();
                    g.text(font, font.plainSubstrByWidth(path, Math.max(0, w - left - 2)), x + left, y + 6, theme.text());
                }, choose);
    }
}
