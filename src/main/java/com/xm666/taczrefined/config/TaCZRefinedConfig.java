package com.xm666.taczrefined.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TaCZRefinedConfig {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.BooleanValue RELOAD_ON_EMPTY_SHOOT;
    public static final ModConfigSpec.BooleanValue ALLOW_MELEE_AND_SHOOT;
    public static final ModConfigSpec.BooleanValue ALLOW_MELEE_WHILE_RELOADING;
    public static final ModConfigSpec.BooleanValue ENABLE_MELEE_ANIMATION;
    public static final ModConfigSpec.EnumValue<BayonetAnimation> BAYONET_ANIMATION;
    public static final ModConfigSpec.ConfigValue<String> CUSTOM_MELEE_ANIMATION;
    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec.DoubleValue MELEE_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue THRUST_DAMAGE_BONUS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        RELOAD_ON_EMPTY_SHOOT = builder
                .comment("Reload an empty gun when the fire button is pressed.")
                .define("reloadOnEmptyShoot", true);
        ALLOW_MELEE_AND_SHOOT = builder
                .comment("Allow firing from the same input as vanilla gun melee.",
                        "When false, melee input blocks firing even while melee is on cooldown.")
                .define("allowMeleeAndShoot", false);
        ALLOW_MELEE_WHILE_RELOADING = builder
                .comment("Allow vanilla gun melee attacks while reloading. Melee animations are suppressed during reload.")
                .define("allowMeleeWhileReloading", false);
        ENABLE_MELEE_ANIMATION = builder
                .comment("Play the selected animation for vanilla gun melee attacks. Never interrupts reloading.")
                .define("enableMeleeAnimation", true);
        BAYONET_ANIMATION = builder
                .comment("Bayonet melee animation: BAYONET_1 (forward thrust), BAYONET_2, or BAYONET_3.")
                .defineEnum("bayonetAnimation", BayonetAnimation.BAYONET_1);
        CUSTOM_MELEE_ANIMATION = builder
                .comment("Custom animation clip name for melee. Overrides bayonetAnimation when non-empty.",
                        "Uses the current gun's animations, with TaCZ default rifle animations as fallback.",
                        "Leave empty to use bayonetAnimation.")
                .define("customMeleeAnimation", "");
        CLIENT_SPEC = builder.build();
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        MELEE_DAMAGE_MULTIPLIER = builder
                .comment("Multiplier applied to TaCZ gun melee damage.")
                .defineInRange("meleeDamageMultiplier", 2.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        THRUST_DAMAGE_BONUS = builder
                .comment("Flat attack damage bonus for vanilla melee attacks while holding a gun, before critical hits and armor.")
                .defineInRange("thrustDamageBonus", 3.0D, 0.0D, 1024.0D);
        SERVER_SPEC = builder.build();
    }

    public enum BayonetAnimation {
        BAYONET_1("melee_bayonet_1"),
        BAYONET_2("melee_bayonet_2"),
        BAYONET_3("melee_bayonet_3");

        private final String animationName;

        BayonetAnimation(String animationName) {
            this.animationName = animationName;
        }

        public String animationName() {
            return animationName;
        }
    }
}
