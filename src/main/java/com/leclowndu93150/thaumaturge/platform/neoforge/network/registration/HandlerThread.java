package com.leclowndu93150.thaumaturge.platform.neoforge.network.registration;

public enum HandlerThread {
    /** The main thread of the receiving side (render thread on the client, server thread on the server). */
    MAIN,
    /**
     * The network thread. On Fabric, payload receivers always run on the main thread, so handlers registered with
     * this also run on the main thread (without the exception guard used for {@link #MAIN}).
     */
    NETWORK;
}
