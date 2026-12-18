package com.daqem.uilib.mixin;

import com.daqem.uilib.UILib;
import com.daqem.uilib.gui.widget.EditBoxWidget;
import com.daqem.uilib.util.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EditBox.class)
public abstract class EditBoxMixin extends AbstractWidget {

    @Unique
    private GuiGraphics uilib$guiGraphics;

    public EditBoxMixin(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    @Shadow
    private boolean isBordered() {
        throw new AssertionError();
    }

    @Inject(method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", at = @At("HEAD"))
    private void uilib$captureGuiGraphics(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        this.uilib$guiGraphics = guiGraphics;
    }

    @Redirect(
            method = "renderWidget(Lnet/minecraft/client/gui/GuiGraphics;IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/EditBox;isBordered()Z"
            )
    )
    private boolean uilib$redirectIsBordered(EditBox instance) {
        boolean bordered = this.isBordered();
        if (!(instance instanceof EditBoxWidget editBoxWidget) || this.uilib$guiGraphics == null) {
            return bordered;
        }

        ResourceLocation sprite;
        if (editBoxWidget.hasInputValidationErrors()) {
            sprite = UILib.getId("widget/text_field_error");
        } else if (bordered) {
            // Vanilla 1.20.1 draws the border around the widget instead of inside it, where scroll containers cut it off.
            sprite = new ResourceLocation(this.isFocused() ? "widget/text_field_highlighted" : "widget/text_field");
        } else {
            return false;
        }
        GuiSprites.blit(this.uilib$guiGraphics, sprite, this.getX(), this.getY(), this.getWidth(), this.getHeight());
        return false;
    }
}
