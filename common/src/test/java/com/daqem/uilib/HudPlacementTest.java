package com.daqem.uilib;

import com.daqem.uilib.gui.hud.HudPlacement;
import org.junit.jupiter.api.Test;

import static com.daqem.uilib.gui.hud.HudPlacement.Anchor.*;
import static org.junit.jupiter.api.Assertions.*;

class HudPlacementTest {
    @Test void manualAnchorKeepsPositionAndChangesResizeBehavior() {
        var p = new HudPlacement(START, CENTER, 17, -4, 1.5f, .8f, true);
        var end = p.reanchor(271, 171, END, END);
        assertEquals(p.x(301, 20), end.x(301, 20));
        assertEquals(p.y(201, 20), end.y(201, 20));
        assertEquals(p.x(301, 20) + 60, end.x(361, 20));
    }

    @Test void offsetsRoundTripAfterScalingAndResizing() {
        var p = new HudPlacement(END, CENTER, 7, -4, 1.5f, .8f, true);
        assertEquals(263, p.x(300, 20));
        assertEquals(81, p.y(200, 20));
        for (int x = 0; x <= 270; x++) {
            assertEquals(x, p.move(270, 170, x, 20, false).x(300, 20));
        }
        assertEquals(CENTER, p.move(270, 170, 132, 20, true).horizontal());
        assertEquals(0, p.move(270, 170, 132, 20, true).offsetX());
        assertThrows(IllegalArgumentException.class, () -> new HudPlacement(START, START, 0, 0, Float.NaN, 1, true));
    }
}
