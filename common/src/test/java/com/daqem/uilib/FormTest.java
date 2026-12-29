package com.daqem.uilib;

import com.daqem.uilib.gui.Theme;
import com.daqem.uilib.gui.form.*;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class FormTest {
    @Test void inlineMarkupLeavesUnmatchedTextIntact() {
        var text = RichTextEditor.inline("a **bold** _word_ ~~old~~ **open");
        assertEquals("a bold word old **open", text.getString());
        assertTrue(text.getSiblings().stream().anyMatch(span -> span.getStyle().isBold()));
        assertTrue(text.getSiblings().stream().anyMatch(span -> span.getStyle().isItalic()));
        assertTrue(text.getSiblings().stream().anyMatch(span -> span.getStyle().isStrikethrough()));
    }

    @Test void rejectionRetainsAcceptedValueAndAllowsRetry() {
        var changes = new ArrayList<Integer>();
        var field = new Field<>(1, n -> n < 0 ? List.of(Component.literal("negative")) : List.of(), changes::add);
        assertFalse(field.submit(-1));
        assertTrue(field.hasInputValidationErrors());
        assertEquals(1, field.get());
        assertTrue(field.submit(2));
        assertTrue(field.submit(2));
        assertFalse(field.hasInputValidationErrors());
        assertEquals(List.of(2), changes);
    }

    @Test void numericDraftDoesNotEscapeValidationAndWheelUsesDecimalSteps() {
        var changes = new ArrayList<Double>();
        var value = new Field<>(.2, changes::add);
        var number = new NumberField(null, 90, Component.empty(), 0, 1, .1, value);
        for (String invalid : List.of("", "-", "NaN", "1e400", "-1", "1.1")) {
            number.setValue(invalid);
            assertTrue(number.hasInputValidationErrors());
            assertEquals(invalid, number.getValue());
        }
        assertTrue(changes.isEmpty());
        assertTrue(number.mouseScrolled(1, 1, 0, 1));
        assertEquals("0.3", number.getValue());
        assertFalse(number.hasInputValidationErrors());
        assertEquals(List.of(.3), changes);
    }

    @Test void sliderSnapsToDecimalStepsAndRejectsInvalidEdits() {
        var changes = new ArrayList<Double>();
        var field = new Field<>(0d, n -> n > .5 ? List.of(Component.literal("limit")) : List.of(), changes::add);
        var slider = new Slider(108, Component.empty(), 0, 1, .1, field);
        slider.onClick(new MouseButtonEvent(36, 8, new MouseButtonInfo(1, 0)), false);
        assertEquals(.3, field.get());
        slider.onClick(new MouseButtonEvent(91, 8, new MouseButtonInfo(1, 0)), false);
        assertTrue(field.hasInputValidationErrors());
        assertEquals(List.of(.3), changes);
    }

    @Test void visibleWindowAndDrop() {
        var list = new VirtualList<Integer>(100, 54, 18, 1, null, Theme.DEFAULT, _ -> null, _ -> {});
        var values = IntStream.range(0, 100000).boxed().toList();
        list.setItems(values);
        assertEquals(3, list.visibleEnd());
        list.setScrollAmount(21);
        assertEquals(1, list.firstVisible());
        assertEquals(5, list.visibleEnd());
        list.select(99999);
        assertEquals(99997, list.firstVisible());
        list.setScrollAmount(0);
        var changes = new ArrayList<List<Integer>>();
        list.onReorder(changes::add);
        var button = new MouseButtonInfo(1, 0);
        list.onClick(new MouseButtonEvent(8, 6, button), false);
        var drop = new MouseButtonEvent(8, 40, button);
        list.mouseDragged(drop, 0, 34);
        assertTrue(changes.isEmpty());
        list.onRelease(drop);
        assertEquals(List.of(1, 2, 0), changes.getFirst().subList(0, 3));
        assertEquals(0, values.getFirst());
    }

    @Test void treeLoadsOnlyExpandedChildrenAndGuardsCycles() {
        var visited = new ArrayList<Integer>();
        var tree = new VirtualTree<Integer>(120, 60, null, Theme.DEFAULT, _ -> null, key -> {
            visited.add(key);
            return List.of(key, key + 1);
        }, _ -> {});
        tree.setRoots(List.of(1));
        assertTrue(visited.isEmpty());
        var enter = new KeyEvent(40, 13, 0, false);
        tree.keyPressed(enter);
        assertEquals(List.of(1), visited);
        assertEquals(2, tree.items().size());
        assertEquals(1, tree.items().getLast().depth());
        tree.keyPressed(enter);
        assertEquals(1, tree.items().size());
    }
}
