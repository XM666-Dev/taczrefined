package com.xm666.taczrefined.mixin.taczrefined;

import com.tacz.guns.api.client.animation.AnimationController;
import com.xm666.taczrefined.handler.CustomMeleeHandler;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@OnlyIn(Dist.CLIENT)
@Mixin(AnimationController.class)
public class AnimationControllerMixin {
    @ModifyVariable(method = "runAnimation", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private String taczrefined$selectCustomMelee(String name) {
        return CustomMeleeHandler.selectAnimation((AnimationController) (Object) this, name);
    }
}
