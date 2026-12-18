package com.daqem.uilib.gui.widget;

import com.daqem.uilib.UILib;
import com.daqem.uilib.api.widget.IInputValidatable;
import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.util.GuiSprites;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class MultiLineEditBoxWidget extends MultiLineEditBox implements IWidget, IInputValidatable {

    private static final int DEFAULT_TEXT_COLOR = 0xFFE0E0E0;
    private static final int DEFAULT_CURSOR_COLOR = 0xFFD0D0D0;
    private static final int PLACEHOLDER_TEXT_COLOR = 0xCCE0E0E0;
    private static final int SELECTION_COLOR = 0xFF0000FF;
    private static final int CURSOR_BLINK_INTERVAL_MS = 300;

    private final Font font;
    private final Component placeholder;
    private final int textColor;
    private final boolean textShadow;
    private final int cursorColor;
    private final boolean showBackground;
    private final boolean showDecorations;
    private List<Component> inputValidationErrors = new ArrayList<>();
    private long focusedTime = Util.getMillis();

    public MultiLineEditBoxWidget(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component placeholder,
            Component title,
            int textColor,
            boolean textShadow,
            int cursorColor,
            boolean showBackground,
            boolean showDecorations
    ) {
        super(font, x, y, width, height, placeholder, title);
        this.font = font;
        this.placeholder = placeholder;
        this.textColor = textColor;
        this.textShadow = textShadow;
        this.cursorColor = cursorColor;
        this.showBackground = showBackground;
        this.showDecorations = showDecorations;
    }

    public MultiLineEditBoxWidget(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component placeholder,
            Component title,
            boolean showBackground,
            boolean showDecorations
    ) {
        this(font, x, y, width, height, placeholder, title, DEFAULT_TEXT_COLOR, false, DEFAULT_CURSOR_COLOR, showBackground, showDecorations);
    }

    public MultiLineEditBoxWidget(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component placeholder,
            Component title,
            int textColor,
            boolean textShadow,
            int cursorColor
    ) {
        this(font, x, y, width, height, placeholder, title, textColor, textShadow, cursorColor, true, true);
    }

    public MultiLineEditBoxWidget(
            Font font,
            int x,
            int y,
            int width,
            int height,
            Component placeholder,
            Component title
    ) {
        this(font, x, y, width, height, placeholder, title, DEFAULT_TEXT_COLOR, false, DEFAULT_CURSOR_COLOR, true, true);
    }

    public MultiLineEditBoxWidget(
            Component placeholder,
            Component title
    ) {
        this(Minecraft.getInstance().font, 0, 0, 200, 50, placeholder, title, DEFAULT_TEXT_COLOR, false, DEFAULT_CURSOR_COLOR, true, true);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

        List<Component> components = this.validateInput(getValue());
        if (components != null && !components.isEmpty()) {
            setInputValidationErrors(components);
        } else {
            clearInputValidationErrors();
        }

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
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Vanilla 1.20.1 handles the click on the widget itself first and then never gets to moving the cursor.
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (this.visible && button == InputConstants.MOUSE_BUTTON_LEFT && this.withinContentAreaPoint(mouseX, mouseY)) {
            this.textField.setSelecting(Screen.hasShiftDown());
            this.textField.seekCursorToPoint(
                    mouseX - this.getX() - this.innerPadding(),
                    mouseY - this.getY() - this.innerPadding() + this.scrollAmount()
            );
            return true;
        }
        return handled;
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

    @Override
    protected void renderBackground(@NotNull GuiGraphics guiGraphics) {
        if (!this.showBackground) {
            return;
        }
        if (hasInputValidationErrors()) {
            GuiSprites.blit(guiGraphics, UILib.getId("widget/text_field_error"), getX(), getY(), getWidth(), getHeight());
        } else {
            super.renderBackground(guiGraphics);
        }
    }

    @Override
    protected void renderDecorations(@NotNull GuiGraphics guiGraphics) {
        if (this.showDecorations) {
            super.renderDecorations(guiGraphics);
        } else if (this.scrollbarVisible()) {
            this.renderScrollBar(guiGraphics);
        }
    }

    /**
     * Vanilla 1.20.1 hardcodes the text color, text shadow and cursor color, so the contents are drawn here instead.
     */
    @Override
    protected void renderContents(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        String value = this.textField.value();
        int innerLeft = this.getX() + this.innerPadding();
        int innerTop = this.getY() + this.innerPadding();
        int lineHeight = this.font.lineHeight;

        if (value.isEmpty() && !this.isFocused()) {
            guiGraphics.drawWordWrap(this.font, this.placeholder, innerLeft, innerTop, this.width - this.totalInnerPadding(), PLACEHOLDER_TEXT_COLOR);
            return;
        }

        int cursor = this.textField.cursor();
        boolean showCursor = this.isFocused() && (Util.getMillis() - this.focusedTime) / CURSOR_BLINK_INTERVAL_MS % 2 == 0;
        boolean insertCursor = cursor < value.length();
        boolean hasDrawnCursor = false;
        int appendCursorX = innerLeft;
        int appendCursorY = innerTop;
        int lineTop = innerTop;

        for (MultilineTextField.StringView line : this.textField.iterateLines()) {
            String text = value.substring(line.beginIndex(), line.endIndex());
            if (this.withinContentAreaTopBottom(lineTop, lineTop + lineHeight)) {
                guiGraphics.drawString(this.font, text, innerLeft, lineTop, this.textColor, this.textShadow);
                if (showCursor && insertCursor && !hasDrawnCursor && cursor >= line.beginIndex() && cursor <= line.endIndex()) {
                    int cursorX = innerLeft + this.font.width(value.substring(line.beginIndex(), cursor));
                    guiGraphics.fill(cursorX, lineTop - 1, cursorX + 1, lineTop + lineHeight + 1, this.cursorColor);
                    hasDrawnCursor = true;
                }
            }
            appendCursorX = innerLeft + this.font.width(text);
            appendCursorY = lineTop;
            lineTop += lineHeight;
        }

        if (showCursor && !insertCursor && this.withinContentAreaTopBottom(appendCursorY, appendCursorY + lineHeight)) {
            guiGraphics.drawString(this.font, "_", appendCursorX, appendCursorY, this.cursorColor, this.textShadow);
        }

        if (this.textField.hasSelection()) {
            this.renderSelection(guiGraphics, value, innerLeft, innerTop, lineHeight);
        }
    }

    private void renderSelection(GuiGraphics guiGraphics, String value, int innerLeft, int innerTop, int lineHeight) {
        MultilineTextField.StringView selection = this.textField.getSelected();
        int lineTop = innerTop;
        for (MultilineTextField.StringView line : this.textField.iterateLines()) {
            if (line.beginIndex() > selection.endIndex()) {
                break;
            }
            if (selection.beginIndex() <= line.endIndex() && this.withinContentAreaTopBottom(lineTop, lineTop + lineHeight)) {
                int begin = this.font.width(value.substring(line.beginIndex(), Math.max(selection.beginIndex(), line.beginIndex())));
                int end = selection.endIndex() > line.endIndex()
                        ? this.width - this.innerPadding()
                        : this.font.width(value.substring(line.beginIndex(), selection.endIndex()));
                guiGraphics.fill(RenderType.guiTextHighlight(), innerLeft + begin, lineTop, innerLeft + end, lineTop + lineHeight, SELECTION_COLOR);
            }
            lineTop += lineHeight;
        }
    }
}
