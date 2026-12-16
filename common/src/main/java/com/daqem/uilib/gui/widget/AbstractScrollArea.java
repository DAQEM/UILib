package com.daqem.uilib.gui.widget;

import com.daqem.uilib.api.widget.IScrollAreaAccessor;
import com.daqem.uilib.client.ScrollInput;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Backport of the vanilla scroll area that newer Minecraft versions ship as
 * {@code net.minecraft.client.gui.components.AbstractScrollArea}. Minecraft 1.20.1 has no equivalent.
 */
public abstract class AbstractScrollArea extends AbstractWidget implements IScrollAreaAccessor {

    public static final int SCROLLBAR_WIDTH = 6;
    private static final int SCROLLBAR_MIN_HEIGHT = 32;
    private static final ResourceLocation SCROLLER_SPRITE = new ResourceLocation("widget/scroller");
    private static final ResourceLocation SCROLLER_BACKGROUND_SPRITE = new ResourceLocation("widget/scroller_background");

    private final ScrollbarSettings scrollbarSettings;
    private double scrollAmount;
    /** Whether the scrollbar is being dragged. Subclasses overriding {@link #updateScrolling} must keep this up to date. */
    protected boolean scrolling;

    public AbstractScrollArea(int x, int y, int width, int height, Component message, ScrollbarSettings scrollbarSettings) {
        super(x, y, width, height, message);
        this.scrollbarSettings = scrollbarSettings;
    }

    @Override
    public boolean uilib$isScrolling() {
        return this.scrolling;
    }

    /**
     * Minecraft 1.20.1 only knows the vertical scroll, override {@link #mouseScrolled(double, double, double, double)} instead.
     */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        return this.mouseScrolled(mouseX, mouseY, ScrollInput.getScrollX(), ScrollInput.getScrollY(delta));
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.visible && this.scrollable()) {
            this.setScrollAmount(this.scrollAmount() - scrollY * this.scrollRate());
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.scrolling) {
            if (mouseY < this.getY()) {
                this.setScrollAmount(0.0);
            } else if (mouseY > this.getBottom()) {
                this.setScrollAmount(this.maxScrollAmount());
            } else {
                double max = Math.max(1, this.maxScrollAmount());
                int barHeight = this.scrollerHeight();
                double yDragScale = max / Math.max(1, this.height - barHeight);
                this.setScrollAmount(this.scrollAmount() + dragY * yDragScale);
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        this.scrolling = false;
    }

    public int getRight() {
        return this.getX() + this.getWidth();
    }

    public int getBottom() {
        return this.getY() + this.getHeight();
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public double scrollAmount() {
        return this.scrollAmount;
    }

    public void setScrollAmount(double scrollAmount) {
        this.scrollAmount = Mth.clamp(scrollAmount, 0.0, this.maxScrollAmount());
    }

    public boolean updateScrolling(double mouseX, double mouseY, int button) {
        this.scrolling = this.scrollable() && this.isValidClickButton(button) && this.isOverScrollbar(mouseX, mouseY);
        return this.scrolling;
    }

    protected boolean isOverScrollbar(double mouseX, double mouseY) {
        return mouseX >= this.scrollBarX()
                && mouseX <= this.scrollBarX() + this.scrollbarWidth()
                && mouseY >= this.getY()
                && mouseY < this.getBottom();
    }

    public void refreshScrollAmount() {
        this.setScrollAmount(this.scrollAmount);
    }

    public int maxScrollAmount() {
        return Math.max(0, this.contentHeight() - this.height);
    }

    protected boolean scrollable() {
        return this.maxScrollAmount() > 0;
    }

    public int scrollbarWidth() {
        return this.scrollbarSettings.scrollbarWidth();
    }

    private int scrollbarMinHeight() {
        return this.scrollbarSettings.scrollbarMinHeight();
    }

    protected int scrollerHeight() {
        return this.scrollbarSettings.resizingScrollbar()
                ? Mth.clamp((int) ((float) (this.height * this.height) / this.contentHeight()), this.scrollbarMinHeight(), Math.max(this.height - 8, 32))
                : this.scrollbarMinHeight();
    }

    protected int scrollBarX() {
        return this.getRight() - this.scrollbarWidth();
    }

    public int scrollBarY() {
        return this.maxScrollAmount() == 0
                ? this.getY()
                : Math.max(this.getY(), (int) this.scrollAmount * (this.height - this.scrollerHeight()) / this.maxScrollAmount() + this.getY());
    }

    protected void extractScrollbar(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int scrollbarX = this.scrollBarX();
        if (!this.scrollable() && this.scrollbarSettings.disabledScrollerSprite() != null) {
            this.extractScrollbarBackground(guiGraphics, scrollbarX);
            GuiSprites.blit(guiGraphics, this.scrollbarSettings.disabledScrollerSprite(), scrollbarX, this.getY(), this.scrollbarWidth(), this.scrollerHeight());
        }
        if (this.scrollable()) {
            this.extractScrollbarBackground(guiGraphics, scrollbarX);
            GuiSprites.blit(guiGraphics, this.scrollbarSettings.scrollerSprite(), scrollbarX, this.scrollBarY(), this.scrollbarWidth(), this.scrollerHeight());
        }
    }

    private void extractScrollbarBackground(GuiGraphics guiGraphics, int scrollbarX) {
        if (this.scrollbarSettings.backgroundSprite() != null) {
            GuiSprites.blit(guiGraphics, this.scrollbarSettings.backgroundSprite(), scrollbarX, this.getY(), this.scrollbarWidth(), this.getHeight());
        }
    }

    protected abstract int contentHeight();

    protected double scrollRate() {
        return this.scrollbarSettings.scrollRate();
    }

    public static ScrollbarSettings defaultSettings(int scrollRate) {
        return new ScrollbarSettings(SCROLLER_SPRITE, null, SCROLLER_BACKGROUND_SPRITE, SCROLLBAR_WIDTH, SCROLLBAR_MIN_HEIGHT, scrollRate, true);
    }

    public record ScrollbarSettings(
            ResourceLocation scrollerSprite,
            @Nullable ResourceLocation disabledScrollerSprite,
            @Nullable ResourceLocation backgroundSprite,
            int scrollbarWidth,
            int scrollbarMinHeight,
            int scrollRate,
            boolean resizingScrollbar
    ) {
        public static final ScrollbarSettings NO_SCROLL = AbstractScrollArea.defaultSettings(0);
    }
}
