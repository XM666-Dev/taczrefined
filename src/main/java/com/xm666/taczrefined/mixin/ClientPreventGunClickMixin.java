package com.xm666.taczrefined.mixin;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.event.ClientPreventGunClick;
import com.tacz.guns.client.input.ShootKey;
import com.xm666.taczrefined.config.TaCZRefinedConfig;
import com.xm666.taczrefined.handler.MeleeThrust;
import com.xm666.taczrefined.handler.ShootKeyHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.client.event.InputEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPreventGunClick.class)
public class ClientPreventGunClickMixin {
    @Inject(method = "onClickInput", at = @At("HEAD"), cancellable = true)
    private static void allowAttack(InputEvent.InteractionKeyMappingTriggered event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isAttack() || mc.player == null || mc.player.isSpectator()
                || !(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity)
                || !(mc.player.getMainHandItem().getItem() instanceof IGun)
                || IClientPlayerGunOperator.fromLocalPlayer(mc.player).isAim()) {
            return;
        }
        var operator = IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        var gunOperator = IGunOperator.fromLivingEntity(mc.player);
        boolean reloading = operator.getDataHolder().clientReloadStarting
                || gunOperator.getSynReloadState().getStateType().isReloading();
        boolean meleeReady = mc.player.getAttackStrengthScale(0.0F) == 1.0F
                && gunOperator.getSynMeleeCoolDown() <= 0
                && (TaCZRefinedConfig.ALLOW_MELEE_WHILE_RELOADING.get() || !reloading);
        if (event.getKeyMapping().getKey().equals(ShootKey.SHOOT_KEY.getKey())) {
            ShootKeyHandler.setMeleePress(!TaCZRefinedConfig.ALLOW_MELEE_AND_SHOOT.get());
        }
        if (!meleeReady) {
            // Melee cooldown still applies when simultaneous firing is enabled.
            event.setSwingHand(false);
            event.setCanceled(true);
        } else {
            MeleeThrust.start(mc.player);
        }
        ci.cancel();
    }
}
