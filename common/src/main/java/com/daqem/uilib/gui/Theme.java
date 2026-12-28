package com.daqem.uilib.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import java.util.Map;

/** Immutable ARGB palette and named GUI sprites. Pass a theme per view. */
public record Theme(int background, int panel, int border, int text, int accent, int error,
                    Map<String, Identifier> sprites) {
    public static final Theme DEFAULT = new Theme(0xFF131822, 0xFF242E40, 0xFF61718E, 0xFFF2F6FF,
            0xFF63D6C1, 0xFFFF8585, Map.of());

    public Theme { sprites = Map.copyOf(sprites); }

    public void sprite(GuiGraphicsExtractor g, String key, int x, int y, int w, int h) {
        if (sprites.containsKey(key)) g.blitSprite(GuiPipeline.TEXTURED, sprites.get(key), x, y, w, h);
    }

    public static void item(GuiGraphicsExtractor g, ItemStack stack, int x, int y, int size) {
        if (size <= 0 || stack.isEmpty()) return;
        g.pose().pushMatrix();
        try {
            g.pose().translate(x, y);
            g.pose().scale(size / 16f, size / 16f);
            g.item(stack, 0, 0);
        } finally {
            g.pose().popMatrix();
        }
    }

    public void progress(GuiGraphicsExtractor g, int x, int y, int width, int height, double fraction) {
        g.fill(x, y, x + width, y + height, panel);
        int filled = (int) Math.round(width * Math.clamp(fraction, 0, 1));
        if (filled > 0) g.fill(x, y, x + filled, y + height, accent);
    }

    /** Smoothstep interpolation, clamped outside the interval. Use a monotonic clock. */
    public static double animate(double from, double to, long elapsedMillis, long durationMillis) {
        double t = durationMillis <= 0 ? 1 : Math.clamp((double) elapsedMillis / durationMillis, 0, 1);
        return from + (to - from) * t * t * (3 - 2 * t);
    }
}
