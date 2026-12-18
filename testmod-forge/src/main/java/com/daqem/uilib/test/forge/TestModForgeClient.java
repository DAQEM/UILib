package com.daqem.uilib.test.forge;

import com.daqem.uilib.api.widget.IInputValidatable;
import com.daqem.uilib.test.TestMod;
import com.daqem.uilib.test.client.gui.TestScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Forge 1.20.1 has separate buses for game and mod events, and a subscriber can only listen to one of them.
 */
public final class TestModForgeClient {

    private TestModForgeClient() {
    }

    @Mod.EventBusSubscriber(modid = TestMod.MOD_ID, value = Dist.CLIENT)
    public static final class GameEvents {

        @SubscribeEvent
        public static void onKeyInput(InputEvent.Key event) {
            // Check if the action is a Press (1)
            if (event.getAction() == InputConstants.PRESS) {
                // Check if the key matches the configured KeyMapping
                if (TestMod.OPEN_TEST_MENU.matches(event.getKey(), event.getScanCode())) {
                    Minecraft client = Minecraft.getInstance();
                    Screen screen = client.screen;

                    if (screen instanceof TestScreen testScreen) {
                        // If focusing a validatable widget (like a text box), ignore the toggle to allow typing
                        if (testScreen.getFocused() instanceof IInputValidatable) {
                            return;
                        }
                        client.setScreen(null);
                    } else if (screen == null) {
                        client.setScreen(new TestScreen());
                    }
                }
            }
        }
    }

    @Mod.EventBusSubscriber(modid = TestMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            event.register(TestMod.OPEN_TEST_MENU);
        }
    }
}
