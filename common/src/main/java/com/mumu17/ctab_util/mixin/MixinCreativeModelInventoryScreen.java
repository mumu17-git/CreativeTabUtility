package com.mumu17.ctab_util.mixin;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeInventoryScreen.class)
public class MixinCreativeModelInventoryScreen {
    @Shadow
    private EditBox searchBox;

    @Redirect(method = "selectTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setCanLoseFocus(Z)V"))
    private void redirect$selectTab$1(EditBox instance, boolean bl) {
        instance.setCanLoseFocus(true);
    }

    @Redirect(method = "selectTab", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setFocused(Z)V"))
    private void redirect$selectTab$2(EditBox instance, boolean bl) {
        instance.setFocused(false);
    }

    @Inject(method = "mouseClicked", at = @At("RETURN"))
    private void inject$mouseClicked(MouseButtonEvent event, boolean isDoubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (!searchBox.mouseClicked(event, isDoubleClick)) searchBox.setFocused(false);
    }
}