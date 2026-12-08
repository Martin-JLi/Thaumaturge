package com.leclowndu93150.thaumaturge.platform.mixin;

import com.leclowndu93150.thaumaturge.platform.neoforge.attachment.IAttachmentHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({Entity.class, BlockEntity.class, Level.class, ChunkAccess.class})
public abstract class AttachmentHolderMixin implements IAttachmentHolder {}
