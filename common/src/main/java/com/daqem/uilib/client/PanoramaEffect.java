package com.daqem.uilib.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws the panorama of the title screen, which only the title screen itself can do on 1.20.1.
 */
public final class PanoramaEffect {

    private static final ResourceLocation OVERLAY = new ResourceLocation("textures/gui/title/background/panorama_overlay.png");
    private static final PanoramaRenderer RENDERER = new PanoramaRenderer(TitleScreen.CUBE_MAP);

    private PanoramaEffect() {
    }

    public static void render(GuiGraphics guiGraphics, int width, int height, float partialTick) {
        guiGraphics.flush();
        RENDERER.render(partialTick, 1.0F);
        RenderSystem.enableBlend();
        guiGraphics.blit(OVERLAY, 0, 0, width, height, 0.0F, 0.0F, 16, 128, 16, 128);
        RenderSystem.disableBlend();
    }
}
