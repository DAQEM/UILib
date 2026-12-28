package com.daqem.uilib;

import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.component.InputComponent;
import com.daqem.uilib.gui.layout.DockPanel;
import com.daqem.uilib.gui.layout.Layouts;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComponentTest {
    @Test void orderAndOffsets() {
        var root = new InputComponent(12, 3, 100, 100, null);
        var a = new InputComponent(4, 6, 8, 8, null);
        var b = new InputComponent(0, 0, 30, 20, null);
        b.setRenderBeforeParent(true);
        root.addComponents(List.of(a, b));
        root.updateParentPosition(5, 5, 200, 200);
        assertEquals(List.of(b, root, a), InputComponent.listeners(List.of(root)));
        assertTrue(a.isMouseOver(21, 14));
        assertFalse(a.isMouseOver(29, 14));
        assertEquals(21, a.getRectangle().left());
    }

    @Test void gridAndDrag() {
        var a = new EmptyComponent(0, 0, 8, 8);
        var b = new EmptyComponent(0, 0, 20, 12);
        var c = new EmptyComponent(0, 0, 10, 4);
        Layouts.grid(1, 2, 2, 3, List.of(a, b, c));
        assertEquals(14, b.getX());
        assertEquals(17, c.getY());
        var dock = new DockPanel(null, DockPanel.Edge.RIGHT, 40, 20, 80, Theme.DEFAULT, _ -> {});
        dock.updateParentPosition(5, 0, 100, 100);
        var button = new MouseButtonInfo(1, 0);
        assertTrue(dock.mouseClicked(new MouseButtonEvent(65, 20, button), false));
        dock.mouseDragged(new MouseButtonEvent(10, 20, button), -55, 0);
        assertEquals(80, dock.extent());
        assertEquals(25, dock.getTotalX());
        assertEquals(.5, Theme.animate(0, 1, 50, 100));
    }
}
