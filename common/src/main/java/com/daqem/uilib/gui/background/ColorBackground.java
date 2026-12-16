package com.daqem.uilib.gui.background;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.NotNull;

public class ColorBackground extends AbstractBackground {

    private int color;

    public ColorBackground(int color) {
        this.color = color;
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            guiGraphics.fill(0, 0, screen.width, screen.height, color);
        }
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
