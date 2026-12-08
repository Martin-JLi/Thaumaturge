package com.leclowndu93150.thaumaturge.platform.neoforge.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** A named action that can play a sound (used by {@code FluidType}). */
public final class SoundAction {
    private static final Map<String, SoundAction> ACTIONS = new ConcurrentHashMap<>();

    public static SoundAction get(String name) {
        return ACTIONS.computeIfAbsent(name, SoundAction::new);
    }

    private final String name;

    private SoundAction(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "SoundAction[" + name + "]";
    }
}
