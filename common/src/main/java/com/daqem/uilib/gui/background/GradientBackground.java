package com.daqem.uilib.gui.background;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.NotNull;

public class GradientBackground extends AbstractBackground {

    private int colorFrom;
    private int colorTo;

    public GradientBackground(int colorFrom, int colorTo) {
        this.colorFrom = colorFrom;
        this.colorTo = colorTo;
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            guiGraphics.fillGradient(0, 0, screen.width, screen.height, colorFrom, colorTo);
        }
    }

    public int getColorFrom() {
        return colorFrom;
    }

    public void setColorFrom(int colorFrom) {
        this.colorFrom = colorFrom;
    }

    public int getColorTo() {
        return colorTo;
    }

    public void setColorTo(int colorTo) {
        this.colorTo = colorTo;
    }
}
