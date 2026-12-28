package com.daqem.uilib.gui.form;

import com.daqem.uilib.api.widget.IWidget;
import com.daqem.uilib.gui.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractTextAreaWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Scrollable styled component preview. Lines are wrapped on change and drawn only inside the viewport. */
public class RichTextView extends AbstractTextAreaWidget implements IWidget {
    private final Font font;
    private final Theme theme;
    private Component content = Component.empty();
    private List<FormattedCharSequence> lines = List.of();
    private int wrappedWidth;

    public RichTextView(Font font, int width, int height, Component title, Theme theme) {
        super(0, 0, width, height, title, defaultSettings(font.lineHeight), true, false);
        this.font = font;
        this.theme = theme;
    }

    public void setContent(Component content) {
        this.content = content;
        wrappedWidth = width;
        lines = font.split(content, Math.max(1, width - totalInnerPadding()));
        refreshScrollAmount();
    }

    @Override protected int getInnerHeight() { return lines.size() * font.lineHeight; }

    @Override protected void extractContents(GuiGraphicsExtractor graphics) {
        if (wrappedWidth != width) setContent(content);
        int first = Math.max(0, ((int) scrollAmount() - innerPadding()) / font.lineHeight);
        int end = Math.min(lines.size(), first + height / font.lineHeight + 2);
        for (int i = first; i < end; i++) {
            graphics.text(font, lines.get(i), getInnerLeft(), getInnerTop() + i * font.lineHeight, theme.text(), false);
        }
    }

    @Override protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
        output.add(NarratedElementType.HINT, content);
    }
}
