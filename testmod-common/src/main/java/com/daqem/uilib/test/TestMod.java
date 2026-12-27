package com.daqem.uilib.test;

import com.daqem.knot.Knot;
import com.daqem.uilib.api.widget.IInputValidatable;
import com.daqem.uilib.test.client.gui.TestScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class TestMod {
    public static final String MOD_ID = "uilib_test";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final String UI_LIB_CATEGORY = "key.category.uilib_test.category";
    public static final KeyMapping OPEN_TEST_MENU = new KeyMapping("key.uilib_test.open_test_menu", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), UI_LIB_CATEGORY);

    public static void init() {
        Knot.KEY_MAPPING_REGISTRY.register(OPEN_TEST_MENU);
        Knot.Events.Client.Tick.CLIENT_POST.register(client -> {
            while (OPEN_TEST_MENU.consumeClick()) {
                Screen screen = client.screen;

                if (screen instanceof TestScreen testScreen) {
                    if (testScreen.getFocused() instanceof IInputValidatable) {
                        return;
                    }
                    client.setScreen(null);
                } else if (screen == null) {
                    client.setScreen(new TestScreen());
                }
            }
        });
    }

    public static ResourceLocation getId(String id) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, id);
    }

    public static MutableComponent translatable(String str) {
        return Component.translatable(MOD_ID + "." + str);
    }

    public static MutableComponent translatable(String str, Object... objects) {
        return Component.translatable(MOD_ID + "." + str, objects);
    }

    public static MutableComponent literal(String str) {
        return Component.literal(str);
    }
}
