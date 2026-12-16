package com.xm666.taczrefined.mixin;

import com.tacz.guns.api.client.animation.AnimationController;
import com.xm666.taczrefined.handler.MeleeThrust;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(AnimationController.class)
public class AnimationControllerMixin {
    @ModifyVariable(method = "runAnimation", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String taczrefined$selectThrust(String name) {
        return MeleeThrust.selectAnimation((AnimationController) (Object) this, name);
    }
}
