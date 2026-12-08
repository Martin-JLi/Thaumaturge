/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package com.leclowndu93150.thaumaturge.platform.neoforge.client.model.generators.template;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.math.Quadrant;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.CuboidModelElement;
import net.minecraft.client.resources.model.cuboid.CuboidRotation;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public final class ExtendedModelTemplate extends ModelTemplate {
    // ItemTransform.Deserializer's defaults are private in vanilla
    private static final Vector3fc DEFAULT_ROTATION = new Vector3f();
    private static final Vector3fc DEFAULT_TRANSLATION = new Vector3f();
    private static final Vector3fc DEFAULT_SCALE = new Vector3f(1.0F, 1.0F, 1.0F);

    final Map<ItemDisplayContext, TransformVecBuilder> transforms;
    final List<ElementBuilder> elements;
    @Nullable
    final CustomLoaderBuilder customLoader;
    final RootTransformsBuilder rootTransforms;
    final Map<String, Boolean> partVisibilities;
    @Nullable
    final Boolean ambientOcclusion;
    final UnbakedModel.@Nullable GuiLight guiLight;
    final Map<String, FaceData> itemLayerFaceData;

    ExtendedModelTemplate(ExtendedModelTemplateBuilder builder) {
        super(builder.parent, builder.suffix, builder.requiredSlots.toArray(TextureSlot[]::new));
        this.transforms = Map.copyOf(builder.transforms);
        this.elements = List.copyOf(builder.elements);
        this.customLoader = builder.customLoader;
        this.rootTransforms = builder.rootTransforms;
        this.partVisibilities = builder.partVisibilities;
        this.ambientOcclusion = builder.ambientOcclusion;
        this.guiLight = builder.guiLight;
        this.itemLayerFaceData = builder.itemLayerFaceData;
    }

    // NeoForge patches ModelTemplate#create to delegate to an overridable createBaseTemplate; here the vanilla JSON is decorated instead.
    @Override
    public Identifier create(Identifier target, TextureMapping textures, BiConsumer<Identifier, ModelInstance> output) {
        return super.create(target, textures, (id, base) -> output.accept(id, () -> extend(base.get().getAsJsonObject())));
    }

    private JsonObject extend(JsonObject root) {

        if (this.ambientOcclusion != null) {
            root.addProperty("ambientocclusion", this.ambientOcclusion);
        }

        if (this.guiLight != null) {
            root.addProperty("gui_light", this.guiLight == UnbakedModel.GuiLight.FRONT ? "front" : "side");
        }

        if (!this.transforms.isEmpty()) {
            JsonObject display = new JsonObject();
            for (Map.Entry<ItemDisplayContext, TransformVecBuilder> e : this.transforms.entrySet()) {
                JsonObject transform = new JsonObject();
                TransformVecBuilder.Transform vec = e.getValue().build();
                if (vec.rotation().equals(DEFAULT_ROTATION) && vec.translation().equals(DEFAULT_TRANSLATION) && vec.scale().equals(DEFAULT_SCALE) && vec.rightRotation().equals(DEFAULT_ROTATION))
                    continue;
                var hasRightRotation = !vec.rightRotation().equals(DEFAULT_ROTATION);
                if (!vec.translation().equals(DEFAULT_TRANSLATION)) {
                    transform.add("translation", serializeVector3f(vec.translation()));
                }
                if (!vec.rotation().equals(DEFAULT_ROTATION)) {
                    transform.add(hasRightRotation ? "left_rotation" : "rotation", serializeVector3f(vec.rotation()));
                }
                if (!vec.scale().equals(DEFAULT_SCALE)) {
                    transform.add("scale", serializeVector3f(vec.scale()));
                }
                if (hasRightRotation) {
                    transform.add("right_rotation", serializeVector3f(vec.rightRotation()));
                }
                display.add(e.getKey().getSerializedName(), transform);
            }
            root.add("display", display);
        }

        if (!this.elements.isEmpty()) {
            JsonArray elements = new JsonArray();
            this.elements.forEach(builder -> {
                CuboidModelElement part = builder.build();
                JsonObject partObj = new JsonObject();
                partObj.add("from", serializeVector3f(part.from()));
                partObj.add("to", serializeVector3f(part.to()));

                if (part.rotation() != null) {
                    JsonObject rotation = new JsonObject();
                    rotation.add("origin", serializeVector3f(part.rotation().origin()));
                    switch (part.rotation().value()) {
                        case CuboidRotation.SingleAxisRotation(Direction.Axis axis,float angle) -> {
                            rotation.addProperty("axis", axis.getSerializedName());
                            rotation.addProperty("angle", angle);
                        }
                        case CuboidRotation.EulerXYZRotation(float x,float y,float z) -> {
                            rotation.addProperty("x", x);
                            rotation.addProperty("y", y);
                            rotation.addProperty("z", z);
                        }
                        default -> throw new IllegalArgumentException("Unrecognized BlockElementRotation.RotationValue: " + part.rotation().value());
                    }
                    if (part.rotation().rescale()) {
                        rotation.addProperty("rescale", true);
                    }
                    partObj.add("rotation", rotation);
                }

                if (part.shadeDirectionOverride() != null) {
                    partObj.addProperty("shade_direction_override", part.shadeDirectionOverride().getSerializedName());
                }

                if (part.lightEmission() != 0) {
                    partObj.addProperty("light_emission", part.lightEmission());
                }

                JsonObject partData = builder.faceData().toJson();
                if (partData != null) {
                    partObj.add("neoforge_data", partData);
                }

                JsonObject faces = new JsonObject();
                for (Direction dir : Direction.values()) {
                    CuboidFace face = part.faces().get(dir);
                    if (face == null)
                        continue;

                    JsonObject faceObj = new JsonObject();
                    faceObj.addProperty("texture", serializeLocOrKey(face.texture()));
                    CuboidFace.UVs uvs = face.uvs();
                    if (uvs != null && !uvs.equals(defaultFaceUV(part.from(), part.to(), dir))) {
                        JsonArray uvArr = new JsonArray();
                        uvArr.add(uvs.minU());
                        uvArr.add(uvs.minV());
                        uvArr.add(uvs.maxU());
                        uvArr.add(uvs.maxV());
                        faceObj.add("uv", uvArr);
                    }
                    if (face.cullForDirection() != null) {
                        faceObj.addProperty("cullface", face.cullForDirection().getSerializedName());
                    }
                    if (face.rotation() != Quadrant.R0) {
                        faceObj.addProperty("rotation", face.rotation().shift * 90);
                    }
                    if (face.tintIndex() != -1) {
                        faceObj.addProperty("tintindex", face.tintIndex());
                    }
                    JsonObject faceData = builder.faceData(dir).toJson();
                    if (faceData != null) {
                        faceObj.add("neoforge_data", faceData);
                    }
                    faces.add(dir.getSerializedName(), faceObj);
                }
                if (!part.faces().isEmpty()) {
                    partObj.add("faces", faces);
                }
                elements.add(partObj);
            });
            root.add("elements", elements);
        }

        // If there were any transform properties set, add them to the output.
        JsonObject transform = rootTransforms.toJson();
        if (!transform.isEmpty()) {
            root.add("transform", transform);
        }

        if (!this.itemLayerFaceData.isEmpty()) {
            JsonObject textures = root.getAsJsonObject("textures");
            this.itemLayerFaceData.forEach((layer, data) -> {
                JsonObject dataJson = data.toJson();
                if (dataJson == null) {
                    return;
                }
                if (!textures.has(layer)) {
                    throw new IllegalStateException("Cannot serialize item layer face data for missing item model layer '" + layer + "'");
                }

                JsonElement texEntry = textures.get(layer);
                JsonObject texObject;
                if (texEntry.isJsonObject()) {
                    texObject = (JsonObject) texEntry;
                } else {
                    texObject = new JsonObject();
                    texObject.addProperty("sprite", texEntry.getAsString());
                    textures.add(layer, texObject);
                }
                texObject.add("neoforge_data", dataJson);
            });
        }

        if (!partVisibilities.isEmpty()) {
            JsonObject visibilityJson = new JsonObject();
            for (Map.Entry<String, Boolean> entry : partVisibilities.entrySet()) {
                visibilityJson.addProperty(entry.getKey(), entry.getValue());
            }
            root.add("visibility", visibilityJson);
        }

        if (customLoader != null)
            return customLoader.toJson(root);

        return root;
    }

    private static String serializeLocOrKey(String tex) {
        if (tex.charAt(0) == '#') {
            return tex;
        }
        return Identifier.parse(tex).toString();
    }

    private static JsonArray serializeVector3f(Vector3fc vec) {
        JsonArray ret = new JsonArray();
        ret.add(serializeFloat(vec.x()));
        ret.add(serializeFloat(vec.y()));
        ret.add(serializeFloat(vec.z()));
        return ret;
    }

    private static Number serializeFloat(float f) {
        if ((int) f == f) {
            return (int) f;
        }
        return f;
    }

    // Copy of FaceBakery#defaultFaceUV (package-private in vanilla)
    private static CuboidFace.UVs defaultFaceUV(Vector3fc from, Vector3fc to, Direction facing) {
        return switch (facing) {
            case DOWN -> new CuboidFace.UVs(from.x(), 16.0F - to.z(), to.x(), 16.0F - from.z());
            case UP -> new CuboidFace.UVs(from.x(), from.z(), to.x(), to.z());
            case NORTH -> new CuboidFace.UVs(16.0F - to.x(), 16.0F - to.y(), 16.0F - from.x(), 16.0F - from.y());
            case SOUTH -> new CuboidFace.UVs(from.x(), 16.0F - to.y(), to.x(), 16.0F - from.y());
            case WEST -> new CuboidFace.UVs(from.z(), 16.0F - to.y(), to.z(), 16.0F - from.y());
            case EAST -> new CuboidFace.UVs(16.0F - to.z(), 16.0F - to.y(), 16.0F - from.z(), 16.0F - from.y());
        };
    }
}
