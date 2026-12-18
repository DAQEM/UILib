package com.daqem.uilib.test.client.gui;

import com.daqem.uilib.gui.component.AbstractComponent;
import com.daqem.uilib.gui.widget.*;
import com.daqem.uilib.test.TestMod;
import com.daqem.uilib.test.client.gui.component.sprite.TestSpriteComponent;
import com.daqem.uilib.util.ValidationErrors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;


public class TestWidgetsComponent extends AbstractComponent {

    private static final List<String> VALID_VALUES = List.of("test", "testen");

    public TestWidgetsComponent(int number) {
        super(0, 0, 200, 150);

        Component text = TestMod.translatable("component.test.number", number);

        TestSpriteComponent spriteComponent = new TestSpriteComponent(-10, -10, 220, 170);

        ButtonWidget button = new ButtonWidget(0, 0, 200, 20, text, b -> {
            if (Minecraft.getInstance().screen instanceof TestScreen screen) {
                screen.onClose();
            }
        });
        button.setTooltip(Tooltip.create(text));

        EditBoxWidget editBox = new ValidatedEditBox(Minecraft.getInstance().font, 0, 22, 200, 20, Component.literal("test"));
        editBox.setValue("This is a test!");
        editBox.setMaxLength(128);

        MultiLineEditBoxWidget multiLineEditBox = new ValidatedMultiLineEditBox(Minecraft.getInstance().font, 0, 44, 200, 60, text, Component.literal("test"));
        multiLineEditBox.setValue("This is a test!\nWith multiple lines!\nLine 3\nLine 4\nLine 5\nLine 6\nLine 7\nLine 8\nLine 9\nLine 10");

        CycleButtonWidget<Boolean> cycleButton = new CycleButtonWidget<>(0, 106, 200, 20, text, 0, true, () -> true, CycleButton.ValueListSupplier.create(List.of(true, false)), value -> value ? TestMod.translatable("component.test.true") : TestMod.translatable("component.test.false"));
        cycleButton.setTooltip(Tooltip.create(text));

        this.addComponent(spriteComponent);
        this.addWidget(button);
        this.addWidget(editBox);
        this.addWidget(multiLineEditBox);
        this.addWidget(cycleButton);
    }

    @Override
    public void extractRenderState(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, int parentWidth, int parentHeight) {
    }

    private static List<Component> validate(List<Component> list, String input) {
        if (input.length() < 6) {
            list.add(ValidationErrors.minLength(6));
        }
        if (!VALID_VALUES.contains(input)) {
            list.add(ValidationErrors.validValues(VALID_VALUES));
        }
        return list;
    }

    private static final class ValidatedEditBox extends EditBoxWidget {

        private ValidatedEditBox(Font font, int x, int y, int width, int height, Component title) {
            super(font, x, y, width, height, title);
        }

        @Override
        public List<Component> validateInput(String input) {
            return validate(super.validateInput(input), input);
        }
    }

    private static final class ValidatedMultiLineEditBox extends MultiLineEditBoxWidget {

        private ValidatedMultiLineEditBox(Font font, int x, int y, int width, int height, Component placeholder, Component title) {
            super(font, x, y, width, height, placeholder, title);
        }

        @Override
        public List<Component> validateInput(String input) {
            return validate(super.validateInput(input), input);
        }
    }
}
