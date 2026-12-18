package com.daqem.uilib.client;

import com.daqem.uilib.UILib;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Backport of the menu background blur of newer Minecraft versions, which 1.20.1 does not have. Blurs everything that has
 * been drawn so far.
 */
public final class BlurEffect implements ResourceManagerReloadListener {

    public static final BlurEffect INSTANCE = new BlurEffect();
    public static final ResourceLocation ID = UILib.getId("shaders/post/blur.json");

    private @Nullable PostChain postChain;
    private boolean failed;
    private int width;
    private int height;

    private BlurEffect() {
    }

    public void render(GuiGraphics guiGraphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        RenderTarget renderTarget = minecraft.getMainRenderTarget();
        PostChain postChain = this.getPostChain(minecraft, renderTarget);
        if (postChain == null) {
            return;
        }
        if (this.width != renderTarget.width || this.height != renderTarget.height) {
            this.width = renderTarget.width;
            this.height = renderTarget.height;
            postChain.resize(this.width, this.height);
        }

        guiGraphics.flush();
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.resetTextureMatrix();
        postChain.process(partialTick);
        renderTarget.bindWrite(true);
        RenderSystem.defaultBlendFunc();
    }

    private @Nullable PostChain getPostChain(Minecraft minecraft, RenderTarget renderTarget) {
        if (this.postChain == null && !this.failed) {
            try {
                this.postChain = new PostChain(minecraft.getTextureManager(), minecraft.getResourceManager(), renderTarget, ID);
                this.width = 0;
                this.height = 0;
            } catch (Exception exception) {
                // Screens stay usable without the blur, so this must not be retried every frame or crash the game.
                UILib.LOGGER.error("Failed to load shader: {}", ID, exception);
                this.failed = true;
            }
        }
        return this.postChain;
    }

    @Override
    public void onResourceManagerReload(@NotNull ResourceManager resourceManager) {
        if (this.postChain != null) {
            this.postChain.close();
            this.postChain = null;
        }
        this.failed = false;
    }

    @Override
    public @NotNull String getName() {
        return ID.toString();
    }
}
