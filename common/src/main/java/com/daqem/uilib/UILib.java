package com.daqem.uilib;


import com.daqem.knot.Knot;
import com.daqem.uilib.client.BlurEffect;
import com.daqem.uilib.client.sprite.GuiSpriteManager;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class UILib {

    public static final Logger LOGGER = LogUtils.getLogger();
    public static final String MOD_ID = "uilib";

    public static MutableComponent translatable(String resourceKey) {
        return Component.translatable(MOD_ID + "." + resourceKey);
    }

    public static MutableComponent translatable(String resourceKey, Object... args) {
        return Component.translatable(MOD_ID + "." + resourceKey, args);
    }

    public static void initClient() {
        Knot.RELOAD_REGISTRY.registerAssets(GuiSpriteManager.ID, GuiSpriteManager.INSTANCE);
        Knot.RELOAD_REGISTRY.registerAssets(BlurEffect.ID, BlurEffect.INSTANCE);
    }

    public static ResourceLocation getId(String location) {
        return new ResourceLocation(MOD_ID, location);
    }
}
