package com.daqem.uilib.test.neoforge;

import com.daqem.uilib.test.TestMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;

@Mod(value = TestMod.MOD_ID, dist = Dist.CLIENT)
public class TestModNeoForge {

    public TestModNeoForge() {
        TestMod.init();
    }
}
