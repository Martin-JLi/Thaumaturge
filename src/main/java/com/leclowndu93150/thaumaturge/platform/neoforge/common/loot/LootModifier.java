package com.leclowndu93150.thaumaturge.platform.neoforge.common.loot;

import com.mojang.datafixers.Products;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Base loot modifier. Supports both NeoForge 26.1's {@code "conditions": [...]} and 26.3's optional
 * {@code "condition"}; all present conditions must pass.
 */
public abstract class LootModifier implements IGlobalLootModifier {
    protected final List<LootItemCondition> conditions;
    protected final Optional<Holder<LootItemCondition>> condition;
    protected final int priority;

    protected static <T extends LootModifier> Products.P3<RecordCodecBuilder.Mu<T>, List<LootItemCondition>, Optional<Holder<LootItemCondition>>, Integer> codecStart(RecordCodecBuilder.Instance<T> instance) {
        return instance.group(LootItemCondition.DIRECT_CODEC.listOf().optionalFieldOf("conditions", List.of()).forGetter(lm -> lm.conditions),
                LootItemCondition.CODEC.optionalFieldOf("condition").forGetter(lm -> lm.condition), Codec.INT.optionalFieldOf("priority", DEFAULT_PRIORITY).forGetter(lm -> lm.priority));
    }

    protected LootModifier(List<LootItemCondition> conditions, Optional<Holder<LootItemCondition>> condition, int priority) {
        this.conditions = List.copyOf(conditions);
        this.condition = condition;
        this.priority = priority;
    }

    protected LootModifier(LootItemCondition[] conditions, int priority) {
        this(List.of(conditions), Optional.empty(), priority);
    }

    protected LootModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        this(new ArrayList<>(), condition, priority);
    }

    @Override
    public final ObjectArrayList<ItemStack> apply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        for (LootItemCondition c : conditions) {
            if (!c.test(context)) {
                return generatedLoot;
            }
        }
        if (condition.isPresent() && !condition.get().value().test(context)) {
            return generatedLoot;
        }
        return doApply(generatedLoot, context);
    }

    @Override
    public int priority() {
        return priority;
    }

    protected abstract ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context);
}
