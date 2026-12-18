package com.xm666.taczrefined.compat;

import com.xm666.taczrefined.TaCZRefined;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.ArrayList;
import java.util.List;

public final class ApothicMeleeHandler implements AutoCloseable {
    private static final String MODID = "apothic_attributes";
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TaCZRefined.MODID, "melee_damage");
    private static final List<ResourceLocation> ATTRIBUTES = List.of(
            ResourceLocation.fromNamespaceAndPath(MODID, "fire_damage"),
            ResourceLocation.fromNamespaceAndPath(MODID, "cold_damage"));

    private final List<AttributeInstance> modified = new ArrayList<>(2);

    public static ApothicMeleeHandler apply(LivingEntity attacker, double multiplier) {
        var scope = new ApothicMeleeHandler();
        var modifier = new AttributeModifier(ID, multiplier - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        try {
            for (var key : ATTRIBUTES) {
                var attribute = BuiltInRegistries.ATTRIBUTE.getHolder(key).map(attacker::getAttribute).orElse(null);
                // A nested hit must leave the outer hit's modifier in place.
                if (attribute != null && !attribute.hasModifier(ID)) {
                    scope.modified.add(attribute);
                    attribute.addTransientModifier(modifier);
                }
            }
            return scope;
        } catch (RuntimeException | Error failure) {
            scope.close();
            throw failure;
        }
    }

    @Override
    public void close() {
        for (var attribute : modified) {
            attribute.removeModifier(ID);
        }
    }
}
