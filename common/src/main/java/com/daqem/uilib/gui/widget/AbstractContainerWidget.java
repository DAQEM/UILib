package com.daqem.uilib.gui.widget;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

/**
 * Backport of the scrollable container widget from newer Minecraft versions. The vanilla class with the same name
 * exists in Minecraft 1.21.1, but it is not a scroll area.
 */
public abstract class AbstractContainerWidget extends AbstractScrollArea implements ContainerEventHandler {

    private @Nullable GuiEventListener focused;
    private boolean isDragging;
    private boolean allowTabNavigationInside = true;

    public AbstractContainerWidget(int x, int y, int width, int height, Component message) {
        this(x, y, width, height, message, ScrollbarSettings.NO_SCROLL);
    }

    public AbstractContainerWidget(int x, int y, int width, int height, Component message, ScrollbarSettings scrollbarSettings) {
        super(x, y, width, height, message, scrollbarSettings);
    }

    /**
     * The entries that are narrated in place of this container when it is on an {@link com.daqem.uilib.api.screen.IScreen}.
     */
    public @NotNull Collection<? extends NarratableEntry> getNarratables() {
        return List.of(this);
    }

    @Override
    public final boolean isDragging() {
        return this.isDragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.isDragging = dragging;
    }

    @Override
    public @Nullable GuiEventListener getFocused() {
        return this.focused;
    }

    @Override
    public void setFocused(@Nullable GuiEventListener focused) {
        if (this.focused != focused) {
            if (this.focused != null) {
                this.focused.setFocused(false);
            }
            if (focused != null) {
                focused.setFocused(true);
            }
            this.focused = focused;
        }
    }

    @Override
    public @Nullable ComponentPath nextFocusPath(@NotNull FocusNavigationEvent navigationEvent) {
        if (!this.isActive()) {
            return null;
        }
        if (!this.allowTabNavigationInside && navigationEvent instanceof FocusNavigationEvent.TabNavigation) {
            return this.isFocused() ? null : ContainerEventHandler.super.nextFocusPath(new FocusNavigationEvent.TabNavigation(true));
        }
        return ContainerEventHandler.super.nextFocusPath(navigationEvent);
    }

    protected void allowTabNavigationInside(boolean allowTabNavigationInside) {
        this.allowTabNavigationInside = allowTabNavigationInside;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // 1.21.1 screens offer every click to every child, so children scrolled out of view must not receive it.
        if (!this.isMouseOver(mouseX, mouseY)) {
            return false;
        }
        boolean scrolling = this.updateScrolling(mouseX, mouseY, button);
        return ContainerEventHandler.super.mouseClicked(mouseX, mouseY, button) || scrolling;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        super.mouseReleased(mouseX, mouseY, button);
        // Not ContainerEventHandler's default: on 1.21.1 that also releases children that were never pressed.
        if (button == InputConstants.MOUSE_BUTTON_LEFT && this.isDragging()) {
            this.setDragging(false);
            if (this.getFocused() != null) {
                return this.getFocused().mouseReleased(mouseX, mouseY, button);
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        return ContainerEventHandler.super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean isFocused() {
        return ContainerEventHandler.super.isFocused();
    }

    @Override
    public void setFocused(boolean focused) {
        if (!focused) {
            this.setFocused(null);
        }
    }
}
