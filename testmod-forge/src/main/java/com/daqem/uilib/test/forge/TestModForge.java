package com.daqem.uilib.test.forge;

import com.daqem.uilib.test.TestMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(TestMod.MOD_ID)
public class TestModForge {

    public TestModForge() {
        // TestMod has client classes in its fields, and Forge 1.20.1 also constructs the mod on a dedicated server.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            TestMod.init();
        }
    }
}
