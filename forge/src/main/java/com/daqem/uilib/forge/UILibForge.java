package com.daqem.uilib.forge;

import com.daqem.knot.api.platform.Platform;
import com.daqem.uilib.UILib;
import net.minecraftforge.fml.common.Mod;

@Mod(UILib.MOD_ID)
public class UILibForge {

    public UILibForge() {
        Platform.INFO.executeOnPhysicalClient(() -> UILib::initClient);
    }
}
