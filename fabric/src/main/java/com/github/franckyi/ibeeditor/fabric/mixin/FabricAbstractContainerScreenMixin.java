package com.github.franckyi.ibeeditor.fabric.mixin;

import com.github.franckyi.ibeeditor.client.ClientEventHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class FabricAbstractContainerScreenMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void ibeeditor$onKeyPressed(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (ClientEventHandler.onScreenEvent((AbstractContainerScreen<?>) (Object) this, keyCode)) {
            cir.setReturnValue(true);
        }
    }
}
