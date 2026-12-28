package com.daqem.uilib.gui.form;

import com.daqem.uilib.api.widget.IInputValidatable;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/** Typed, validated value shared by a control and its owner. Only accepted changes reach the listener. */
public final class Field<T> implements IInputValidatable {
    private final Function<T, List<Component>> validator;
    private final Consumer<T> changed;
    private List<Component> errors = new ArrayList<>();
    private T value;

    public Field(T initial, Function<T, List<Component>> validator, Consumer<T> changed) {
        this.validator = validator;
        this.changed = changed;
        value = initial;
        setInputValidationErrors(validator.apply(initial));
    }

    public Field(T initial, Consumer<T> changed) {
        this(initial, _ -> List.of(), changed);
    }

    public T get() { return value; }

    public boolean submit(T candidate) {
        setInputValidationErrors(validator.apply(candidate));
        if (hasInputValidationErrors()) return false;
        if (!Objects.equals(value, candidate)) {
            value = candidate;
            changed.accept(value);
        }
        return true;
    }

    @Override public List<Component> getInputValidationErrors() { return errors; }
    @Override public void setInputValidationErrors(List<Component> errors) { this.errors = new ArrayList<>(errors); }
}
