package com.daqem.uilib.mixin;

import com.daqem.uilib.client.ScrollInput;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {

    @Inject(method = "onScroll(JDD)V", at = @At("HEAD"))
    private void uilib$beginScroll(long windowPointer, double xOffset, double yOffset, CallbackInfo ci) {
        ScrollInput.begin(xOffset, yOffset);
    }

    @Inject(method = "onScroll(JDD)V", at = @At("RETURN"))
    private void uilib$endScroll(long windowPointer, double xOffset, double yOffset, CallbackInfo ci) {
        ScrollInput.end();
    }
}
