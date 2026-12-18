package com.xm666.taczrefined.compat;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.util.AmmoStorageHelper;
import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.dimensionnet.UnifiedStorage;
import com.wintercogs.beyonddimensions.api.storage.key.impl.ItemStackKey;
import com.xm666.taczrefined.Config;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.util.List;

public final class BeyondDimensionsHandler {
    public static boolean hasAmmo(LivingEntity shooter, ItemStack gun) {
        if (ineligible(shooter, gun)) return false;
        return shooter.level().isClientSide || hasCreativeBox(shooter, gun) || transfer(shooter, gun, 1, true) > 0;
    }

    public static boolean hasCreativeBox(LivingEntity shooter, ItemStack gun) {
        if (shooter.level().isClientSide || ineligible(shooter, gun)) return false;
        var inventory = shooter.getCapability(Capabilities.ItemHandler.ENTITY, null);
        if (inventory != null) {
            for (int i = 0; i < inventory.getSlots(); i++) {
                if (matchesCreative(gun, inventory.getStackInSlot(i))) return true;
            }
        }
        var net = network(shooter);
        if (net == null) return false;
        var storage = net.getUnifiedStorage();
        for (var entry : storage.getStorage()) {
            if (entry.amount() > 0 && entry.key() instanceof ItemStackKey key
                    && matchesCreative(gun, key.getReadOnlyStack()) && storage.extract(key, 1, true).amount() > 0)
                return true;
        }
        return false;
    }

    private static boolean matchesCreative(ItemStack gun, ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof IAmmoBox box
                && (box.isCreative(stack) || box.isAllTypeCreative(stack)) && box.isAmmoBoxOfGun(gun, stack);
    }

    public static int extractAmmo(LivingEntity shooter, ItemStack gun, int amount) {
        if (amount <= 0 || shooter.level().isClientSide || ineligible(shooter, gun)) return 0;
        return transfer(shooter, gun, amount, false);
    }

    private static boolean ineligible(LivingEntity shooter, ItemStack gun) {
        return !(shooter instanceof Player) || !Config.ENABLE_BEYOND_DIMENSIONS_AMMO.get()
                || !(gun.getItem() instanceof AbstractGunItem item) || item.useDummyAmmo(gun);
    }

    private static int transfer(LivingEntity shooter, ItemStack gun, int amount, boolean simulate) {
        ItemStackKey key = ammoKey(gun);
        DimensionsNet net = network(shooter);
        if (amount <= 0 || key == null || net == null) return 0;
        UnifiedStorage storage = net.getUnifiedStorage();
        int supplied = (int) storage.extract(key, amount, simulate).amount();
        if (supplied == amount) return supplied;
        // Returning a partially used box changes its storage key. Iterate a snapshot.
        for (var entry : List.copyOf(storage.getStorage())) {
            if (!(entry.key() instanceof ItemStackKey boxKey)) continue;
            ItemStack stack = boxKey.getReadOnlyStack();
            if (!(stack.getItem() instanceof IAmmoBox box) || !box.isAmmoBoxOfGun(gun, stack)
                    || box.isCreative(stack) || box.isAllTypeCreative(stack)) continue;
            int rounds = box.getAmmoCount(stack);
            if (rounds <= 0) continue;
            for (long i = 0; i < entry.amount() && supplied < amount; i++) {
                if (storage.extract(boxKey, 1, simulate).amount() != 1) break;
                int used = Math.min(amount - supplied, rounds);
                if (!simulate) {
                    ItemStack remainder = boxKey.copyStackWithCount(1);
                    box.setAmmoCount(remainder, rounds - used);
                    if (rounds == used) box.setAmmoId(remainder, DefaultAssets.EMPTY_AMMO_ID);
                    if (storage.insert(new ItemStackKey(remainder), 1, false).amount() > 0) {
                        ((Player) shooter).getInventory().placeItemBackInInventory(remainder);
                    }
                }
                supplied += used;
            }
            if (supplied == amount) break;
        }
        return supplied;
    }

    private static DimensionsNet network(LivingEntity shooter) {
        return shooter instanceof Player player ? DimensionsNet.getPrimaryNetFromPlayer(player) : null;
    }

    private static ItemStackKey ammoKey(ItemStack gun) {
        if (!(gun.getItem() instanceof AbstractGunItem gunItem)) return null;
        return TimelessAPI.getCommonGunIndex(gunItem.getGunId(gun))
                .map(index -> AmmoStorageHelper.createAmmoStack(index.getGunData().getAmmoId(), 1))
                .filter(stack -> !stack.isEmpty())
                .map(ItemStackKey::new)
                .orElse(null);
    }
}
