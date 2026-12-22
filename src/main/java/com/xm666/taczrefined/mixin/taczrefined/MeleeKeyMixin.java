package com.xm666.taczrefined.mixin.taczrefined;

import com.tacz.guns.client.input.MeleeKey;
import com.xm666.taczrefined.handler.CustomMeleeHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MeleeKey.class)
public class MeleeKeyMixin {
    @Inject(method = "onMeleePress", at = @At("HEAD"), cancellable = true)
    private static void useCustomMeleeWhenNativeMeleeIsUnavailable(CallbackInfoReturnable<Boolean> cir) {
        if (CustomMeleeHandler.handleNativeKey(Minecraft.getInstance().player)) {
            cir.setReturnValue(true);
        }
    }
}