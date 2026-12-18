package com.daqem.uilib.fabric;

import com.daqem.uilib.client.BlurEffect;
import com.daqem.uilib.client.sprite.GuiSpriteManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class UILibFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ResourceManagerHelper resources = ResourceManagerHelper.get(PackType.CLIENT_RESOURCES);
        resources.registerReloadListener(new IdentifiedReloadListener(GuiSpriteManager.ID, GuiSpriteManager.INSTANCE));
        resources.registerReloadListener(new IdentifiedReloadListener(BlurEffect.ID, BlurEffect.INSTANCE));
    }

    /**
     * Fabric API needs an id for every reload listener.
     */
    private record IdentifiedReloadListener(ResourceLocation id, PreparableReloadListener listener) implements IdentifiableResourceReloadListener {

        @Override
        public ResourceLocation getFabricId() {
            return this.id;
        }

        @Override
        public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager resourceManager, ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor, Executor gameExecutor) {
            return this.listener.reload(barrier, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor);
        }

        @Override
        public String getName() {
            return this.listener.getName();
        }
    }
}
