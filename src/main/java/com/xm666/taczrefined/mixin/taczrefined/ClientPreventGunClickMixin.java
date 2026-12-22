package com.xm666.taczrefined.mixin.taczrefined;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.event.ClientPreventGunClick;
import com.tacz.guns.client.input.ShootKey;
import com.xm666.taczrefined.Config;
import com.xm666.taczrefined.handler.CustomMeleeHandler;
import com.xm666.taczrefined.handler.ShootKeyHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.InputEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(ClientPreventGunClick.class)
public class ClientPreventGunClickMixin {
    @Inject(method = "onClickInput", at = @At("HEAD"), cancellable = true)
    private static void allowAttack(InputEvent.InteractionKeyMappingTriggered event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (!event.isAttack() || mc.player == null || mc.player.isSpectator()
                || !(mc.hitResult instanceof EntityHitResult)
                || !(mc.player.getMainHandItem().getItem() instanceof IGun)
                || IClientPlayerGunOperator.fromLocalPlayer(mc.player).isAim()) {
            return;
        }
        if (!Config.ENABLE_CUSTOM_MELEE_ON_PICK_ENTITY.get()) return;
        boolean meleeReady = CustomMeleeHandler.isMeleeReady(mc.player);
        if (event.getKeyMapping().getKey().equals(ShootKey.SHOOT_KEY.getKey())) {
            ShootKeyHandler.setMeleePress(!Config.ALLOW_CUSTOM_MELEE_AND_SHOOT.get());
        }
        if (!meleeReady) {
            // Melee cooldown still applies when simultaneous firing is enabled.
            event.setSwingHand(false);
            event.setCanceled(true);
        } else {
            CustomMeleeHandler.start(mc.player);
        }
        ci.cancel();
    }
}
