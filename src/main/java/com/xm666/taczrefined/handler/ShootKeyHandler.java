package com.xm666.taczrefined.handler;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public class ShootKeyHandler {
    private static boolean lastTimeShootDown;
    private static boolean meleePress;
    private static int reloadSlot = -1;

    public static void setMeleePress(boolean active) {
        meleePress = active;
    }

    public static boolean isMeleePress(boolean shootDown) {
        meleePress = meleePress && shootDown;
        return meleePress;
    }

    public static boolean handleShoot(LocalPlayer player, boolean down, boolean enabled) {
        boolean pressed = down && !lastTimeShootDown;
        lastTimeShootDown = down;
        if (!enabled || player == null || player.isSpectator() || !(player.getMainHandItem().getItem() instanceof IGun)) {
            reloadSlot = -1;
            return false;
        }
        if (reloadSlot != -1) {
            // TaCZ cancels reload before shooting, even on subsequent held ticks.
            if (reloadSlot == player.getInventory().selected && isReloading(player)) {
                return down;
            }
            reloadSlot = -1;
        }
        return pressed && tryReloadEmptyGun(player);
    }

    private static boolean isReloading(LocalPlayer player) {
        return IClientPlayerGunOperator.fromLocalPlayer(player).getDataHolder().clientReloadStarting
                || IGunOperator.fromLivingEntity(player).getSynReloadState().getStateType().isReloading();
    }

    private static boolean tryReloadEmptyGun(LocalPlayer player) {
        ItemStack currentGunItem = player.getMainHandItem();
        if (!(currentGunItem.getItem() instanceof IGun iGun) || iGun.useInventoryAmmo(currentGunItem)) {
            return false;
        }
        boolean countChamberAmmo = TimelessAPI.getCommonGunIndex(iGun.getGunId(currentGunItem))
                .map(gunIndex -> gunIndex.getGunData().getBolt() != Bolt.OPEN_BOLT)
                .orElse(false);
        int ammoCount = iGun.getCurrentAmmoCount(currentGunItem)
                + (iGun.hasBulletInBarrel(currentGunItem) && countChamberAmmo ? 1 : 0);
        if (ammoCount > 0) {
            return false;
        }
        IClientPlayerGunOperator clientOperator = IClientPlayerGunOperator.fromLocalPlayer(player);
        if (clientOperator.getDataHolder().clientStateLock || isReloading(player)) {
            return false;
        }
        clientOperator.reload();
        if (isReloading(player)) {
            reloadSlot = player.getInventory().selected;
        }
        return true;
    }
}
