package com.daqem.uilib.test;

import com.daqem.knot.Knot;
import com.daqem.knot.events.EventResult;
import com.daqem.uilib.api.widget.IInputValidatable;
import com.daqem.uilib.test.client.gui.TestScreen;
import com.daqem.uilib.test.client.gui.EditorDemoScreen;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

public class TestMod {
    public static final String MOD_ID = "uilib_test";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final KeyMapping.Category UI_LIB_CATEGORY = new KeyMapping.Category(getId("category"));
    public static final KeyMapping OPEN_TEST_MENU = new KeyMapping("key.uilib_test.open_test_menu", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), UI_LIB_CATEGORY);
    public static final KeyMapping OPEN_EDITOR = new KeyMapping("key.uilib_test.editor", InputConstants.Type.KEYBOARD, InputConstants.KEY_F12, UI_LIB_CATEGORY);

    public static void init() {
        Knot.KEY_MAPPING_REGISTRY.register(OPEN_TEST_MENU);
        Knot.KEY_MAPPING_REGISTRY.register(OPEN_EDITOR);
        Knot.Events.Client.RAW_INPUT_KEY_PRESSED.register((client, keyCode, scanCode, action, modifiers) -> {
            if (action == InputConstants.PRESS && client.gui.screen() == null && OPEN_EDITOR.matches(new KeyEvent(keyCode, scanCode, modifiers, false))) {
                client.gui.setScreen(new EditorDemoScreen());
                return EventResult.PASS;
            }
            if (action == InputConstants.PRESS && OPEN_TEST_MENU.matches(new KeyEvent(keyCode, scanCode, modifiers, false))) {
                Screen screen = client.gui.screen();
                if (screen instanceof TestScreen testScreen) {
                    if (testScreen.getFocused() instanceof IInputValidatable) {
                        return EventResult.PASS;
                    }
                    client.gui.setScreen(null);
                } else if (screen == null) {
                    client.gui.setScreen(new TestScreen());
                }
            }
            return EventResult.PASS;
        });
    }

    public static Identifier getId(String id) {
        return Identifier.fromNamespaceAndPath(MOD_ID, id);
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
