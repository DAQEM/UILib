package com.daqem.uilib.gui.hud;

import com.daqem.uilib.UILib;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Client-only editor. Registration order is draw order. Tab cycles even hidden entries. */
public class HudEditorScreen extends Screen {
    private final List<HudElement> elements;
    private final List<HudPlacement> states;
    private int selected;
    private int grabX, grabY;
    private HudPlacement dragStart;

    public HudEditorScreen(Component title, List<HudElement> elements) {
        super(title);
        this.elements = List.copyOf(elements);
        this.states = new ArrayList<>(elements.stream().map(HudElement::placement).toList());
    }

    private Component status() {
        if (elements.isEmpty()) return UILib.translatable("hud.empty");
        HudPlacement p = states.get(selected);
        return UILib.translatable("hud.status", elements.get(selected).label(),
                UILib.translatable("hud.x." + p.horizontal().name().toLowerCase(Locale.ROOT)), p.offsetX(),
                UILib.translatable("hud.y." + p.vertical().name().toLowerCase(Locale.ROOT)), p.offsetY(),
                Math.round(p.scale() * 100), Math.round(p.opacity() * 100),
                Component.translatable(p.visible() ? "options.on" : "options.off"));
    }

    @Override
    public Component getNarrationMessage() {
        return status().copy().append(" ").append(UILib.translatable("hud.help"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        g.verticalLine(width / 2, 0, height, 0x60FFFFFF);
        g.horizontalLine(0, width, height / 2, 0x60FFFFFF);
        for (int i = 0; i < elements.size(); i++) {
            HudElement e = elements.get(i);
            HudPlacement p = states.get(i);
            e.draw(g, width, height, p);
            if (p.visible() || selected == i) {
                g.outline(p.x(width, e.width()) - 1, p.y(height, e.height()) - 1,
                        Math.round(e.width() * p.scale()) + 2, Math.round(e.height() * p.scale()) + 2,
                        selected == i ? 0xFF72E6A3 : 0xFFFFFFFF);
            }
        }
        int y = 6;
        for (var message : List.of(status(), UILib.translatable("hud.help"))) {
            for (var line : font.split(message, Math.max(1, width - 12))) {
                g.centeredText(font, line, width / 2, y, -1);
                y += font.lineHeight;
            }
            y += 3;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean twice) {
        if (!event.isLeftMouse() || dragStart != null) return false;
        for (int i = elements.size() - 1; i >= 0; i--) {
            HudElement e = elements.get(i);
            HudPlacement p = states.get(i);
            int x = (int) event.x() - p.x(width, e.width());
            int y = (int) event.y() - p.y(height, e.height());
            if (p.visible() && x >= 0 && y >= 0 && x < e.width() * p.scale() && y < e.height() * p.scale()) {
                selected = i;
                grabX = x;
                grabY = y;
                dragStart = p;
                return true;
            }
        }
        return false;
    }

    private HudPlacement move(int x, int y, boolean snap) {
        HudElement e = elements.get(selected);
        HudPlacement p = states.get(selected);
        return p.move(width - Math.round(e.width() * p.scale()), height - Math.round(e.height() * p.scale()), x, y, snap);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragStart == null || !event.isLeftMouse()) return false;
        states.set(selected, move((int) event.x() - grabX, (int) event.y() - grabY, !event.hasShiftDown()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragStart == null || !event.isLeftMouse()) return false;
        finishDrag();
        return true;
    }

    private void finishDrag() {
        HudPlacement initial = dragStart;
        dragStart = null;
        if (initial != null && !initial.equals(states.get(selected))) commit(states.get(selected));
    }

    @Override
    public void onClose() {
        finishDrag();
        super.onClose();
    }

    private void commit(HudPlacement p) {
        states.set(selected, p);
        elements.get(selected).save().accept(p);
        scheduleNarration();
    }

    @Override
    public boolean keyPressed(KeyEvent key) {
        if (elements.isEmpty() || dragStart != null) return super.keyPressed(key);
        HudElement e = elements.get(selected);
        HudPlacement p = states.get(selected);
        if (key.isCycleFocus()) {
            selected = Math.floorMod(selected + (key.hasShiftDown() ? -1 : 1), elements.size());
            scheduleNarration();
        } else if (key.isSelection()) {
            commit(new HudPlacement(p.horizontal(), p.vertical(), p.offsetX(), p.offsetY(), p.scale(), p.opacity(), !p.visible()));
        } else if (key.isUp() || key.isDown() || key.isLeft() || key.isRight()) {
            int dx = key.isRight() ? 1 : key.isLeft() ? -1 : 0;
            int dy = key.isDown() ? 1 : key.isUp() ? -1 : 0;
            int spaceX = width - Math.round(e.width() * p.scale());
            int spaceY = height - Math.round(e.height() * p.scale());
            if (key.hasControlDown()) {
                commit(p.reanchor(spaceX, spaceY, p.horizontal().cycle(dx), p.vertical().cycle(dy)));
            } else if (key.hasShiftDown()) {
                commit(new HudPlacement(p.horizontal(), p.vertical(), p.offsetX(), p.offsetY(),
                        Math.clamp(p.scale() - dy * .05f, .25f, 4f), Math.clamp(p.opacity() + dx * .05f, 0f, 1f), p.visible()));
            } else {
                commit(move(p.x(width, e.width()) + dx, p.y(height, e.height()) + dy, false)
                        .reanchor(spaceX, spaceY, p.horizontal(), p.vertical()));
            }
        } else return super.keyPressed(key);
        return true;
    }
}
