package com.xm666.taczrefined.mixin.beyonddimensions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.tacz.guns.item.ModernKineticGunScriptAPI;
import com.xm666.taczrefined.Config;
import com.xm666.taczrefined.compat.BeyondDimensionsHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModernKineticGunScriptAPI.class)
public abstract class ModernKineticGunScriptAPIMixin {
    @Shadow
    public abstract LivingEntity getShooter();

    @Shadow
    public abstract ItemStack getItemStack();

    @WrapMethod(method = "consumeAmmoFromPlayer")
    private int taczrefined$consumeNetworkAmmo(int neededAmount, Operation<Integer> original) {
        if (neededAmount > 0 && BeyondDimensionsHandler.hasCreativeBox(getShooter(), getItemStack()))
            return neededAmount;
        int fromInventory = original.call(neededAmount);
        if (!Config.ENABLE_BEYOND_DIMENSIONS_AMMO.get() || fromInventory >= neededAmount) {
            return fromInventory;
        }
        return fromInventory + BeyondDimensionsHandler.extractAmmo(getShooter(), getItemStack(), neededAmount - fromInventory);
    }

    @ModifyReturnValue(method = "hasAmmoToConsume", at = @At("RETURN"))
    private boolean taczrefined$hasNetworkAmmo(boolean original) {
        return original || Config.ENABLE_BEYOND_DIMENSIONS_AMMO.get()
                && BeyondDimensionsHandler.hasAmmo(getShooter(), getItemStack());
    }
}
