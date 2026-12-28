package com.daqem.uilib.gui.layout;

import net.minecraft.client.gui.layouts.LayoutElement;
import java.util.List;

/** One-shot placement in parent-local coordinates. Reapply after a size change. */
public final class Layouts {
    private Layouts() {}

    public enum Anchor { START, CENTER, END;
        int offset(int space) {
            return switch (this) {
                case START -> 0;
                case CENTER -> space / 2;
                case END -> space;
            };
        }
    }

    public static void anchor(LayoutElement child, int width, int height, Anchor horizontal, Anchor vertical, int dx, int dy) {
        child.setPosition(horizontal.offset(width - child.getWidth()) + dx, vertical.offset(height - child.getHeight()) + dy);
    }

    public static void row(int x, int y, int gap, List<? extends LayoutElement> children) {
        for (var child : children) {
            child.setPosition(x, y);
            x += child.getWidth() + gap;
        }
    }

    public static void column(int x, int y, int gap, List<? extends LayoutElement> children) {
        for (var child : children) {
            child.setPosition(x, y);
            y += child.getHeight() + gap;
        }
    }

    /** Each column and row fits its largest child. */
    public static void grid(int x, int y, int columns, int gap, List<? extends LayoutElement> children) {
        if (columns <= 0) throw new IllegalArgumentException("Expected positive column count");
        int[] widths = new int[columns];
        for (int i = 0; i < children.size(); i++) {
            widths[i % columns] = Math.max(widths[i % columns], children.get(i).getWidth());
        }
        int left = x;
        int height = 0;
        for (int i = 0; i < children.size(); i++) {
            var child = children.get(i);
            child.setPosition(left, y);
            height = Math.max(height, child.getHeight());
            left += widths[i % columns] + gap;
            if (i % columns == columns - 1) {
                left = x;
                y += height + gap;
                height = 0;
            }
        }
    }
}
