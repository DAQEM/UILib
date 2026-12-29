package com.daqem.uilib.gui.form;

import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.daqem.uilib.util.ValidationErrors;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.util.List;

/** Finite decimal input. Invalid drafts stay editable. Wheel changes the last accepted value by step. */
public class NumberField extends EditBoxWidget {
    private final double min, max, step;
    private final Field<Double> field;

    public NumberField(Font font, int width, Component label, double min, double max, double step, Field<Double> field) {
        super(font, width, 20, label);
        if (!Double.isFinite(min) || !Double.isFinite(max) || max < min || !(step > 0) || !Double.isFinite(step)) {
            throw new IllegalArgumentException("Invalid range or step");
        }
        this.min = min;
        this.max = max;
        this.step = step;
        this.field = field;
        setMaxLength(64);
        setValue(Double.toString(field.get()));
        setResponder(_ -> {
            String s = getValue();
            List<Component> errors = check(s);
            if (errors.isEmpty()) {
                field.submit(new BigDecimal(s).doubleValue());
                errors = field.getInputValidationErrors();
            }
            setInputValidationErrors(errors);
        });
    }

    private List<Component> check(String input) {
        double n;
        try {
            n = new BigDecimal(input).doubleValue();
        } catch (NumberFormatException ignored) {
            return List.of(ValidationErrors.invalidNumber());
        }
        if (!Double.isFinite(n)) return List.of(ValidationErrors.invalidNumber());
        if (n < min) return List.of(ValidationErrors.minValue(min));
        if (n > max) return List.of(ValidationErrors.maxValue(max));
        return List.of();
    }

    @Override public List<Component> validateInput(String input) {
        var errors = check(input);
        return errors.isEmpty() ? field.getInputValidationErrors() : errors;
    }

    @Override public boolean mouseScrolled(double x, double y, double dx, double dy) {
        if (dy == 0 || !isActive()) return false;
        if (!Double.isFinite(field.get())) return false;
        double next = BigDecimal.valueOf(field.get()).add(BigDecimal.valueOf(Math.copySign(step, dy))).doubleValue();
        setValue(BigDecimal.valueOf(Math.clamp(next, min, max)).stripTrailingZeros().toString());
        return true;
    }
}
