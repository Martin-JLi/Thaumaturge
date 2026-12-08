package com.leclowndu93150.thaumaturge.platform.neoforge.common;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;

/**
 * The NeoForge-provided content Thaumaturge uses. Registered under {@code thaumaturge:} ids on Fabric.
 */
public final class NeoForgeMod {
    /**
     * Grants creative-style flight while above 0, as NeoForge's attribute. Honoured where NeoForge patches
     * {@code Abilities#mayfly} reads (see the flight mixins) and via {@link #mayFly(Player)}.
     */
    public static final Holder<Attribute> CREATIVE_FLIGHT = Registry.registerForHolder(BuiltInRegistries.ATTRIBUTE, Identifier.fromNamespaceAndPath("thaumaturge", "creative_flight"),
            new BooleanAttribute("neoforge.creative_flight", false).setSyncable(true));

    private NeoForgeMod() {}

    public static void init() {
        FabricDefaultAttributeRegistry.MODIFY.register(context -> context.modify(EntityTypes.PLAYER, (type, builder) -> builder.add(CREATIVE_FLIGHT)));
    }

    /** NeoForge's {@code IPlayerExtension#mayFly}: abilities or the creative flight attribute. */
    public static boolean mayFly(Player player) {
        if (player.getAbilities().mayfly) {
            return true;
        }
        AttributeInstance flight = player.getAttribute(CREATIVE_FLIGHT);
        return flight != null && flight.getValue() > 0;
    }
}
