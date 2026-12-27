package com.daqem.uilib.test.forge;

import com.daqem.knot.api.platform.Platform;
import com.daqem.uilib.test.TestMod;
import net.minecraftforge.fml.common.Mod;

@Mod(TestMod.MOD_ID)
public class TestModForge {

    public TestModForge() {
        Platform.INFO.executeOnPhysicalClient(() -> TestMod::init);
    }
}
