package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CreateRealisticRailroadCrossings;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public final class BehaviourBlockEntity extends FootAnimatedBlockEntity {
    private final BehaviourRuntime runtime;

    public BehaviourBlockEntity(BlockPos pos, BlockState state) {
        super(CRRCBlockEntities.BEHAVIOUR.get(), pos, state);
        ResourceLocation blockId = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
        this.runtime = new BehaviourRuntime(blockId);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, BehaviourBlockEntity entity) {
        if (entity.tickRotation()) entity.setChanged();
        if (level != null && !level.isClientSide) {
            try {
                entity.runtime.executeTick(level, pos, entity);
                if (entity.runtime.consumeDirty()) entity.setChanged();
            } catch (RuntimeException exception) {
                CreateRealisticRailroadCrossings.LOGGER.error(
                        "Behaviour execution failed at {} for {}: {}",
                        pos, entity.runtime.behaviourId(), exception.getMessage(), exception
                );
            }
        }
    }

    public void onNeighbourChanged() {
        if (level == null || level.isClientSide) return;
        try {
            runtime.executeNeighbourChanged(level, worldPosition, this);
            if (runtime.consumeDirty()) setChanged();
        } catch (RuntimeException exception) {
            CreateRealisticRailroadCrossings.LOGGER.error(
                    "Neighbour behaviour failed at {} for {}: {}",
                    worldPosition, runtime.behaviourId(), exception.getMessage(), exception
            );
        }
    }

    public BehaviourRuntime runtime() { return runtime; }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.saveAdditional(tag, registries);
        runtime.save(tag);
    }

    @Override
    protected void loadAdditional(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        super.loadAdditional(tag, registries);
        runtime.load(tag);
    }
}
