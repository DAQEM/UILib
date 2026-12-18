package com.daqem.uilib.forge;

import com.daqem.uilib.client.BlurEffect;
import com.daqem.uilib.client.sprite.GuiSpriteManager;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

final class UILibForgeClient {

    private UILibForgeClient() {
    }

    static void init(IEventBus modEventBus) {
        modEventBus.addListener(UILibForgeClient::registerReloadListeners);
    }

    private static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(GuiSpriteManager.INSTANCE);
        event.registerReloadListener(BlurEffect.INSTANCE);
    }
}
