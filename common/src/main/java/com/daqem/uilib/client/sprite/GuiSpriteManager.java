package com.daqem.uilib.client.sprite;

import com.daqem.uilib.UILib;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Backport of the GUI sprite atlas of newer Minecraft versions, which 1.20.1 does not have.
 * <p>
 * Every {@code assets/<namespace>/textures/gui/sprites/<path>.png} is available as the sprite {@code <namespace>:<path>}
 * and its {@code .mcmeta} decides how it scales, just like on newer versions. The vanilla sprites that mods commonly use are
 * cut out of the 1.20.1 texture sheets by {@code assets/uilib/atlases/gui.json}, so resource packs made for 1.20.1 apply to
 * them.
 */
public final class GuiSpriteManager implements PreparableReloadListener {

    public static final GuiSpriteManager INSTANCE = new GuiSpriteManager();
    public static final ResourceLocation ID = UILib.getId("gui");
    public static final ResourceLocation TEXTURE = UILib.getId("textures/atlas/gui.png");

    private static final FileToIdConverter SPRITE_FILES = new FileToIdConverter("textures/gui/sprites", ".png");
    private static final Map<ResourceLocation, GuiSpriteScaling> SHEET_SPRITE_SCALINGS = createSheetSpriteScalings();

    private @Nullable TextureAtlas atlas;
    private Map<ResourceLocation, GuiSpriteScaling> scalings = Map.of();

    private GuiSpriteManager() {
    }

    /**
     * The sprite, the missing texture if there is no such sprite, or {@code null} if the resources are not loaded yet.
     */
    public @Nullable TextureAtlasSprite getSprite(ResourceLocation sprite) {
        return this.atlas == null ? null : this.atlas.getSprite(sprite);
    }

    public GuiSpriteScaling getScaling(TextureAtlasSprite sprite) {
        return this.scalings.getOrDefault(sprite.contents().name(), GuiSpriteScaling.DEFAULT);
    }

    @Override
    public @NotNull CompletableFuture<Void> reload(@NotNull PreparationBarrier barrier, @NotNull ResourceManager resourceManager, @NotNull ProfilerFiller preparationsProfiler, @NotNull ProfilerFiller reloadProfiler, @NotNull Executor backgroundExecutor, @NotNull Executor gameExecutor) {
        if (this.atlas == null) {
            // Not possible any earlier, because the atlas asks the graphics card for its maximum texture size.
            this.atlas = new TextureAtlas(TEXTURE);
            Minecraft.getInstance().getTextureManager().register(TEXTURE, this.atlas);
        }
        TextureAtlas atlas = this.atlas;

        CompletableFuture<SpriteLoader.Preparations> sprites = SpriteLoader.create(atlas)
                .loadAndStitch(resourceManager, ID, 0, backgroundExecutor)
                .thenCompose(SpriteLoader.Preparations::waitForUpload);
        CompletableFuture<Map<ResourceLocation, GuiSpriteScaling>> scalings = CompletableFuture.supplyAsync(
                () -> loadScalings(resourceManager), backgroundExecutor);

        return CompletableFuture.allOf(sprites, scalings)
                .thenCompose(barrier::wait)
                .thenRunAsync(() -> {
                    reloadProfiler.startTick();
                    reloadProfiler.push("upload");
                    atlas.upload(sprites.join());
                    this.scalings = scalings.join();
                    reloadProfiler.pop();
                    reloadProfiler.endTick();
                }, gameExecutor);
    }

    @Override
    public @NotNull String getName() {
        return ID.toString();
    }

    private static Map<ResourceLocation, GuiSpriteScaling> loadScalings(ResourceManager resourceManager) {
        Map<ResourceLocation, GuiSpriteScaling> scalings = new HashMap<>(SHEET_SPRITE_SCALINGS);
        SPRITE_FILES.listMatchingResources(resourceManager).forEach((file, resource) -> {
            GuiSpriteScaling scaling = GuiSpriteScaling.DEFAULT;
            try {
                scaling = resource.metadata().getSection(GuiSpriteScaling.METADATA_SECTION).orElse(GuiSpriteScaling.DEFAULT);
            } catch (Exception exception) {
                UILib.LOGGER.error("Unable to parse metadata from {}", file, exception);
            }
            scalings.put(SPRITE_FILES.fileToId(file), scaling);
        });
        return Map.copyOf(scalings);
    }

    /**
     * The 1.20.1 texture sheets have no scaling metadata, vanilla hardcodes it where it draws them.
     */
    private static Map<ResourceLocation, GuiSpriteScaling> createSheetSpriteScalings() {
        Map<ResourceLocation, GuiSpriteScaling> scalings = new HashMap<>();
        GuiSpriteScaling button = new GuiSpriteScaling.NineSlice(200, 20, new GuiSpriteScaling.NineSlice.Border(20, 4, 20, 4));
        for (String sprite : new String[]{
                "widget/button", "widget/button_disabled", "widget/button_highlighted",
                "widget/slider", "widget/slider_highlighted", "widget/slider_handle", "widget/slider_handle_highlighted"
        }) {
            scalings.put(new ResourceLocation(sprite), button);
        }
        GuiSpriteScaling tab = new GuiSpriteScaling.NineSlice(130, 24, new GuiSpriteScaling.NineSlice.Border(2, 2, 2, 0));
        for (String sprite : new String[]{"widget/tab", "widget/tab_highlighted", "widget/tab_selected", "widget/tab_selected_highlighted"}) {
            scalings.put(new ResourceLocation(sprite), tab);
        }
        scalings.put(new ResourceLocation("advancements/title_box"), new GuiSpriteScaling.NineSlice(200, 26, new GuiSpriteScaling.NineSlice.Border(10)));
        scalings.put(new ResourceLocation("recipe_book/overlay_recipe"), new GuiSpriteScaling.NineSlice(32, 32, new GuiSpriteScaling.NineSlice.Border(4)));
        return scalings;
    }
}
