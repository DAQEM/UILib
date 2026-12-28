package com.daqem.uilib.mixin;

import com.daqem.uilib.api.screen.IScreen;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.ArrayList;
import java.util.List;

@Mixin(Screen.class)
public abstract class ScreenMixin {

    @Shadow
    @Final
    private List<NarratableEntry> narratables;

    @Redirect(
            method = "updateNarratedWidget",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/gui/screens/Screen;narratables:Ljava/util/List;",
                    opcode = 180
            )
    )
    private List<NarratableEntry> redirectNarratables(Screen instance) {
        if ((Screen) (Object) this instanceof IScreen screen) {
            List<NarratableEntry> widgets = new ArrayList<>();
            for (GuiEventListener widget : screen.children()) {
                if (widget instanceof NarratableEntry narratableEntry) {
                    widgets.add(narratableEntry);
                }
            }
            return widgets;
        }
        return narratables;
    }
}
