package com.leclowndu93150.thaumaturge.platform.neoforge.transfer;

import com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource.Resource;

/** Non-transactional setter for the contents of a handler index, used by menus. */
@FunctionalInterface
public interface IndexModifier<T extends Resource> {
    void set(int index, T resource, int amount);
}
