package com.xm666.taczrefined.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.xm666.taczrefined.compat.ApothicMelee;
import com.xm666.taczrefined.config.TaCZRefinedConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "com.tacz.guns.item.ModernKineticGunItem")
public class ModernKineticGunItemMixin {
    @WrapOperation(
            method = "doPerLivingHurt",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private static boolean scaleMeleeDamage(LivingEntity target, DamageSource source, float damage,
                                            Operation<Boolean> original, LivingEntity attacker) {
        double multiplier = TaCZRefinedConfig.MELEE_DAMAGE_MULTIPLIER.get();
        if (multiplier == 1.0) {
            return original.call(target, source, damage);
        }
        try (var ignored = ApothicMelee.apply(attacker, multiplier)) {
            return original.call(target, source, damage * (float) multiplier);
        }
    }
}
