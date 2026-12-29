package com.daqem.uilib;

import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.graph.GraphCanvas;
import com.daqem.uilib.gui.graph.GraphCanvas.*;
import com.daqem.uilib.gui.graph.Viewport;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GraphCanvasTest {
    private static class Canvas extends GraphCanvas<String> {
        List<Node<String>> change;
        Edge<String> proposal;

        Canvas() {
            super(10, 20, 320, 180, null, Theme.DEFAULT);
            setGraph(List.of(new Node<>("a", 8, 8, 30, 20), new Node<>("b", 50, 8, 15, 20),
                    new Node<>("c", 30, 60, 30, 30)), List.of(new Edge<>("a", "c"), new Edge<>("b", "c")));
        }

        @Override protected void moved(List<Node<String>> changed) { change = changed; }

        @Override protected void connect(String from, Optional<String> to, double x, double y) {
            proposal = new Edge<>(from, to.orElse(null));
        }
    }

    private MouseButtonEvent mouse(int x, int y) {
        return new MouseButtonEvent(x, y, new MouseButtonInfo(1, 0));
    }

    @Test void cursorAnchoringAndPan() {
        var canvas = new Canvas();
        canvas.setCamera(new Viewport(-24, 15, 2));
        double x = canvas.worldX(66), y = canvas.worldY(38);
        canvas.mouseScrolled(66, 38, 0, 100);
        assertEquals(x, canvas.worldX(66), 1e-8);
        assertEquals(y, canvas.worldY(38), 1e-8);
        assertEquals(8, canvas.camera().zoom());
        canvas.setCamera(canvas.camera().pan(8, -8));
        assertEquals(x - 1, canvas.worldX(66), 1e-8);
        canvas.fit();
        for (var n : canvas.nodes()) {
            var b = canvas.bounds(n);
            assertEquals(n.id(), canvas.hit(b.x() + 2, b.midY()).orElseThrow());
        }
    }

    @Test void boxSelectAndSnapAsGroup() {
        var canvas = new Canvas();
        canvas.mouseClicked(mouse(12, 21), false);
        canvas.mouseReleased(mouse(80, 55));
        assertEquals(Set.of("a", "b"), canvas.selection());
        canvas.mouseClicked(mouse(22, 32), false);
        canvas.mouseDragged(mouse(33, 37), 11, 5);
        assertNull(canvas.change);
        canvas.mouseReleased(mouse(33, 37));
        assertEquals(2, canvas.change.size());
        assertEquals(16, canvas.change.getFirst().x());
        assertEquals(58, canvas.change.getLast().x());
        assertEquals(16, canvas.change.getLast().y());
    }

    @Test void interruptedDragRollsBackWithoutCommitting() {
        var canvas = new Canvas();
        var before = canvas.nodes();
        canvas.mouseClicked(mouse(22, 32), false);
        canvas.mouseDragged(mouse(45, 54), 23, 22);
        assertNotEquals(before, canvas.nodes());
        canvas.cancelPointer();
        assertEquals(before, canvas.nodes());
        assertNull(canvas.change);
        assertFalse(canvas.mouseReleased(mouse(45, 54)));
    }

    @Test void keyboardCanNavigateAndNudgeWithoutAPointer() {
        var canvas = new Canvas();
        var space = new KeyEvent(InputConstants.KEY_SPACE, 32, 0, false);
        canvas.keyPressed(space);
        assertEquals(Set.of("a"), canvas.selection());
        canvas.keyPressed(new KeyEvent(InputConstants.KEY_RIGHT, 0, 0, false));
        assertEquals(9, canvas.change.getFirst().x());
        canvas.keyPressed(space);
        assertEquals(Set.of("b"), canvas.selection());
        canvas.keyPressed(new KeyEvent(InputConstants.KEY_MINUS, 0, 0, false));
        assertTrue(canvas.camera().zoom() < 1);
        assertEquals(57.5, canvas.worldX(170), 1e-8);
        canvas.keyPressed(new KeyEvent(InputConstants.KEY_HOME, 0, 0, false));
        assertTrue(canvas.camera().zoom() > 1);
    }

    @Test void minimapRecentersAndDoesNotPassInputToUnderlyingNodes() {
        var canvas = new Canvas();
        canvas.setGraph(List.of(new Node<>("wide", 0, 0, 320, 180)), List.of());
        assertTrue(canvas.hit(286, 172).isEmpty());
        canvas.setCamera(new Viewport(0, 0, 2));
        canvas.mouseClicked(mouse(286, 172), false);
        canvas.mouseReleased(mouse(286, 172));
        assertEquals(160, canvas.worldX(170), 1e-8);
        assertEquals(90, canvas.worldY(110), 1e-8);
        assertTrue(canvas.selection().isEmpty());
    }

    @Test void handlesProposeWithoutMutatingEdges() {
        var canvas = new Canvas();
        canvas.mouseClicked(mouse(48, 38), false);
        canvas.mouseReleased(mouse(62, 33));
        assertEquals(new Edge<>("a", "b"), canvas.proposal);
        assertEquals(List.of(new Edge<>("a", "c"), new Edge<>("b", "c")), canvas.edges());
        canvas.mouseClicked(mouse(48, 38), false);
        canvas.mouseReleased(mouse(180, 95));
        assertEquals(new Edge<>("a", null), canvas.proposal);
    }
}
