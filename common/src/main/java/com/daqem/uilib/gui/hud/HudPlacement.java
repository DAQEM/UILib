package com.daqem.uilib.gui.hud;

import java.util.Objects;

/** Immutable HUD settings. END offsets count inward. Coordinates and sizes are in GUI pixels. */
public record HudPlacement(Anchor horizontal, Anchor vertical, int offsetX, int offsetY,
                           float scale, float opacity, boolean visible) {
    public enum Anchor {
        START, CENTER, END;

        public int position(int space, int offset) {
            return switch (this) {
                case START -> offset;
                case CENTER -> space / 2 + offset;
                case END -> space - offset;
            };
        }

        public int offset(int space, int position) {
            return this == END ? space - position : position - position(space, 0);
        }

        Anchor cycle(int direction) {
            return values()[Math.floorMod(ordinal() + direction, values().length)];
        }

        static Anchor nearest(int space, int position) {
            if (space <= 0 || position == space / 2) return CENTER;
            if (position < space / 4) return START;
            return position > space * .75 ? END : CENTER;
        }
    }

    public HudPlacement {
        Objects.requireNonNull(horizontal);
        Objects.requireNonNull(vertical);
        if (!Float.isFinite(scale) || scale <= 0 || !(opacity >= 0 && opacity <= 1)) {
            throw new IllegalArgumentException("Expected positive scale and opacity in [0,1]");
        }
    }

    public int x(int screenWidth, int width) {
        return horizontal.position(screenWidth - Math.round(width * scale), offsetX);
    }

    public int y(int screenHeight, int height) {
        return vertical.position(screenHeight - Math.round(height * scale), offsetY);
    }

    /** Change alignment while keeping the current top left. Space excludes the scaled element. */
    public HudPlacement reanchor(int spaceX, int spaceY, Anchor h, Anchor v) {
        int x = horizontal.position(spaceX, offsetX);
        int y = vertical.position(spaceY, offsetY);
        return new HudPlacement(h, v, h.offset(spaceX, x), v.offset(spaceY, y), scale, opacity, visible);
    }

    /** Re-anchor at an absolute position, given the space left after subtracting the scaled size. */
    public HudPlacement move(int spaceX, int spaceY, int x, int y, boolean snap) {
        x = constrain(spaceX, x, snap);
        y = constrain(spaceY, y, snap);
        Anchor h = Anchor.nearest(spaceX, x);
        Anchor v = Anchor.nearest(spaceY, y);
        return new HudPlacement(h, v, h.offset(spaceX, x), v.offset(spaceY, y), scale, opacity, visible);
    }

    private static int constrain(int space, int position, boolean snap) {
        if (snap && Math.abs(position - space / 2) < 6) return space / 2;
        return Math.clamp(position, Math.min(0, space), Math.max(0, space));
    }
}
