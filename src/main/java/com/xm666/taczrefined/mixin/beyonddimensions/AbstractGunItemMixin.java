package com.xm666.taczrefined.mixin.beyonddimensions;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.xm666.taczrefined.compat.BeyondDimensionsHandler;
import com.xm666.taczrefined.handler.ClientReloadHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractGunItem.class)
public class AbstractGunItemMixin {
    // The final return follows the ordinary inventory query, after TaCZ's early exits.
    @ModifyReturnValue(method = "hasInventoryAmmo", at = @At("TAIL"))
    private boolean taczrefined$queryAmmo(boolean found, LivingEntity shooter, ItemStack gun) {
        return found || BeyondDimensionsHandler.hasAmmo(shooter, gun);
    }

    @ModifyReturnValue(method = "canReload", at = @At("TAIL"))
    private boolean taczrefined$queryReload(boolean found, LivingEntity shooter, ItemStack gunItem) {
        if (found || !shooter.level().isClientSide) return found || BeyondDimensionsHandler.hasAmmo(shooter, gunItem);
        return ClientReloadHandler.check(shooter, gunItem);
    }
}
