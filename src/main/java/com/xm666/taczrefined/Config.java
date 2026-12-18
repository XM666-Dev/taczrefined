package com.xm666.taczrefined;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ModConfigSpec.BooleanValue ENABLE_RELOAD_ON_EMPTY_SHOOT;
    public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_MELEE_ON_PICK_ENTITY;
    public static final ModConfigSpec.BooleanValue ENABLE_CUSTOM_MELEE_ON_NATIVE_KEY;
    public static final ModConfigSpec.BooleanValue ALLOW_CUSTOM_MELEE_AND_SHOOT;
    public static final ModConfigSpec.BooleanValue ALLOW_CUSTOM_MELEE_WHILE_RELOADING;
    public static final ModConfigSpec.ConfigValue<String> CUSTOM_MELEE_ANIMATION;
    public static final ModConfigSpec SERVER_SPEC;
    public static final ModConfigSpec.DoubleValue CUSTOM_MELEE_DAMAGE_BONUS;
    public static final ModConfigSpec.DoubleValue NATIVE_MELEE_DAMAGE_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ENABLE_BULLET_PLAYER_KNOCKBACK;
    public static final ModConfigSpec.DoubleValue BULLET_PLAYER_KNOCKBACK_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ENABLE_BEYOND_DIMENSIONS_AMMO;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLE_RELOAD_ON_EMPTY_SHOOT = builder
                .comment("Reload an empty gun when the fire button is pressed.")
                .define("enableReloadOnEmptyShoot", true);
        ENABLE_CUSTOM_MELEE_ON_PICK_ENTITY = builder
                .comment("Enable the melee feature for guns.")
                .define("enableCustomMeleeOnPickEntity", true);
        ENABLE_CUSTOM_MELEE_ON_NATIVE_KEY = builder
                .comment("Allow the TaCZ native melee key to use CustomMeleeHandler when the gun has no native melee.")
                .define("enableCustomMeleeOnNativeKey", true);
        ALLOW_CUSTOM_MELEE_AND_SHOOT = builder
                .comment("Allow firing from the same input as the mod-provided CustomMeleeHandler.",
                        "When false, melee input blocks firing even while melee is on cooldown.")
                .define("allowCustomMeleeAndShoot", false);
        ALLOW_CUSTOM_MELEE_WHILE_RELOADING = builder
                .comment("Allow CustomMeleeHandler while reloading. Its animation is suppressed during reload.")
                .define("allowCustomMeleeWhileReloading", false);
        CUSTOM_MELEE_ANIMATION = builder
                .comment("Melee animation clip name.",
                        "Examples: melee_bayonet_1, melee_bayonet_2, melee_bayonet_3.",
                        "Leave empty to skip animation playback.",
                        "Optional animation inputs: GunAnimationConstant.INPUT_BAYONET_MUZZLE, INPUT_BAYONET_STOCK, or INPUT_BAYONET_PUSH.",
                        "Unknown names skip animation playback.")
                .define("customMeleeAnimation", "melee_bayonet_1");
        CLIENT_SPEC = builder.build();
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        CUSTOM_MELEE_DAMAGE_BONUS = builder
                .comment("Flat damage bonus for CustomMeleeHandler while holding a gun, before critical hits and armor.")
                .defineInRange("customMeleeDamageBonus", 4.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        NATIVE_MELEE_DAMAGE_MULTIPLIER = builder
                .comment("Multiplier applied to CustomMeleeHandler damage.")
                .defineInRange("nativeMeleeDamageMultiplier", 2.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        ENABLE_BULLET_PLAYER_KNOCKBACK = builder
                .comment("Add knockback to bullets based on the shooting player's attack knockback attribute.")
                .define("enableBulletPlayerKnockback", true);
        BULLET_PLAYER_KNOCKBACK_MULTIPLIER = builder
                .comment("Final strength is player attack knockback * this value.")
                .defineInRange("bulletPlayerKnockbackMultiplier", 0.5D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        ENABLE_BEYOND_DIMENSIONS_AMMO = builder
                .comment("Allow TaCZ guns to use ammunition from the player's primary Beyond Dimensions network.")
                .define("enableBeyondDimensionsAmmo", true);
        SERVER_SPEC = builder.build();
    }
}
