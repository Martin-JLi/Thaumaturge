package com.leclowndu93150.thaumaturge.platform.neoforge.network.registration;

import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadContext;
import com.leclowndu93150.thaumaturge.platform.neoforge.network.handling.IPayloadHandler;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** Collects payload registrations; {@code NetworkBridge} forwards them to Fabric networking. */
public final class NetworkRegistry {
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final List<PayloadRegistration<?>> REGISTRATIONS = new ArrayList<>();
    private static final Map<Identifier, PayloadRegistration<?>> BY_ID = new HashMap<>();
    private static boolean frozen;

    private NetworkRegistry() {}

    static synchronized void register(PayloadRegistration<?> registration) {
        if (frozen) {
            throw new IllegalStateException("Cannot register payload " + registration.type().id() + " after RegisterPayloadHandlersEvent");
        }
        Identifier id = registration.type().id();
        if (BY_ID.putIfAbsent(id, registration) != null) {
            throw new IllegalStateException("Payload " + id + " is already registered");
        }
        REGISTRATIONS.add(registration);
    }

    public static synchronized List<PayloadRegistration<?>> freeze() {
        frozen = true;
        return Collections.unmodifiableList(REGISTRATIONS);
    }

    public static @Nullable PayloadRegistration<?> get(Identifier id) {
        return BY_ID.get(id);
    }

    /** Dispatches a payload to the registered handler of the given side; backs {@link IPayloadContext#handle}. */
    @SuppressWarnings("unchecked")
    public static <T extends CustomPacketPayload> void dispatch(T payload, IPayloadContext context, boolean clientSide) {
        PayloadRegistration<T> registration = (PayloadRegistration<T>) BY_ID.get(payload.type().id());
        IPayloadHandler<T> handler = registration == null ? null : clientSide ? registration.clientHandler() : registration.serverHandler();
        if (handler == null) {
            LOGGER.warn("No {} handler registered for payload {}", clientSide ? "client" : "server", payload.type().id());
            return;
        }
        handler.handle(payload, context);
    }
}
