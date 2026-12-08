package com.leclowndu93150.thaumaturge.platform.neoforge.attachment;

import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import org.jspecify.annotations.Nullable;

/**
 * NeoForge's attachment accessors, injected (via Loom interface injection and {@code AttachmentHolderMixin}) into
 * Entity, BlockEntity, Level and ChunkAccess, and implemented on top of Fabric's {@link AttachmentTarget}.
 */
public interface IAttachmentHolder {
    private AttachmentTarget thaumaturge$target() {
        return (AttachmentTarget) this;
    }

    default <T> T getData(AttachmentType<T> type) {
        T value = thaumaturge$target().getAttached(type.fabric());
        if (value == null) {
            value = type.createDefault(this);
            thaumaturge$target().setAttached(type.fabric(), value);
        }
        return value;
    }

    default <T> T getData(Supplier<AttachmentType<T>> type) {
        return getData(type.get());
    }

    default boolean hasData(AttachmentType<?> type) {
        return thaumaturge$target().hasAttached(type.fabric());
    }

    default boolean hasData(Supplier<? extends AttachmentType<?>> type) {
        return hasData(type.get());
    }

    default <T> @Nullable T setData(AttachmentType<T> type, T data) {
        return thaumaturge$target().setAttached(type.fabric(), data);
    }

    default <T> @Nullable T setData(Supplier<AttachmentType<T>> type, T data) {
        return setData(type.get(), data);
    }

    default <T> @Nullable T removeData(AttachmentType<T> type) {
        return thaumaturge$target().removeAttached(type.fabric());
    }

    default <T> @Nullable T removeData(Supplier<AttachmentType<T>> type) {
        return removeData(type.get());
    }

    default <T> Optional<T> getExistingData(AttachmentType<T> type) {
        return Optional.ofNullable(thaumaturge$target().getAttached(type.fabric()));
    }

    default <T> Optional<T> getExistingData(Supplier<AttachmentType<T>> type) {
        return getExistingData(type.get());
    }

    default <T> @Nullable T getExistingDataOrNull(AttachmentType<T> type) {
        return thaumaturge$target().getAttached(type.fabric());
    }

    default <T> @Nullable T getExistingDataOrNull(Supplier<AttachmentType<T>> type) {
        return getExistingDataOrNull(type.get());
    }

    /** Forces a resync of a value that was mutated in place (Fabric only syncs on value change). */
    default <T> void syncData(AttachmentType<T> type) {
        AttachmentTarget target = thaumaturge$target();
        T value = target.getAttached(type.fabric());
        if (value != null) {
            target.removeAttached(type.fabric());
            target.setAttached(type.fabric(), value);
        }
    }

    default <T> void syncData(Supplier<AttachmentType<T>> type) {
        syncData(type.get());
    }
}
