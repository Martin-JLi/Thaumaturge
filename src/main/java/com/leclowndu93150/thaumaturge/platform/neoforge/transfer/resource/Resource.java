package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource;

/** Immutable description of a transferable thing (an item or fluid variant, without an amount). */
public interface Resource {
    /** {@return whether this is the empty resource} */
    boolean isEmpty();
}
