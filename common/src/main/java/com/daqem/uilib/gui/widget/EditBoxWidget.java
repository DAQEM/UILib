package com.daqem.uilib.gui.widget;

import com.daqem.uilib.api.widget.IInputValidatable;
import com.daqem.uilib.api.widget.IWidget;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EditBoxWidget extends EditBox implements IWidget, IInputValidatable {

    private static final long MILLIS_PER_TICK = 50L;

    private List<Component> inputValidationErrors = new ArrayList<>();
    private long focusedTime = Util.getMillis();

    public EditBoxWidget(Font font, int width, int height, Component title) {
        super(font, 0, 0, width, height, title);
    }

    public EditBoxWidget(Font font, int x, int y, int width, int height, Component title) {
        super(font, x, y, width, height, title);
    }

    public EditBoxWidget(Font font, int x, int y, int width, int height, @Nullable EditBox editBox, Component title) {
        super(font, x, y, width, height, editBox, title);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        List<Component> components = this.validateInput(getValue());
        if (components != null && !components.isEmpty()) {
            setInputValidationErrors(components);
        } else {
            clearInputValidationErrors();
        }

        // Vanilla 1.20.1 needs the screen to tick the edit box, otherwise the cursor does not blink.
        this.frame = (int) ((Util.getMillis() - this.focusedTime) / MILLIS_PER_TICK);
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

        List<Component> tooltip = getInputValidationErrorsTooltip();
        Minecraft minecraft = Minecraft.getInstance();
        if (tooltip != null && minecraft.screen != null && (isHovered() || isFocused() && minecraft.getLastInputType().isKeyboard())) {
            minecraft.screen.setTooltipForNextRenderPass(
                    Language.getInstance().getVisualOrder(new ArrayList<>(tooltip)),
                    this.createTooltipPositioner(),
                    isFocused()
            );
        }
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (focused) {
            this.focusedTime = Util.getMillis();
        }
    }

    @Override
    public List<Component> getInputValidationErrors() {
        if (this.inputValidationErrors == null) {
            this.inputValidationErrors = new ArrayList<>();
        }
        return this.inputValidationErrors;
    }

    @Override
    public void setInputValidationErrors(List<Component> errors) {
        if (errors == null) {
            errors = new ArrayList<>();
        }
        this.inputValidationErrors = errors;
    }
}
