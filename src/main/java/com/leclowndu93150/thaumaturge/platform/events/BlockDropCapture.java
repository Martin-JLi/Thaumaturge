package com.leclowndu93150.thaumaturge.platform.events;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

/** NeoForge's {@code Block#beginCapturingDrops/stopCapturingDrops}, used to fire {@code BlockDropsEvent}. */
public final class BlockDropCapture {
    private static final ThreadLocal<Deque<List<ItemEntity>>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    private BlockDropCapture() {}

    public static void begin() {
        STACK.get().push(new ArrayList<>());
    }

    public static List<ItemEntity> stop() {
        List<ItemEntity> captured = STACK.get().poll();
        return captured != null ? captured : new ArrayList<>();
    }

    public static boolean tryCapture(Entity entity) {
        List<ItemEntity> captured = STACK.get().peek();
        if (captured != null && entity instanceof ItemEntity item) {
            captured.add(item);
            return true;
        }
        return false;
    }
}
