package com.daqem.uilib.test;

import net.fabricmc.api.ClientModInitializer;

public class TestModFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TestMod.init();
    }
}
