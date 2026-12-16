package com.xm666.taczrefined.handler;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.AnimationController;
import com.tacz.guns.api.client.animation.ObjectAnimation;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.client.animation.statemachine.GunAnimationConstant;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.InternalAssetLoader;
import com.xm666.taczrefined.config.TaCZRefinedConfig;
import net.minecraft.client.player.LocalPlayer;

public final class MeleeThrust {
    private static AnimationController activeController;
    private static String activeAnimation;

    public static void start(LocalPlayer player) {
        if (!TaCZRefinedConfig.ENABLE_MELEE_ANIMATION.get()) return;
        var data = IClientPlayerGunOperator.fromLocalPlayer(player).getDataHolder();
        if (data.clientReloadStarting
                || IGunOperator.fromLivingEntity(player).getSynReloadState().getStateType().isReloading()) {
            return;
        }
        var machine = TimelessAPI.getGunDisplay(player.getMainHandItem())
                .map(GunDisplayInstance::getAnimationStateMachine).orElse(null);
        if (machine == null) return;

        var controller = machine.getAnimationController();
        String selected = TaCZRefinedConfig.CUSTOM_MELEE_ANIMATION.get().trim();
        if (selected.isEmpty()) {
            selected = TaCZRefinedConfig.BAYONET_ANIMATION.get().animationName();
        }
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
}
