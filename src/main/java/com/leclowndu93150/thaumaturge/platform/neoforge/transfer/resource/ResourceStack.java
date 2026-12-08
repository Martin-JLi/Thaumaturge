package com.leclowndu93150.thaumaturge.platform.neoforge.transfer.resource;

/** An immutable pair of a resource and an amount. */
public record ResourceStack<T extends Resource>(T resource, int amount) {
    public boolean isEmpty() {
        return amount <= 0 || resource.isEmpty();
    }

    @Override
    public String toString() {
        return amount + "x " + resource;
    }
}
