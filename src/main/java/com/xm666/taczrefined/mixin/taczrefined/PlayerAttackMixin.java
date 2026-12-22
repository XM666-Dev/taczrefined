package com.xm666.taczrefined.mixin.taczrefined;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.api.item.IGun;
import com.xm666.taczrefined.Config;
import com.xm666.taczrefined.handler.CustomMeleeHandler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public class PlayerAttackMixin {
    @WrapMethod(method = "attack")
    private void taczrefined$bonusDamage(Entity target, Operation<Void> original) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide || !(player.getMainHandItem().getItem() instanceof IGun)) {
            original.call(target);
            return;
        }
        var attribute = player.getAttribute(Attributes.ATTACK_DAMAGE);
        double bonus = Config.CUSTOM_MELEE_DAMAGE_BONUS.get();
        if (attribute == null || bonus == 0 || attribute.hasModifier(CustomMeleeHandler.ID)) {
            original.call(target);
            return;
        }
        attribute.addTransientModifier(new AttributeModifier(CustomMeleeHandler.ID, bonus, AttributeModifier.Operation.ADD_VALUE));
        try {
            original.call(target);
        } finally {
            attribute.removeModifier(CustomMeleeHandler.ID);
        }
    }
}
