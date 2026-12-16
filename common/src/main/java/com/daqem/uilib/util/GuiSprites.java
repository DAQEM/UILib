package com.daqem.uilib.util;

import com.daqem.uilib.client.sprite.GuiSpriteManager;
import com.daqem.uilib.client.sprite.GuiSpriteScaling;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/**
 * Draws sprites from the GUI sprite atlas that UI Lib adds, see {@link GuiSpriteManager}. Minecraft 1.20.1 has neither the
 * atlas nor {@code GuiGraphics#blitSprite}.
 */
public final class GuiSprites {

    private GuiSprites() {
    }

    public static void blit(GuiGraphics guiGraphics, ResourceLocation sprite, int x, int y, int width, int height) {
        TextureAtlasSprite atlasSprite = GuiSpriteManager.INSTANCE.getSprite(sprite);
        if (atlasSprite == null || width <= 0 || height <= 0) {
            return;
        }

        RenderSystem.enableBlend();
        RenderSystem.setShaderTexture(0, atlasSprite.atlasLocation());
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        Matrix4f pose = guiGraphics.pose().last().pose();

        GuiSpriteScaling scaling = GuiSpriteManager.INSTANCE.getScaling(atlasSprite);
        if (scaling instanceof GuiSpriteScaling.NineSlice nineSlice) {
            new Quads(builder, pose, atlasSprite, nineSlice.width(), nineSlice.height()).nineSlice(nineSlice.border(), x, y, width, height);
        } else if (scaling instanceof GuiSpriteScaling.Tile tile) {
            new Quads(builder, pose, atlasSprite, tile.width(), tile.height()).tile(x, y, width, height, 0, 0, tile.width(), tile.height());
        } else {
            new Quads(builder, pose, atlasSprite, 1, 1).quad(x, y, width, height, 0, 0, 1, 1);
        }

        BufferUploader.drawWithShader(builder.end());
        RenderSystem.disableBlend();
    }

    public static void blit(GuiGraphics guiGraphics, ResourceLocation sprite, int x, int y, int width, int height, float alpha) {
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        blit(guiGraphics, sprite, x, y, width, height);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Adds parts of a sprite to the buffer. The u and v coordinates are in pixels of a {@code spriteWidth} by
     * {@code spriteHeight} sprite, whatever the resolution of the texture is.
     */
    private record Quads(BufferBuilder builder, Matrix4f pose, TextureAtlasSprite sprite, int spriteWidth, int spriteHeight) {

        private void nineSlice(GuiSpriteScaling.NineSlice.Border border, int x, int y, int width, int height) {
            int left = Math.min(border.left(), width / 2);
            int right = Math.min(border.right(), width / 2);
            int top = Math.min(border.top(), height / 2);
            int bottom = Math.min(border.bottom(), height / 2);
            // A side that already has the size of the sprite is not cut up.
            if (width == this.spriteWidth) {
                left = 0;
                right = 0;
            }
            if (height == this.spriteHeight) {
                top = 0;
                bottom = 0;
            }

            int[] xs = {0, left, width - right, width};
            int[] ys = {0, top, height - bottom, height};
            int[] us = {0, left, this.spriteWidth - right, this.spriteWidth};
            int[] vs = {0, top, this.spriteHeight - bottom, this.spriteHeight};
            for (int column = 0; column < 3; column++) {
                for (int row = 0; row < 3; row++) {
                    this.tile(
                            x + xs[column], y + ys[row], xs[column + 1] - xs[column], ys[row + 1] - ys[row],
                            us[column], vs[row], us[column + 1] - us[column], vs[row + 1] - vs[row]
                    );
                }
            }
        }

        private void tile(int x, int y, int width, int height, int u, int v, int tileWidth, int tileHeight) {
            if (width <= 0 || height <= 0) {
                return;
            }
            for (int offsetX = 0; offsetX < width; offsetX += tileWidth) {
                int quadWidth = Math.min(tileWidth, width - offsetX);
                for (int offsetY = 0; offsetY < height; offsetY += tileHeight) {
                    int quadHeight = Math.min(tileHeight, height - offsetY);
                    this.quad(x + offsetX, y + offsetY, quadWidth, quadHeight, u, v, quadWidth, quadHeight);
                }
            }
        }

        private void quad(int x, int y, int width, int height, int u, int v, int uWidth, int vHeight) {
            float minU = Mth.lerp((float) u / this.spriteWidth, this.sprite.getU0(), this.sprite.getU1());
            float maxU = Mth.lerp((float) (u + uWidth) / this.spriteWidth, this.sprite.getU0(), this.sprite.getU1());
            float minV = Mth.lerp((float) v / this.spriteHeight, this.sprite.getV0(), this.sprite.getV1());
            float maxV = Mth.lerp((float) (v + vHeight) / this.spriteHeight, this.sprite.getV0(), this.sprite.getV1());
            this.builder.vertex(this.pose, x, y, 0).uv(minU, minV).endVertex();
            this.builder.vertex(this.pose, x, y + height, 0).uv(minU, maxV).endVertex();
            this.builder.vertex(this.pose, x + width, y + height, 0).uv(maxU, maxV).endVertex();
            this.builder.vertex(this.pose, x + width, y, 0).uv(maxU, minV).endVertex();
        }
    }
}
