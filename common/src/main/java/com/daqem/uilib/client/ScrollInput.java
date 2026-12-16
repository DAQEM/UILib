package com.daqem.uilib.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;

/**
 * Keeps track of the mouse scroll that is being handled. Minecraft 1.20.1 only passes the vertical scroll on to
 * {@link GuiEventListener#mouseScrolled}.
 */
public final class ScrollInput {

    private static boolean active;
    private static double xOffset;
    private static double yOffset;

    private ScrollInput() {
    }

    public static void begin(double xOffset, double yOffset) {
        ScrollInput.active = true;
        ScrollInput.xOffset = xOffset;
        ScrollInput.yOffset = yOffset;
    }

    public static void end() {
        ScrollInput.active = false;
    }

    /**
     * The horizontal scroll with the mouse options applied, like vanilla does for the vertical scroll.
     */
    public static double getScrollX() {
        if (!active) {
            return 0.0;
        }
        Minecraft minecraft = Minecraft.getInstance();
        double offset = minecraft.options.discreteMouseScroll().get() ? Math.signum(xOffset) : xOffset;
        return offset * minecraft.options.mouseWheelSensitivity().get();
    }

    /**
     * The vertical scroll for a delta received from vanilla. On macOS, Forge passes horizontal scrolls on as vertical ones.
     */
    public static double getScrollY(double delta) {
        return active && yOffset == 0.0 ? 0.0 : delta;
    }
}
