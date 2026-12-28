package com.daqem.uilib.test.client.gui;

import com.daqem.uilib.gui.LayeredScreen;
import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.form.*;
import com.daqem.uilib.gui.graph.GraphCanvas;
import com.daqem.uilib.gui.hud.*;
import com.daqem.uilib.gui.layout.DockPanel;
import com.daqem.uilib.gui.layout.Layouts;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.test.TestMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static com.daqem.uilib.gui.hud.HudPlacement.Anchor.*;

/** F12 opens a self-contained sandbox. Nothing here writes user settings. */
public class EditorDemoScreen extends LayeredScreen {
    private static final Theme THEME = Theme.DEFAULT;
    private static final List<String> PAGES = List.of("forms", "graph", "items", "lists", "text");
    private int page;
    private final Field<Boolean> enabled = new Field<>(true, _ -> {});
    private final Field<Double> amount = new Field<>(32d, _ -> {});
    private final Field<Double> progress = new Field<>(65d, _ -> {});
    private final Field<Integer> color = new Field<>(THEME.accent(), _ -> {});
    private final Field<Item> item = new Field<>(Items.APPLE, _ -> {});
    private final Field<String> text = new Field<>(label("sample").getString(), _ -> {});
    private HudPlacement bar = new HudPlacement(CENTER, END, 0, 40, 1, 1, true);
    private HudPlacement counter = new HudPlacement(START, CENTER, 12, 0, 1, 1, true);
    private Component status = Component.empty();
    private long opened;

    public EditorDemoScreen() { super(label("title")); }

    private static Component label(String key, Object... args) {
        return TestMod.translatable("editor." + key, args);
    }

    @Override protected void init() {
        int w = Math.min(540, width - 16), h = Math.min(320, height - 60);
        var tabs = Controls.tabs(w, PAGES.stream().map(EditorDemoScreen::label).toList(), new Field<>(page, next -> {
            page = next;
            rebuildWidgets();
        }));
        tabs.setPosition((width - w) / 2, 6);
        addComponent(tabs);
        var content = new EmptyComponent((width - w) / 2, 32, w, h);
        status = label(PAGES.get(page) + ".help");
        switch (page) {
            case 0 -> forms(content, w, h);
            case 1 -> graph(content, w, h);
            case 2 -> content.addComponent(SearchPicker.registry(font, w, h, label("items"), THEME,
                    BuiltInRegistries.ITEM, true, i -> Component.translatable(i.getDescriptionId()), ItemStack::new,
                    choice -> status = Component.literal(choice.toString())));
            case 3 -> lists(content, w, h);
            case 4 -> content.addComponent(new RichTextEditor(font, w, h, label("text"), THEME, text));
        }
        addComponent(content);
        opened = Util.getMillis();
        super.init();
    }

