package com.daqem.uilib.gui.widget;

import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

public class CycleButtonWidget<T> extends CycleButton<T> implements IWidget {

    private final Supplier<T> defaultValueSupplier;
    private final DisplayState displayState;
    private final SpriteSupplier<T> spriteSupplier;

    public CycleButtonWidget(int x, int y, int width, int height, Component name, int index, T value, Supplier<T> defaultValueSupplier, ValueListSupplier<T> values, Function<T, Component> valueStringifier, Function<CycleButton<T>, MutableComponent> narrationProvider, OnValueChange<T> onValueChange, OptionInstance.TooltipSupplier<T> tooltipSupplier, DisplayState displayState, SpriteSupplier<T> spriteSupplier) {
        super(x, y, width, height, createInitialMessage(name, value, valueStringifier, displayState), name, index, value, values, valueStringifier, narrationProvider, onValueChange, tooltipSupplier, displayState != DisplayState.NAME_AND_VALUE);
        this.defaultValueSupplier = defaultValueSupplier;
        this.displayState = displayState;
        this.spriteSupplier = spriteSupplier;
    }

    public CycleButtonWidget(int x, int y, int width, int height, Component name, int index, T value, Supplier<T> defaultValueSupplier, ValueListSupplier<T> values, Function<T, Component> valueStringifier) {
        this(x, y, width, height, name, index, value, defaultValueSupplier, values, valueStringifier, CycleButton::createDefaultNarrationMessage, (cycleButton, newValue) -> {
        }, newValue -> null, DisplayState.NAME_AND_VALUE, (cycleButton, newValue) -> null);
    }

    private static <T> Component createInitialMessage(Component name, T value, Function<T, Component> valueStringifier, DisplayState displayState) {
        Component valueText = valueStringifier.apply(value);
        return displayState == DisplayState.NAME_AND_VALUE ? CommonComponents.optionNameValue(name, valueText) : valueText;
    }

    public void resetValue() {
        this.setValue(this.defaultValueSupplier.get());
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        ResourceLocation sprite = this.spriteSupplier.apply(this, this.getValue());
        if (sprite == null) {
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
            return;
        }
        GuiSprites.blit(guiGraphics, sprite, this.getX(), this.getY(), this.getWidth(), this.getHeight());
        int color = this.active ? 0xFFFFFF : 0xA0A0A0;
        this.renderString(guiGraphics, Minecraft.getInstance().font, color | Mth.ceil(this.alpha * 255.0F) << 24);
    }

    @Override
    public void renderString(@NotNull GuiGraphics guiGraphics, @NotNull Font font, int color) {
        if (this.displayState != DisplayState.HIDE) {
            super.renderString(guiGraphics, font, color);
        }
    }

    /**
     * What the button shows as its label. Replaces {@code CycleButton.DisplayState}, which 1.21.1 does not have.
     */
    public enum DisplayState {
        NAME_AND_VALUE,
        VALUE,
        HIDE
    }

    /**
     * Picks the sprite for a value, or {@code null} for the default button sprite. Replaces
     * {@code CycleButton.SpriteSupplier}, which 1.21.1 does not have.
     */
    @FunctionalInterface
    public interface SpriteSupplier<T> {
        @Nullable ResourceLocation apply(CycleButton<T> button, T value);
    }
}
