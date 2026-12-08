package com.leclowndu93150.thaumaturge.platform.neoforge.client.internal;

import com.google.common.collect.Iterables;
import com.leclowndu93150.thaumaturge.platform.neoforge.client.IRenderableSection;
import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.minecraft.client.renderer.chunk.SectionMesh;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.ApiStatus;

/** Adapts vanilla render sections to {@link IRenderableSection} (NeoForge patches the interface onto RenderSection). */
@ApiStatus.Internal
public final class RenderableSections {
    private RenderableSections() {}

    public static Iterable<? extends IRenderableSection> wrap(Iterable<SectionRenderDispatcher.RenderSection> sections) {
        return Iterables.transform(sections, Section::new);
    }

    private record Section(SectionRenderDispatcher.RenderSection section) implements IRenderableSection {
        @Override
        public BlockPos getRenderOrigin() {
            return section.getRenderOrigin();
        }

        @Override
        public AABB getBoundingBox() {
            return section.getBoundingBox();
        }

        @Override
        public boolean isEmpty() {
            SectionMesh mesh = section.getSectionMesh();
            return mesh == CompiledSectionMesh.EMPTY || mesh == CompiledSectionMesh.UNCOMPILED;
        }
    }
}
