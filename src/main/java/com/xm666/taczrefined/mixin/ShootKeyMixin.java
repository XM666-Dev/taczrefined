package com.xm666.taczrefined.mixin;

import com.tacz.guns.client.gameplay.LocalPlayerSprint;
import com.tacz.guns.client.input.ShootKey;
import com.tacz.guns.util.InputExtraCheck;
import com.xm666.taczrefined.config.TaCZRefinedConfig;
import com.xm666.taczrefined.handler.ShootKeyHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(ShootKey.class)
public class ShootKeyMixin {
    @Shadow
    private static boolean controllerShootDown;

    @Inject(method = "autoShoot", at = @At("HEAD"), cancellable = true)
    private static void onAutoShoot(ClientTickEvent.Post event, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean inGame = InputExtraCheck.isInGame();
        boolean shootDown = inGame && ShootKey.SHOOT_KEY.isDown();
        if (ShootKeyHandler.isMeleePress(shootDown)) {
            LocalPlayerSprint.stopSprint = false;
            ci.cancel();
            return;
        }
        boolean down = shootDown || (inGame && controllerShootDown);
        if (ShootKeyHandler.handleShoot(player, down, TaCZRefinedConfig.RELOAD_ON_EMPTY_SHOOT.get())) {
            LocalPlayerSprint.stopSprint = true;
            ci.cancel();
        }
    }
}
