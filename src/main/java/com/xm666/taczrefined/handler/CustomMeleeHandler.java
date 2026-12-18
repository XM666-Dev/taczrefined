package com.xm666.taczrefined.handler;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.AnimationController;
import com.tacz.guns.api.client.animation.ObjectAnimation;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.animation.statemachine.GunAnimationConstant;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.InternalAssetLoader;
import com.xm666.taczrefined.Config;
import com.xm666.taczrefined.TaCZRefined;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

public final class CustomMeleeHandler {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TaCZRefined.MODID, "custom_melee_damage_bonus");
    private static AnimationController activeController;
    private static String activeAnimation;

    public static boolean hasNativeMelee(ItemStack stack) {
        if (!(stack.getItem() instanceof IGun gun)) return false;
        return TimelessAPI.getCommonGunIndex(gun.getGunId(stack))
                .map(index -> index.getGunData().getMeleeData().getDefaultMeleeData() != null)
                .orElse(false);
    }

    public static boolean handleNativeKey(LocalPlayer player) {
        if (player == null || player.isSpectator()
                || !(player.getMainHandItem().getItem() instanceof IGun)
                || IClientPlayerGunOperator.fromLocalPlayer(player).isAim()
                || hasNativeMelee(player.getMainHandItem())
                || !isMeleeReady(player)
                || !Config.ENABLE_CUSTOM_MELEE_ON_NATIVE_KEY.get()) {
            return false;
        }
        start(player);
        var mc = Minecraft.getInstance();
        if (mc.gameMode == null || !(mc.hitResult instanceof EntityHitResult entityHitResult)) return false;
        mc.gameMode.attack(player, entityHitResult.getEntity());
        return true;
    }

    public static void start(LocalPlayer player) {
        var data = IClientPlayerGunOperator.fromLocalPlayer(player).getDataHolder();
        if (data.clientReloadStarting
                || IGunOperator.fromLivingEntity(player).getSynReloadState().getStateType().isReloading()) {
            return;
        }
        var machine = TimelessAPI.getGunDisplay(player.getMainHandItem())
                .map(GunDisplayInstance::getAnimationStateMachine).orElse(null);
        if (machine == null) return;

        var controller = machine.getAnimationController();
        String selected = Config.CUSTOM_MELEE_ANIMATION.get();
        if (selected.isEmpty()) return;
        if (!controller.containPrototype(selected)) {
            for (var animation : InternalAssetLoader.getDefaultRifleAnimations()) {
                if (selected.equals(animation.name)) {
                    controller.providePrototypeIfAbsent(selected, () -> new ObjectAnimation(animation));
                    break;
                }
            }
        }

        // An unknown clip must not silently play an unrelated push animation.
        if (!controller.containPrototype(selected)) return;

        // Use the synchronous push transition to preserve the script's track and bayonet counter.
        var previous = activeController;
        var previousAnimation = activeAnimation;
        activeController = controller;
        activeAnimation = selected;
        try {
            machine.trigger(GunAnimationConstant.INPUT_BAYONET_PUSH);
        } finally {
            activeController = previous;
            activeAnimation = previousAnimation;
        }
    }

    public static String selectAnimation(AnimationController controller, String name) {
        return controller == activeController && activeAnimation != null
                && "melee_push".equals(name) && controller.containPrototype(activeAnimation)
                ? activeAnimation : name;
    }

    public static boolean isMeleeReady(LocalPlayer player) {
        var operator = IClientPlayerGunOperator.fromLocalPlayer(player);
        var gunOperator = IGunOperator.fromLivingEntity(player);
        boolean reloading = operator.getDataHolder().clientReloadStarting
                || gunOperator.getSynReloadState().getStateType().isReloading();
        return player.getAttackStrengthScale(0.0F) == 1.0F
                && gunOperator.getSynMeleeCoolDown() <= 0
                && (Config.ALLOW_CUSTOM_MELEE_WHILE_RELOADING.get() || !reloading);
    }
}
