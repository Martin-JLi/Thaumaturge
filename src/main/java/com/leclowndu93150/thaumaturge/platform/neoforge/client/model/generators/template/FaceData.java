package com.leclowndu93150.thaumaturge.platform.neoforge.client.model.generators.template;

import com.google.gson.JsonObject;
import org.jspecify.annotations.Nullable;

/** Serialization-only copy of NeoForge's {@code ExtraFaceData} (the {@code neoforge_data} model JSON block). */
record FaceData(int color, int lightEmission, boolean ambientOcclusion) {
    static final FaceData DEFAULT = new FaceData(0xFFFFFFFF, 0, true);

    @Nullable
    JsonObject toJson() {
        if (this.equals(DEFAULT)) {
            return null;
        }
        JsonObject json = new JsonObject();
        if (color != 0xFFFFFFFF) {
            json.addProperty("color", Integer.toHexString(color));
        }
        if (lightEmission != 0) {
            json.addProperty("light_emission", lightEmission);
        }
        if (!ambientOcclusion) {
            json.addProperty("ambient_occlusion", false);
        }
        return json;
    }
}
