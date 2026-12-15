package com.daqem.uilib.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * {@link GuiGraphics#blitSprite} on 1.21.1 uses whatever blend state happens to be active, so sprites with
 * translucent pixels need blending enabled around the call.
 */
public final class GuiSprites {

    private GuiSprites() {
    }

    public static void blit(GuiGraphics guiGraphics, ResourceLocation sprite, int x, int y, int width, int height) {
        RenderSystem.enableBlend();
        guiGraphics.blitSprite(sprite, x, y, width, height);
        RenderSystem.disableBlend();
    }

    public static void blit(GuiGraphics guiGraphics, ResourceLocation sprite, int x, int y, int width, int height, float alpha) {
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        blit(guiGraphics, sprite, x, y, width, height);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
