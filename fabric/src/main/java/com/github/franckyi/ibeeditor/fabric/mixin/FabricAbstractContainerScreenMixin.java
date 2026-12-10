package com.github.franckyi.ibeeditor.fabric.mixin;

import com.github.franckyi.ibeeditor.client.ClientEventHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class FabricAbstractContainerScreenMixin {
    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void ibeeditor$onKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ClientEventHandler.onScreenEvent((AbstractContainerScreen<?>) (Object) this, event.key())) {
            cir.setReturnValue(true);
        }
    }
}
