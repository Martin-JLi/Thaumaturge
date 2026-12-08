package com.leclowndu93150.thaumaturge.client.effect.rendertype;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.client.effect.pipeline.TTFXPipelines;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import com.leclowndu93150.thaumaturge.platform.api.distmarker.Dist;
import com.leclowndu93150.thaumaturge.platform.bus.api.SubscribeEvent;
import com.leclowndu93150.thaumaturge.platform.fml.common.EventBusSubscriber;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.event.RegisterRenderPipelinesEvent;

@EventBusSubscriber(modid = TTIds.MODID, value = Dist.CLIENT)
public final class BeamRenderType {
    public static final Identifier BEAM = TTIds.rl("textures/effect/beam1.png");
    public static final Identifier BEAML = TTIds.rl("textures/effect/beaml.png");
    public static final Identifier BEAMH = TTIds.rl("textures/effect/beamh.png");
    public static final Identifier NODE = TTIds.rl("textures/effect/auranodes.png");

    public static final RenderPipeline PIPELINE = TTFXPipelines.additiveTextured(TTIds.rl("pipeline/beam"));

    public static final RenderType TRUNK_BEAM = makeType("thaumaturge_beam_trunk_beam", BEAM);
    public static final RenderType TRUNK_BEAML = makeType("thaumaturge_beam_trunk_beaml", BEAML);
    public static final RenderType TRUNK_BEAMH = makeType("thaumaturge_beam_trunk_beamh", BEAMH);
    public static final RenderType NODE_TYPE = makeType("thaumaturge_beam_node", NODE);

    public static RenderType trunkForType(int type) {
        return switch (type) {
            case 1 -> TRUNK_BEAML;
            case 2 -> TRUNK_BEAMH;
            default -> TRUNK_BEAM;
        };
    }

    private static RenderType makeType(String name, Identifier texture) {
        return RenderType.create(name, TTFXPipelines.setup(PIPELINE).withTexture("Sampler0", texture).createRenderSetup());
    }

    @SubscribeEvent
    static void register(RegisterRenderPipelinesEvent event) {
        TTFXPipelines.register(event, PIPELINE);
    }

    private BeamRenderType() {}
}
