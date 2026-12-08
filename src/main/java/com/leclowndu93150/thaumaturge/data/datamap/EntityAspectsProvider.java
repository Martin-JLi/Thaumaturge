package com.leclowndu93150.thaumaturge.data.datamap;

import com.leclowndu93150.thaumaturge.api.aspect.AspectDataMaps;
import net.minecraft.world.entity.EntityTypes;
import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.registry.TTEntities;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import com.leclowndu93150.thaumaturge.platform.neoforge.common.data.DataMapProvider;

public final class EntityAspectsProvider extends DataMapProvider {
    private HolderGetter<IAspect> aspects;

    public EntityAspectsProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(packOutput, lookupProvider);
    }

    @Override
    public String getName() {
        return "Entity Aspects Data Maps";
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        aspects = provider.lookupOrThrow(IAspect.REGISTRY_KEY);
        Builder<AspectList, EntityType<?>> b = builder(AspectDataMaps.ENTITY_ASPECTS);

        add(b, EntityTypes.ZOMBIE, list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 10, TTAspects.TERRA, 5));
        add(b, EntityTypes.HUSK, list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 10, TTAspects.IGNIS, 5));
        add(b, EntityTypes.GIANT, list(TTAspects.EXANIMIS, 25, TTAspects.HUMANUS, 15, TTAspects.TERRA, 10));
        add(b, EntityTypes.SKELETON, list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 5, TTAspects.TERRA, 5));
        add(b, EntityTypes.WITHER_SKELETON, list(TTAspects.EXANIMIS, 25, TTAspects.HUMANUS, 5, TTAspects.PERDITIO, 10));
        add(b, EntityTypes.CREEPER, list(TTAspects.HERBA, 15, TTAspects.IGNIS, 15));
        add(b, EntityTypes.HORSE, list(TTAspects.BESTIA, 15, TTAspects.TERRA, 5, TTAspects.AER, 5));
        add(b, EntityTypes.DONKEY, list(TTAspects.BESTIA, 15, TTAspects.TERRA, 5, TTAspects.AER, 5));
        add(b, EntityTypes.MULE, list(TTAspects.BESTIA, 15, TTAspects.TERRA, 5, TTAspects.AER, 5));
        add(b, EntityTypes.SKELETON_HORSE, list(TTAspects.BESTIA, 5, TTAspects.EXANIMIS, 10, TTAspects.TERRA, 5, TTAspects.AER, 5));
        add(b, EntityTypes.ZOMBIE_HORSE, list(TTAspects.BESTIA, 10, TTAspects.EXANIMIS, 5, TTAspects.TERRA, 5, TTAspects.AER, 5));
        add(b, EntityTypes.PIG, list(TTAspects.BESTIA, 10, TTAspects.TERRA, 10, TTAspects.DESIDERIUM, 5));
        add(b, EntityTypes.EXPERIENCE_ORB, list(TTAspects.COGNITIO, 10));
        add(b, EntityTypes.SHEEP, list(TTAspects.BESTIA, 10, TTAspects.TERRA, 10));
        add(b, EntityTypes.COW, list(TTAspects.BESTIA, 15, TTAspects.TERRA, 15));
        add(b, EntityTypes.MOOSHROOM, list(TTAspects.BESTIA, 15, TTAspects.HERBA, 15, TTAspects.TERRA, 15));
        add(b, EntityTypes.SNOW_GOLEM, list(TTAspects.GELUM, 10, TTAspects.HUMANUS, 5, TTAspects.MACHINA, 5, TTAspects.PRAECANTATIO, 5));
        add(b, EntityTypes.OCELOT, list(TTAspects.BESTIA, 10, TTAspects.PERDITIO, 10));
        add(b, EntityTypes.CHICKEN, list(TTAspects.BESTIA, 5, TTAspects.VOLATUS, 5, TTAspects.AER, 5));
        add(b, EntityTypes.SQUID, list(TTAspects.BESTIA, 5, TTAspects.AQUA, 10));
        add(b, EntityTypes.WOLF, list(TTAspects.BESTIA, 15, TTAspects.TERRA, 10, TTAspects.AVERSIO, 5));
        add(b, EntityTypes.BAT, list(TTAspects.BESTIA, 5, TTAspects.VOLATUS, 5, TTAspects.TENEBRAE, 5));
        add(b, EntityTypes.SPIDER, list(TTAspects.BESTIA, 10, TTAspects.PERDITIO, 10, TTAspects.VINCULUM, 10));
        add(b, EntityTypes.SLIME, list(TTAspects.VICTUS, 10, TTAspects.AQUA, 10, TTAspects.ALKIMIA, 5));
        add(b, EntityTypes.GHAST, list(TTAspects.EXANIMIS, 15, TTAspects.IGNIS, 15));
        add(b, EntityTypes.ZOMBIFIED_PIGLIN, list(TTAspects.EXANIMIS, 15, TTAspects.IGNIS, 15, TTAspects.BESTIA, 10));
        add(b, EntityTypes.ENDERMAN, list(TTAspects.ALIENIS, 10, TTAspects.MOTUS, 15, TTAspects.DESIDERIUM, 5));
        add(b, EntityTypes.CAVE_SPIDER, list(TTAspects.BESTIA, 5, TTAspects.MORTUUS, 10, TTAspects.VINCULUM, 10));
        add(b, EntityTypes.SILVERFISH, list(TTAspects.BESTIA, 5, TTAspects.TERRA, 10));
        add(b, EntityTypes.BLAZE, list(TTAspects.ALIENIS, 5, TTAspects.IGNIS, 15, TTAspects.VOLATUS, 5));
        add(b, EntityTypes.MAGMA_CUBE, list(TTAspects.AQUA, 5, TTAspects.IGNIS, 10, TTAspects.ALKIMIA, 5));
        add(b, EntityTypes.ENDER_DRAGON, list(TTAspects.ALIENIS, 50, TTAspects.BESTIA, 30, TTAspects.PERDITIO, 50, TTAspects.VOLATUS, 10));
        add(b, EntityTypes.WITHER, list(TTAspects.EXANIMIS, 50, TTAspects.PERDITIO, 25, TTAspects.IGNIS, 25));
        add(b, EntityTypes.WITCH, list(TTAspects.HUMANUS, 15, TTAspects.PRAECANTATIO, 5, TTAspects.ALKIMIA, 10));
        add(b, EntityTypes.VILLAGER, list(TTAspects.HUMANUS, 15));
        add(b, EntityTypes.IRON_GOLEM, list(TTAspects.METALLUM, 15, TTAspects.HUMANUS, 5, TTAspects.MACHINA, 5, TTAspects.PRAECANTATIO, 5));
        add(b, EntityTypes.END_CRYSTAL, list(TTAspects.ALIENIS, 15, TTAspects.AURAM, 15, TTAspects.VICTUS, 15));
        add(b, EntityTypes.ITEM_FRAME, list(TTAspects.SENSUS, 5, TTAspects.FABRICO, 5));
        add(b, EntityTypes.GLOW_ITEM_FRAME, list(TTAspects.SENSUS, 5, TTAspects.FABRICO, 5));
        add(b, EntityTypes.PAINTING, list(TTAspects.SENSUS, 10, TTAspects.FABRICO, 5));
        add(b, EntityTypes.GUARDIAN, list(TTAspects.BESTIA, 10, TTAspects.ALIENIS, 10, TTAspects.AQUA, 10));
        add(b, EntityTypes.ELDER_GUARDIAN, list(TTAspects.BESTIA, 10, TTAspects.ALIENIS, 15, TTAspects.AQUA, 15));
        add(b, EntityTypes.RABBIT, list(TTAspects.BESTIA, 5, TTAspects.TERRA, 5, TTAspects.MOTUS, 5));
        add(b, EntityTypes.ENDERMITE, list(TTAspects.BESTIA, 5, TTAspects.ALIENIS, 5, TTAspects.MOTUS, 5));
        add(b, EntityTypes.POLAR_BEAR, list(TTAspects.BESTIA, 15, TTAspects.GELUM, 10));
        add(b, EntityTypes.SHULKER, list(TTAspects.ALIENIS, 10, TTAspects.VINCULUM, 5, TTAspects.VOLATUS, 5, TTAspects.PRAEMUNIO, 5));
        add(b, EntityTypes.EVOKER, list(TTAspects.ALIENIS, 5, TTAspects.PRAECANTATIO, 5, TTAspects.HUMANUS, 10));
        add(b, EntityTypes.VINDICATOR, list(TTAspects.AVERSIO, 5, TTAspects.PRAECANTATIO, 5, TTAspects.HUMANUS, 10));
        add(b, EntityTypes.ILLUSIONER, list(TTAspects.SENSUS, 5, TTAspects.PRAECANTATIO, 5, TTAspects.HUMANUS, 10));
        add(b, EntityTypes.LLAMA, list(TTAspects.BESTIA, 15, TTAspects.AQUA, 5));
        add(b, EntityTypes.PARROT, list(TTAspects.BESTIA, 5, TTAspects.VOLATUS, 5, TTAspects.SENSUS, 5));
        add(b, EntityTypes.STRAY, list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 5, TTAspects.VINCULUM, 5));
        add(b, EntityTypes.VEX, list(TTAspects.ALIENIS, 5, TTAspects.VOLATUS, 5, TTAspects.PRAECANTATIO, 5, TTAspects.HUMANUS, 5));

        add(b, EntityTypes.DOLPHIN, list(TTAspects.BESTIA, 10, TTAspects.AQUA, 10, TTAspects.MOTUS, 5, TTAspects.COGNITIO, 5));
        add(b, EntityTypes.DROWNED, list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 10, TTAspects.AQUA, 5));
        add(b, EntityTypes.TURTLE, list(TTAspects.BESTIA, 10, TTAspects.AQUA, 5, TTAspects.PRAEMUNIO, 5));
        add(b, EntityTypes.COD, list(TTAspects.BESTIA, 5, TTAspects.AQUA, 5));
        add(b, EntityTypes.SALMON, list(TTAspects.BESTIA, 5, TTAspects.AQUA, 5));
        add(b, EntityTypes.TROPICAL_FISH, list(TTAspects.BESTIA, 5, TTAspects.AQUA, 5, TTAspects.SENSUS, 3));
        add(b, EntityTypes.PUFFERFISH, list(TTAspects.BESTIA, 5, TTAspects.AQUA, 5, TTAspects.AVERSIO, 3));
        add(b, EntityTypes.PHANTOM, list(TTAspects.EXANIMIS, 15, TTAspects.VOLATUS, 10, TTAspects.TENEBRAE, 5, TTAspects.SPIRITUS, 5));
        add(b, EntityTypes.CAT, list(TTAspects.BESTIA, 10, TTAspects.SENSUS, 5));
        add(b, EntityTypes.FOX, list(TTAspects.BESTIA, 10, TTAspects.SENSUS, 5, TTAspects.MOTUS, 3));
        add(b, EntityTypes.PANDA, list(TTAspects.BESTIA, 15, TTAspects.HERBA, 5));
        add(b, EntityTypes.PILLAGER, list(TTAspects.HUMANUS, 10, TTAspects.AVERSIO, 10));
        add(b, EntityTypes.RAVAGER, list(TTAspects.BESTIA, 20, TTAspects.AVERSIO, 15, TTAspects.TERRA, 5));
        add(b, EntityTypes.TRADER_LLAMA, list(TTAspects.BESTIA, 15, TTAspects.AQUA, 5));
        add(b, EntityTypes.WANDERING_TRADER, list(TTAspects.HUMANUS, 10, TTAspects.PERMUTATIO, 10, TTAspects.DESIDERIUM, 5));
        add(b, EntityTypes.BEE, list(TTAspects.BESTIA, 5, TTAspects.VOLATUS, 5, TTAspects.HERBA, 5, TTAspects.FABRICO, 2));
        add(b, EntityTypes.HOGLIN, list(TTAspects.BESTIA, 15, TTAspects.AVERSIO, 10, TTAspects.IGNIS, 5));
        add(b, EntityTypes.ZOGLIN, list(TTAspects.EXANIMIS, 15, TTAspects.BESTIA, 10, TTAspects.AVERSIO, 10));
        add(b, EntityTypes.PIGLIN, list(TTAspects.HUMANUS, 10, TTAspects.BESTIA, 5, TTAspects.DESIDERIUM, 10));
        add(b, EntityTypes.PIGLIN_BRUTE, list(TTAspects.HUMANUS, 10, TTAspects.BESTIA, 5, TTAspects.AVERSIO, 15));
        add(b, EntityTypes.STRIDER, list(TTAspects.BESTIA, 10, TTAspects.IGNIS, 10, TTAspects.MOTUS, 5));
        add(b, EntityTypes.AXOLOTL, list(TTAspects.BESTIA, 10, TTAspects.AQUA, 5, TTAspects.VICTUS, 5));
        add(b, EntityTypes.GLOW_SQUID, list(TTAspects.BESTIA, 5, TTAspects.AQUA, 5, TTAspects.LUX, 5));
        add(b, EntityTypes.GOAT, list(TTAspects.BESTIA, 10, TTAspects.TERRA, 5, TTAspects.MOTUS, 5));
        add(b, EntityTypes.ALLAY, list(TTAspects.SPIRITUS, 10, TTAspects.VOLATUS, 5, TTAspects.SENSUS, 5, TTAspects.DESIDERIUM, 3));
        add(b, EntityTypes.FROG, list(TTAspects.BESTIA, 8, TTAspects.AQUA, 4, TTAspects.MOTUS, 3));
        add(b, EntityTypes.TADPOLE, list(TTAspects.BESTIA, 4, TTAspects.AQUA, 4, TTAspects.VICTUS, 2));
        add(b, EntityTypes.WARDEN, list(TTAspects.TENEBRAE, 20, TTAspects.SENSUS, 15, TTAspects.AVERSIO, 15, TTAspects.TERRA, 10, TTAspects.VITIUM, 5));
        add(b, EntityTypes.CAMEL, list(TTAspects.BESTIA, 12, TTAspects.TERRA, 5, TTAspects.MOTUS, 3));
        add(b, EntityTypes.SNIFFER, list(TTAspects.BESTIA, 15, TTAspects.HERBA, 10, TTAspects.SENSUS, 10, TTAspects.TERRA, 5));
        add(b, EntityTypes.ARMADILLO, list(TTAspects.BESTIA, 8, TTAspects.PRAEMUNIO, 5, TTAspects.TERRA, 3));
        add(b, EntityTypes.BOGGED, list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 5, TTAspects.HERBA, 5));
        add(b, EntityTypes.BREEZE, list(TTAspects.AER, 15, TTAspects.MOTUS, 10, TTAspects.POTENTIA, 5, TTAspects.PRAECANTATIO, 3));
        add(b, EntityTypes.CREAKING, list(TTAspects.HERBA, 15, TTAspects.SPIRITUS, 10, TTAspects.TENEBRAE, 10, TTAspects.AVERSIO, 5));
        add(b, EntityTypes.HAPPY_GHAST, list(TTAspects.BESTIA, 10, TTAspects.VOLATUS, 10, TTAspects.AER, 5, TTAspects.VICTUS, 3));
        add(b, EntityTypes.COPPER_GOLEM, list(TTAspects.METALLUM, 10, TTAspects.MACHINA, 10, TTAspects.MOTUS, 5, TTAspects.HUMANUS, 3));
        add(b, EntityTypes.CAMEL_HUSK, list(TTAspects.EXANIMIS, 15, TTAspects.BESTIA, 8, TTAspects.IGNIS, 3));
        add(b, EntityTypes.PARCHED, list(TTAspects.EXANIMIS, 15, TTAspects.HUMANUS, 8, TTAspects.TERRA, 3));
        add(b, EntityTypes.NAUTILUS, list(TTAspects.BESTIA, 8, TTAspects.AQUA, 8, TTAspects.PRAEMUNIO, 3));
        add(b, EntityTypes.ZOMBIE_NAUTILUS, list(TTAspects.EXANIMIS, 12, TTAspects.BESTIA, 5, TTAspects.AQUA, 5));
        add(b, EntityTypes.ZOMBIE_VILLAGER, list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 15, TTAspects.TERRA, 5));
        add(b, EntityTypes.MANNEQUIN, list(TTAspects.HUMANUS, 10, TTAspects.SENSUS, 5));

        add(b, TTEntities.THAUMIC_SLIME.get(), list(TTAspects.VICTUS, 5, TTAspects.AQUA, 5, TTAspects.VITIUM, 5, TTAspects.ALKIMIA, 5));
        add(b, TTEntities.TAINTACLE.get(), list(TTAspects.VITIUM, 15, TTAspects.BESTIA, 10));
        add(b, TTEntities.TAINT_SPORE.get(), list(TTAspects.VITIUM, 2, TTAspects.AER, 2));
        add(b, TTEntities.TAINT_SPORE_SWARMER.get(), list(TTAspects.VITIUM, 2, TTAspects.AER, 2));
        add(b, TTEntities.TAINT_SEED.get(), list(TTAspects.VITIUM, 20, TTAspects.AURAM, 10, TTAspects.HERBA, 5));
        add(b, TTEntities.TAINT_SEED_PRIME.get(), list(TTAspects.VITIUM, 25, TTAspects.AURAM, 15, TTAspects.HERBA, 5));
        add(b, TTEntities.TAINTACLE_SMALL.get(), list(TTAspects.VITIUM, 5, TTAspects.BESTIA, 5));
        add(b, TTEntities.TAINT_SWARM.get(), list(TTAspects.VITIUM, 15, TTAspects.AER, 5));
        add(b, TTEntities.FIRE_BAT.get(), list(TTAspects.BESTIA, 5, TTAspects.VOLATUS, 5, TTAspects.IGNIS, 10));
        add(b, TTEntities.MIND_SPIDER.get(), list(TTAspects.VITIUM, 5, TTAspects.IGNIS, 5));
        add(b, TTEntities.BRAINY_ZOMBIE.get(), list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 10, TTAspects.COGNITIO, 5, TTAspects.AVERSIO, 5));
        add(b, TTEntities.BRAINY_DROWNED.get(), list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 10, TTAspects.COGNITIO, 5, TTAspects.AQUA, 10));
        add(b, TTEntities.BRAINY_HUSK.get(), list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 10, TTAspects.COGNITIO, 5, TTAspects.TERRA, 10));
        add(b, TTEntities.GIANT_BRAINY_ZOMBIE.get(), list(TTAspects.EXANIMIS, 25, TTAspects.HUMANUS, 15, TTAspects.COGNITIO, 5, TTAspects.AVERSIO, 10));
        add(b, TTEntities.PECH.get(), list(TTAspects.HUMANUS, 10, TTAspects.AURAM, 5, TTAspects.PERMUTATIO, 10, TTAspects.DESIDERIUM, 5));
        add(b, TTEntities.ELDRITCH_GUARDIAN.get(), list(TTAspects.ALIENIS, 20, TTAspects.MORTUUS, 20, TTAspects.EXANIMIS, 20));
        add(b, TTEntities.CULTIST_KNIGHT.get(), list(TTAspects.ALIENIS, 5, TTAspects.HUMANUS, 15, TTAspects.AVERSIO, 5));
        add(b, TTEntities.CULTIST_CLERIC.get(), list(TTAspects.ALIENIS, 5, TTAspects.HUMANUS, 15, TTAspects.AVERSIO, 5));
        add(b, TTEntities.ELDRITCH_CRAB.get(), list(TTAspects.ALIENIS, 10, TTAspects.BESTIA, 10, TTAspects.VINCULUM, 10));
        add(b, TTEntities.CULTIST_LEADER.get(), list(TTAspects.ALIENIS, 15, TTAspects.HUMANUS, 25, TTAspects.AVERSIO, 10, TTAspects.PRAECANTATIO, 15, TTAspects.COGNITIO, 10));
        add(b, TTEntities.ELDRITCH_HIEROPHANT.get(), list(TTAspects.ALIENIS, 40, TTAspects.PRAECANTATIO, 30, TTAspects.MORTUUS, 20));
        add(b, TTEntities.ELDRITCH_GOLEM.get(), list(TTAspects.ALIENIS, 25, TTAspects.METALLUM, 20, TTAspects.MOTUS, 15));
        add(b, TTEntities.INHABITED_ZOMBIE.get(), list(TTAspects.EXANIMIS, 20, TTAspects.HUMANUS, 10, TTAspects.ALIENIS, 10, TTAspects.BESTIA, 10));
        add(b, TTEntities.TAINTACLE_GIANT.get(), list(TTAspects.VITIUM, 30, TTAspects.BESTIA, 20));
        add(b, TTEntities.THAUMATURGE_GOLEM.get(), list(TTAspects.MOTUS, 10, TTAspects.MACHINA, 10, TTAspects.PRAECANTATIO, 5));
    }

    private void add(Builder<AspectList, EntityType<?>> b, EntityType<?> type, AspectList value) {
        b.add(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type), value, false);
    }

    private AspectList list(ResourceKey<IAspect> a1, int n1) {
        return AspectList.EMPTY.add(aspects.getOrThrow(a1), n1);
    }

    private AspectList list(ResourceKey<IAspect> a1, int n1, ResourceKey<IAspect> a2, int n2) {
        return list(a1, n1).add(aspects.getOrThrow(a2), n2);
    }

    private AspectList list(ResourceKey<IAspect> a1, int n1, ResourceKey<IAspect> a2, int n2, ResourceKey<IAspect> a3, int n3) {
        return list(a1, n1, a2, n2).add(aspects.getOrThrow(a3), n3);
    }

    private AspectList list(ResourceKey<IAspect> a1, int n1, ResourceKey<IAspect> a2, int n2, ResourceKey<IAspect> a3, int n3, ResourceKey<IAspect> a4, int n4) {
        return list(a1, n1, a2, n2, a3, n3).add(aspects.getOrThrow(a4), n4);
    }

    private AspectList list(ResourceKey<IAspect> a1, int n1, ResourceKey<IAspect> a2, int n2, ResourceKey<IAspect> a3, int n3, ResourceKey<IAspect> a4, int n4, ResourceKey<IAspect> a5, int n5) {
        return list(a1, n1, a2, n2, a3, n3, a4, n4).add(aspects.getOrThrow(a5), n5);
    }
}
