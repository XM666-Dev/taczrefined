package com.xm666.taczrefined;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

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
    public static final ModConfigSpec.BooleanValue ENABLE_BULLET_KNOCKBACK;
    public static final ModConfigSpec.DoubleValue BULLET_BASE_KNOCKBACK;
    public static final ModConfigSpec.DoubleValue BULLET_PLAYER_KNOCKBACK_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue ENABLE_BEYOND_DIMENSIONS_AMMO;
    private static final JsonObject ENGLISH_LANGUAGE = loadEnglishLanguage();

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ENABLE_RELOAD_ON_EMPTY_SHOOT = builder
                .comment(comment("enableReloadOnEmptyShoot"))
                .define("enableReloadOnEmptyShoot", true);
        ENABLE_CUSTOM_MELEE_ON_PICK_ENTITY = builder
                .comment(comment("enableCustomMeleeOnPickEntity"))
                .define("enableCustomMeleeOnPickEntity", true);
        ENABLE_CUSTOM_MELEE_ON_NATIVE_KEY = builder
                .comment(comment("enableCustomMeleeOnNativeKey"))
                .define("enableCustomMeleeOnNativeKey", true);
        ALLOW_CUSTOM_MELEE_AND_SHOOT = builder
                .comment(comment("allowCustomMeleeAndShoot"))
                .define("allowCustomMeleeAndShoot", false);
        ALLOW_CUSTOM_MELEE_WHILE_RELOADING = builder
                .comment(comment("allowCustomMeleeWhileReloading"))
                .define("allowCustomMeleeWhileReloading", false);
        CUSTOM_MELEE_ANIMATION = builder
                .comment(comment("customMeleeAnimation"))
                .define("customMeleeAnimation", "melee_bayonet_1");
        CLIENT_SPEC = builder.build();
    }

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        CUSTOM_MELEE_DAMAGE_BONUS = builder
                .comment(comment("customMeleeDamageBonus"))
                .defineInRange("customMeleeDamageBonus", 4.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        NATIVE_MELEE_DAMAGE_MULTIPLIER = builder
                .comment(comment("nativeMeleeDamageMultiplier"))
                .defineInRange("nativeMeleeDamageMultiplier", 4.0D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        ENABLE_BULLET_KNOCKBACK = builder
                .comment(comment("enableBulletKnockback"))
                .define("enableBulletKnockback", true);
        BULLET_BASE_KNOCKBACK = builder
                .comment(comment("bulletBaseKnockback"))
                .defineInRange("bulletBaseKnockback", 0.25D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        BULLET_PLAYER_KNOCKBACK_MULTIPLIER = builder
                .comment(comment("bulletPlayerKnockbackMultiplier"))
                .defineInRange("bulletPlayerKnockbackMultiplier", 0.25D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        ENABLE_BEYOND_DIMENSIONS_AMMO = builder
                .comment(comment("enableBeyondDimensionsAmmo"))
                .define("enableBeyondDimensionsAmmo", true);
        SERVER_SPEC = builder.build();
    }

    private static JsonObject loadEnglishLanguage() {
        try (var input = Config.class.getResourceAsStream("/assets/taczrefined/lang/en_us.json")) {
            if (input == null) {
                throw new IllegalStateException("Missing English language file for configuration comments.");
            }
            return JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static String comment(String key) {
        var translation = ENGLISH_LANGUAGE.get("taczrefined.configuration." + key + ".tooltip");
        if (translation == null || !translation.isJsonPrimitive()) {
            throw new IllegalStateException("Missing English configuration tooltip: " + key);
        }
        return translation.getAsString();
    }
}