    private void forms(EmptyComponent root, int w, int h) {
        int half = w / 2 - 4;
        var check = Controls.checkbox(half, label("enabled"), enabled);
        var number = new NumberField(font, half, label("amount"), 0, 100, 1, amount);
        var slider = new Slider(half, label("progress"), 0, 100, 1, progress);
        var dropdown = Popups.dropdown(this, font, half, label("item"), THEME,
                List.of(Items.APPLE, Items.BREAD, Items.DIAMOND, Items.EMERALD), i -> Component.translatable(i.getDescriptionId()), item);
        var popup = new ButtonWidget(0, 0, half, 20, label("modal"), _ -> {
            var modal = new EmptyComponent(0, 0, 120, 20);
            modal.center();
            modal.addWidget(new ButtonWidget(0, 0, 120, 20, label("dismiss"), _ -> pop()));
            push(modal, Mode.MODAL);
        });
        var hud = new ButtonWidget(0, 0, half, 20, label("hud"), _ -> openHud());
        var fields = List.of(check, number, slider, dropdown, popup, hud);
        Layouts.column(0, 0, 3, fields);
        root.addWidgets(fields);
        var picker = Controls.colorPicker(half, color);
        Layouts.anchor(picker, w, h, Layouts.Anchor.END, Layouts.Anchor.START, 0, 0);
        root.addComponent(picker);
        root.addComponent(new EmptyComponent(w - half, 96, half, 38) {
            @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float tick, int pw, int ph) {
                if (!enabled.get()) return;
                int x = getTotalX(), y = getTotalY();
                Theme.item(g, item.get().getDefaultInstance(), x, y, 24);
                g.text(font, label("value", amount.get()), x + 28, y + 7, color.get());
                THEME.progress(g, x, y + 30, getWidth(), 5, Theme.animate(0, progress.get() / 100, Util.getMillis() - opened, 650));
            }
        });
    }

    private void graph(EmptyComponent root, int w, int h) {
        var canvas = new GraphCanvas<Integer>(0, 0, w - 76, h, label("graph"), THEME) {
            @Override protected void drawNode(GuiGraphicsExtractor g, Node<Integer> n, Bounds b, boolean selected, boolean hovered) {
                super.drawNode(g, n, b, selected, hovered);
                g.centeredText(font, nodeLabel(n.id()), b.x() + b.width() / 2, b.midY() - 4, THEME.text());
            }

            @Override protected void connect(Integer from, Optional<Integer> to, double x, double y) {
                to.ifPresent(id -> {
                    var links = new ArrayList<>(edges());
                    links.add(new Edge<>(from, id));
                    setGraph(nodes(), links);
                });
            }

            @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
                if (!e.isRightMouse()) return super.mouseClicked(e, twice);
                Popups.menu(EditorDemoScreen.this, (int) e.x(), (int) e.y(), 100, label("graph"), THEME,
                        List.of(new Popups.Action(label("fit"), this::fit),
                                new Popups.Action(label("clear"), () -> select(List.of()))));
                return true;
            }
        };
        canvas.setGraph(List.of(new GraphCanvas.Node<>(1, 12, 12, 44, 24), new GraphCanvas.Node<>(2, 12, 80, 52, 28),
                new GraphCanvas.Node<>(3, 110, 42, 62, 32)), List.of(new GraphCanvas.Edge<>(1, 3), new GraphCanvas.Edge<>(2, 3)));
        var dock = new DockPanel(label("inspector"), DockPanel.Edge.RIGHT, 76, 64, w / 2, THEME, size -> canvas.setWidth(w - size));
        dock.addWidget(new ButtonWidget(7, 4, 54, 20, label("fit"), _ -> canvas.fit()));
        canvas.fit();
        root.addComponents(List.of(canvas, dock));
    }

    private void lists(EmptyComponent root, int w, int h) {
        var list = new VirtualList<Integer>(w / 2 - 4, h, 18, 1, label("lists"), THEME,
                n -> label("row", n), n -> status = label("row", n));
        list.setItems(IntStream.rangeClosed(1, 10000).boxed().toList());
        list.onReorder(values -> status = label("first", values.getFirst()));
        var tree = new VirtualTree<Integer>(w / 2 - 4, h, label("tree"), THEME, n -> label("row", n),
                n -> n < 1000 ? List.of(n * 2, n * 2 + 1) : List.of(), n -> status = label("row", n));
        tree.setRoots(List.of(1));
        Layouts.row(0, 0, 8, List.of(list, tree));
        root.addWidgets(List.of(list, tree));
    }

    private void openHud() {
        var a = new HudElement(label("progress"), 100, 8, bar,
                (g, alpha) -> g.fill(0, 0, 100, 8, ((int) (alpha * 255) << 24) | (color.get() & 0xFFFFFF)), p -> bar = p);
        var b = new HudElement(label("amount"), 84, 12, counter,
                (g, alpha) -> g.text(font, label("value", amount.get()), 0, 0, ((int) (alpha * 255) << 24) | 0xFFFFFF), p -> counter = p);
        minecraft.gui.setScreen(new HudEditorScreen(label("hud"), List.of(a, b)) {
            @Override public void onClose() {
                super.onClose();
                minecraft.gui.setScreen(EditorDemoScreen.this);
            }
        });
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        g.fill(0, 0, width, height, THEME.background());
        g.centeredText(font, status, width / 2, height - 16, THEME.text());
        super.extractRenderState(g);
    }
}
