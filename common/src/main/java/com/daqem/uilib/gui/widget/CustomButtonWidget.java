package com.daqem.uilib.gui.widget;

import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class CustomButtonWidget extends ButtonWidget {

    private final WidgetSprites sprites;

    public CustomButtonWidget(Component message, WidgetSprites sprites) {
        super(message);
        this.sprites = sprites;
    }

    public CustomButtonWidget(int x, int y, Component message, WidgetSprites sprites) {
        super(x, y, message);
        this.sprites = sprites;
    }

    public CustomButtonWidget(int x, int y, int width, Component message, WidgetSprites sprites) {
        super(x, y, width, message);
        this.sprites = sprites;
    }

    public CustomButtonWidget(int x, int y, int width, int height, Component message, WidgetSprites sprites) {
        super(x, y, width, height, message);
        this.sprites = sprites;
    }

    public CustomButtonWidget(int x, int y, int width, int height, Component message, WidgetSprites sprites, OnPress onPress) {
        super(x, y, width, height, message, onPress);
        this.sprites = sprites;
    }

    public CustomButtonWidget(int x, int y, int width, int height, Component message, WidgetSprites sprites, OnPress onPress, CreateNarration createNarration) {
        super(x, y, width, height, message, onPress, createNarration);
        this.sprites = sprites;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        GuiSprites.blit(guiGraphics, this.sprites.get(this.active, this.isHoveredOrFocused()), this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.alpha);
        int color = this.active ? 0xFFFFFF : 0xA0A0A0;
        this.renderString(guiGraphics, Minecraft.getInstance().font, color | Mth.ceil(this.alpha * 255.0F) << 24);
    }
}
