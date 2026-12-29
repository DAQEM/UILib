package com.daqem.uilib.gui.form;

import com.daqem.uilib.UILib;
import com.daqem.uilib.api.widget.IWidget;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;

/** Stepped slider with keyboard increments and rejection feedback. */
public class Slider extends AbstractSliderButton implements IWidget {
    private final Component label;
    private final double min, max, step;
    private final Field<Double> field;

    public Slider(int width, Component label, double min, double max, double step, Field<Double> field) {
        super(0, 0, width, 20, label, (field.get() - min) / (max - min));
        if (width <= 8 || !(max > min && step > 0 && value >= 0 && value <= 1)
                || !Double.isFinite(max - min) || !Double.isFinite(step))
            throw new IllegalArgumentException("Invalid slider bounds or initial value");
        this.label = label;
        this.min = min;
        this.max = max;
        this.step = step;
        this.field = field;
        updateMessage();
    }

    protected void submit(double next) { field.submit(next); }

    @Override protected void applyValue() {
        double next = value == 1 ? max : snap(value, min, max, step);
        submit(Math.clamp(next, min, max));
        value = (field.get() - min) / (max - min);
    }

    static double snap(double fraction, double min, double max, double step) {
        long steps = Math.round(fraction * (max - min) / step);
        return BigDecimal.valueOf(min).add(BigDecimal.valueOf(step).multiply(BigDecimal.valueOf(steps))).doubleValue();
    }

    @Override protected void updateMessage() {
        setMessage(UILib.translatable("form.value", label, BigDecimal.valueOf(field.get()).stripTrailingZeros().toPlainString()));
        setTooltip(field.hasInputValidationErrors() ? Tooltip.create(field.getInputValidationErrors().getFirst()) : null);
    }

    @Override public boolean keyPressed(KeyEvent event) {
        if (canChangeValue && (event.isLeft() || event.isRight())) {
            setValue(value + (event.isLeft() ? -step : step) / (max - min));
            return true;
        }
        return super.keyPressed(event);
    }
}
