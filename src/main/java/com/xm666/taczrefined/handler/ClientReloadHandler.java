package com.xm666.taczrefined.handler;

import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.xm666.taczrefined.Config;
import com.xm666.taczrefined.network.ReloadCheckPayloads;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ClientReloadHandler {
    private static int sequence;
    private static int slot;
    private static ItemStack pendingGun;
    private static ItemStack confirmedGun;

    public static boolean check(LivingEntity shooter, ItemStack gun) {
        if (!(shooter instanceof LocalPlayer player) || gun != player.getMainHandItem()
                || !Config.ENABLE_BEYOND_DIMENSIONS_AMMO.get()) return false;
        if (confirmedGun == gun) return true;
        if (IGunOperator.fromLivingEntity(player).needCheckAmmo() && pendingGun != gun) {
            pendingGun = gun;
            slot = player.getInventory().selected;
            PacketDistributor.sendToServer(new ReloadCheckPayloads.Query(++sequence));
        }
        return false;
    }

    public static void receive(LivingEntity shooter, ReloadCheckPayloads.Reply reply) {
        if (reply.id() != sequence) return;
        var gun = pendingGun;
        pendingGun = null;
        if (!reply.available() || !(shooter instanceof LocalPlayer player) || player.isSpectator()
                || player.getInventory().selected != slot || gun != player.getMainHandItem()) return;
        confirmedGun = gun;
        try {
            IClientPlayerGunOperator.fromLocalPlayer(player).reload();
        } finally {
            confirmedGun = null;
        }
    }
}
