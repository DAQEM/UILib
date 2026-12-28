package com.daqem.uilib.gui.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/** Register one measured element per editor entry. Save is called on committed edits only. */
public record HudElement(Component label, int width, int height, HudPlacement placement,
                         Renderer renderer, Consumer<HudPlacement> save) {
    @FunctionalInterface
    public interface Renderer {
        /** Render at local (0,0) with scale already applied. Apply opacity to your draw colors. */
        void draw(GuiGraphicsExtractor graphics, float opacity);
    }

    public HudElement {
        if (width <= 0 || height <= 0) throw new IllegalArgumentException("Empty HUD element");
    }

    public void draw(GuiGraphicsExtractor graphics, int screenWidth, int screenHeight, HudPlacement state) {
        if (!state.visible()) return;
        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(state.x(screenWidth, width), state.y(screenHeight, height));
            graphics.pose().scale(state.scale(), state.scale());
            renderer.draw(graphics, state.opacity());
        } finally {
            graphics.pose().popMatrix();
        }
    }
}
