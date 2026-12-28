package com.daqem.uilib.gui.form;

import com.daqem.uilib.UILib;
import com.daqem.uilib.gui.LayeredScreen;
import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Function;

/** Popup menus use screen coordinates and stay inside the viewport. */
public final class Popups {
    private Popups() {}

    public record Action(Component label, Runnable run) {}

    public static void menu(LayeredScreen screen, int x, int y, int width, Component title, Theme theme, List<Action> actions) {
        int w = Math.min(width, screen.width);
        int h = Math.min(screen.height, Math.max(36, actions.size() * 18));
        var root = new EmptyComponent(0, 0, w, h);
        var list = new VirtualList<Action>(w, h, 18, 1, title, theme, Action::label, action -> {
            screen.pop();
            action.run.run();
        });
        list.setItems(actions);
        root.addWidget(list);
        show(screen, x, y, root);
    }

    public static void show(LayeredScreen screen, int x, int y, EmptyComponent root) {
        root.setPosition(Math.clamp(x, 0, Math.max(0, screen.width - root.getWidth())),
                Math.clamp(y, 0, Math.max(0, screen.height - root.getHeight())));
        screen.push(root, LayeredScreen.Mode.POPUP);
    }

    public static <T> ButtonWidget dropdown(LayeredScreen screen, Font font, int width, Component title, Theme theme,
                                           List<T> options, Function<T, Component> label, Field<T> field) {
        return new ButtonWidget(0, 0, width, 20, UILib.translatable("form.value", title, label.apply(field.get())), button -> {
            var picker = new SearchPicker<T>(font, Math.min(screen.width, Math.max(120, width)),
                    Math.min(154, screen.height), title, theme, options, label, _ -> "", 1, 18, null, value -> {
                if (field.submit(value)) button.setMessage(UILib.translatable("form.value", title, label.apply(value)));
                Controls.feedback((ButtonWidget) button, field);
                screen.pop();
            });
            show(screen, button.getX(), button.getBottom(), picker);
        });
    }
}
