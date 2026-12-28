package com.daqem.uilib.gui.form;

import com.daqem.uilib.UILib;
import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.widget.ButtonWidget;
import com.daqem.uilib.gui.widget.MultiLineEditBoxWidget;
import com.daqem.uilib.mixin.MultiLineEditBoxAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Whence;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Function;
import java.util.regex.Pattern;

/** Formatting toolbar, plain-text source and live preview. The application owns the source format. */
public class RichTextEditor extends EmptyComponent {
    public record Format(Component label, String prefix, String suffix) {}
    private static final Pattern MARKUP = Pattern.compile("(\\*\\*|~~|_)(.+?)\\1");
    private final MultiLineEditBoxWidget source;
    private final RichTextView preview;

    public RichTextEditor(Font font, int width, int height, Component title, Theme theme, Field<String> field) {
        this(font, width, height, title, theme, field, RichTextEditor::inline,
                List.of(new Format(UILib.translatable("form.bold"), "**", "**"),
                        new Format(UILib.translatable("form.italic"), "_", "_"),
                        new Format(UILib.translatable("form.strike"), "~~", "~~")));
    }

    public RichTextEditor(Font font, int width, int height, Component title, Theme theme, Field<String> field,
                          Function<String, Component> parse, List<Format> formats) {
        super(0, 0, width, height);
        int half = width / 2;
        source = new MultiLineEditBoxWidget(font, 0, 22, half - 8, height - 22, Component.empty(), title) {
            @Override public List<Component> validateInput(String input) { return field.getInputValidationErrors(); }
        };
        preview = new RichTextView(font, width - half - 6, height - 22, UILib.translatable("form.preview"), theme);
        preview.setPosition(half, 22);
        source.setValue(field.get());
        preview.setContent(parse.apply(source.getValue()));
        source.setValueListener(value -> {
            field.submit(value);
            preview.setContent(parse.apply(value));
        });
        for (int i = 0; i < formats.size(); i++) {
            Format f = formats.get(i);
            int x = i * width / formats.size();
            addWidget(new ButtonWidget(x, 0, (i + 1) * width / formats.size() - x, 20, f.label,
                    _ -> wrap(f.prefix, f.suffix)) {
                @Override public boolean shouldTakeFocusAfterInteraction() { return false; }
            });
        }
        addWidget(source);
        addWidget(preview);
    }

    public MultiLineEditBoxWidget source() { return source; }
    public RichTextView preview() { return preview; }

    /** Wrap the selection or put the insertion point between the markers. */
    public void wrap(String prefix, String suffix) {
        var text = ((MultiLineEditBoxAccessor) source).uilib$textField();
        var selection = text.getSelectedText();
        int expected = text.value().length() + prefix.length() + suffix.length();
        if (expected > text.characterLimit()) return;
        text.insertText(prefix + selection + suffix);
        if (selection.isEmpty() && text.value().length() == expected) {
            text.setSelecting(false);
            text.seekCursor(Whence.RELATIVE, -suffix.length());
        }
    }

    /** Minimal non-nesting inline markup. Unmatched markers remain literal. */
    public static Component inline(String input) {
        var out = Component.empty();
        var matcher = MARKUP.matcher(input);
        int offset = 0;
        while (matcher.find()) {
            var style = switch (matcher.group(1)) {
                case "**" -> ChatFormatting.BOLD;
                case "~~" -> ChatFormatting.STRIKETHROUGH;
                default -> ChatFormatting.ITALIC;
            };
            out.append(input.substring(offset, matcher.start()));
            out.append(Component.literal(matcher.group(2)).withStyle(style));
            offset = matcher.end();
        }
        return out.append(input.substring(offset));
    }
}
