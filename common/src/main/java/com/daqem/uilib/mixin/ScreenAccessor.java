package com.daqem.uilib.mixin;

import com.daqem.uilib.api.screen.IScreenAccessor;
import com.daqem.uilib.client.BlurEffect;
import com.daqem.uilib.client.PanoramaEffect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(Screen.class)
public abstract class ScreenAccessor implements IScreenAccessor {

    @Shadow
    @Final
    private List<Renderable> renderables;

    @Shadow
    @Final
    private List<GuiEventListener> children;

    @Shadow
    @Final
    private List<NarratableEntry> narratables;

    @Shadow
    protected abstract void removeWidget(GuiEventListener listener);

    @Shadow
    public int width;

    @Shadow
    public int height;

    @Override
    public List<Renderable> uilib$getRenderables() {
        return this.renderables;
    }

    @Override
    public List<GuiEventListener> uilib$getChildren() {
        return this.children;
    }

    @Override
    public List<NarratableEntry> uilib$getNarratables() {
        return this.narratables;
    }

    @Override
    public void uilib$removeWidget(GuiEventListener widget) {
        this.removeWidget(widget);
    }

    @Override
    public void uilib$extractBlurredBackground(GuiGraphics guiGraphics, float partialTick) {
        BlurEffect.INSTANCE.render(guiGraphics, partialTick);
    }

    @Override
    public void uilib$extractPanoramaBackground(GuiGraphics guiGraphics, float partialTick) {
        PanoramaEffect.render(guiGraphics, this.width, this.height, partialTick);
    }
}
