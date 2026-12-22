package com.xm666.taczrefined.mixin.taczrefined;

import com.tacz.guns.entity.EntityKineticBullet;
import com.xm666.taczrefined.Config;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EntityKineticBullet.class)
public class EntityKineticBulletMixin {
    @ModifyArg(method = "onHitEntity", at = @At(value = "INVOKE",
            target = "Lcom/tacz/guns/api/entity/KnockBackModifier;setKnockBackStrength(D)V"), index = 0)
    private double taczrefined$knockback(double strength) {
        if (Config.ENABLE_BULLET_KNOCKBACK.get()) {
            strength += Config.BULLET_BASE_KNOCKBACK.get();
            var bullet = (EntityKineticBullet) (Object) this;
            if (bullet.getOwner() instanceof LivingEntity living) {
                strength += living.getAttributeValue(Attributes.ATTACK_KNOCKBACK) * Config.BULLET_PLAYER_KNOCKBACK_MULTIPLIER.get();
            }
        }
        return strength;
    }
}
