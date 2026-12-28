package com.daqem.uilib.gui.form;

import com.daqem.uilib.UILib;
import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/** Compact form controls. Position the returned widget or component using parent-local coordinates. */
public final class Controls {
    private Controls() {}

    public static EditBoxWidget search(Font font, int width, Consumer<String> filter) {
        var label = UILib.translatable("form.search");
        var search = new EditBoxWidget(font, width, 20, label);
        search.setHint(label);
        search.setMaxLength(256);
        search.setResponder(filter);
        return search;
    }

    static void feedback(ButtonWidget button, Field<?> field) {
        button.setTooltip(field.hasInputValidationErrors() ? Tooltip.create(field.getInputValidationErrors().getFirst()) : null);
    }

    private static Component checkLabel(Component label, boolean checked) {
        return UILib.translatable("form.check", checked ? "☑" : "☐", label,
                Component.translatable(checked ? "options.on" : "options.off"));
    }

    public static ButtonWidget checkbox(int width, Component label, Field<Boolean> field) {
        var widget = new ButtonWidget(0, 0, width, 20, checkLabel(label, field.get()), button -> {
            field.submit(!field.get());
            button.setMessage(checkLabel(label, field.get()));
            feedback((ButtonWidget) button, field);
        });
        feedback(widget, field);
        return widget;
    }

    /** Equal-width tab strip. The value is a zero-based index. */
    public static EmptyComponent tabs(int width, List<Component> labels, Field<Integer> field) {
        if (labels.isEmpty() || field.get() < 0 || field.get() >= labels.size())
            throw new IllegalArgumentException("Invalid tab selection");
        var strip = new EmptyComponent(0, 0, width, 20);
        for (int i = 0; i < labels.size(); i++) {
            int index = i;
            int x = i * width / labels.size();
            var tab = new ButtonWidget(x, 0, (i + 1) * width / labels.size() - x, 20, labels.get(i), button -> {
                field.submit(index);
                feedback((ButtonWidget) button, field);
                for (int j = 0; j < strip.getWidgets().size(); j++)
                    ((ButtonWidget) strip.getWidgets().get(j)).active = j != field.get();
            });
            tab.active = i != field.get();
            strip.addWidget(tab);
        }
        return strip;
    }

    /** Four byte channels in ARGB order with a live swatch. */
    public static EmptyComponent colorPicker(int width, Field<Integer> field) {
        var picker = new EmptyComponent(0, 0, width, 88) {
            @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float tick, int w, int h) {
                int x = getTotalX() + width - 18, y = getTotalY();
                g.fill(x, y, x + 18, y + 86, field.get());
                g.outline(x, y, 18, 86, field.hasInputValidationErrors() ? Theme.DEFAULT.error() : Theme.DEFAULT.border());
            }
        };
        String[] channels = {"alpha", "red", "green", "blue"};
        for (int i = 0; i < 4; i++) {
            int shift = 24 - i * 8;
            var channel = new Field<Double>((double) ((field.get() >>> shift) & 255), _ -> {});
            var slider = new Slider(width - 22, UILib.translatable("form." + channels[i]), 0, 255, 1, channel) {
                @Override protected void submit(double next) {
                    if (field.submit((field.get() & ~(255 << shift)) | ((int) next << shift))) {
                        super.submit(next);
                    }
                    channel.setInputValidationErrors(field.getInputValidationErrors());
                }
            };
            slider.setY(i * 22);
            picker.addWidget(slider);
        }
        return picker;
    }
}
