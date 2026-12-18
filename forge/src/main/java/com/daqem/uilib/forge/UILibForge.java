package com.daqem.uilib.forge;

import com.daqem.uilib.UILib;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(UILib.MOD_ID)
public class UILibForge {

    public UILibForge() {
        // Forge 1.20.1 also constructs client mods on a dedicated server, which does not have any of the client classes.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            UILibForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }
}
