package com.daqem.uilib;

import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.component.EmptyComponent;
import com.daqem.uilib.gui.component.InputComponent;
import com.daqem.uilib.gui.layout.DockPanel;
import com.daqem.uilib.gui.layout.Layouts;
import com.daqem.uilib.gui.widget.ScrollContainer2DWidget;
import com.daqem.uilib.gui.widget.ScrollContainerWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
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

    @Test void wheelGoesToHoveredChildBeforeScrollingParent() {
        var control = new InputComponent(0, 0, 32, 32, null) {
            @Override public boolean mouseScrolled(double x, double y, double dx, double dy) { return true; }
        };
        var root = new EmptyComponent(0, 0, 100, 160);
        root.addComponent(control);
        var vertical = new ScrollContainerWidget(100, 80);
        var both = new ScrollContainer2DWidget(100, 80);
        vertical.addComponent(root);
        both.addComponent(root);
        for (var area : List.of(vertical, both)) {
            assertTrue(area.mouseScrolled(10, 10, 0, -1));
            assertEquals(0, area.scrollAmount());
            assertTrue(area.mouseScrolled(50, 50, 0, -1));
            assertTrue(area.scrollAmount() > 0);
        }
    }

    @Test void twoAxisContainerCapturesChildDragOutsideItsBounds() {
        var dock = new DockPanel(null, DockPanel.Edge.LEFT, 40, 20, 80, Theme.DEFAULT, _ -> {});
        dock.updateParentPosition(0, 0, 100, 100);
        var area = new ScrollContainer2DWidget(100, 100) {
            // Bypass keyboard auto-scroll, which reads the running client's last input type.
            private GuiEventListener focus;
            @Override public void setFocused(GuiEventListener target) { focus = target; }
            @Override public GuiEventListener getFocused() { return focus; }
        };
        area.addComponent(dock);
        var button = new MouseButtonInfo(1, 0);
        assertTrue(area.mouseClicked(new MouseButtonEvent(38, 20, button), false));
        assertTrue(area.isDragging());
        var outside = new MouseButtonEvent(115, 20, button);
        assertTrue(area.mouseDragged(outside, 77, 0));
        area.mouseReleased(outside);
        assertFalse(area.isDragging());
        assertEquals(80, dock.extent());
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
