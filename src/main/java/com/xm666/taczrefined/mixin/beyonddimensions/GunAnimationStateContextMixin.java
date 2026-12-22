package com.xm666.taczrefined.mixin.beyonddimensions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import com.xm666.taczrefined.compat.BeyondDimensionsHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GunAnimationStateContext.class)
public abstract class GunAnimationStateContextMixin {
    @Shadow
    private ItemStack currentGunItem;

    // Only extend the inventory check; preserve TaCZ's infinite/dummy ammo early returns.
    @ModifyReturnValue(method = "hasAmmoToConsume", at = @At("TAIL"))
    private boolean taczrefined$hasNetworkAmmo(boolean original) {
        return original || Minecraft.getInstance().getCameraEntity() instanceof LivingEntity shooter
                && BeyondDimensionsHandler.hasAmmo(shooter, currentGunItem);
    }
}
