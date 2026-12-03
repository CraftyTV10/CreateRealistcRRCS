package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.footdablit2310.footlib.api.animation.AnimationAPI;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class PolishGateBlockEntity extends FootAnimatedBlockEntity {

    private static final int MIN_ANIMATION_TICKS = 100;

    private int animationCooldown;
    private boolean initialized;
    private boolean lastPowered;
    private boolean pendingPowered;
    private boolean animatedPowered;

    public PolishGateBlockEntity(BlockPos pos, BlockState state) {
        super(CRRCBlockEntities.Polish.POLISH_GATE.get(), pos, state);
    }

    public static void tick(
            Level level,
            BlockPos pos,
            BlockState state,
            PolishGateBlockEntity blockEntity
    ) {
        if (blockEntity.tickRotation()) {
            blockEntity.setChanged();
        }

        if (!level.isClientSide) {
            tickAnimation(state, blockEntity);
        }
    }

    /**
     * Both Polish gate variants use the same FootLib animation names.
     * Each block has its own animation JSON because their model geometry differs.
     */
    private static void tickAnimation(
            BlockState state,
            PolishGateBlockEntity blockEntity
    ) {
        boolean powered = state.getValue(BlockStateProperties.POWERED);

        if (!blockEntity.initialized) {
            blockEntity.lastPowered = powered;
            blockEntity.pendingPowered = powered;
            blockEntity.animatedPowered = powered;
            blockEntity.initialized = true;
            return;
        }

        if (powered != blockEntity.lastPowered) {
            blockEntity.lastPowered = powered;
            blockEntity.pendingPowered = powered;
        }

        if (blockEntity.animationCooldown > 0) {
            blockEntity.animationCooldown--;
        }

        if (blockEntity.animationCooldown != 0
                || blockEntity.pendingPowered == blockEntity.animatedPowered) {
            return;
        }

        // POWERED=true closes the gate; POWERED=false opens it.
        String animationName = blockEntity.pendingPowered ? "Zamykanie" : "Otwarcie";

        if (AnimationAPI.play(blockEntity, animationName)) {
            blockEntity.animatedPowered = blockEntity.pendingPowered;
            blockEntity.animationCooldown = MIN_ANIMATION_TICKS;
        }
    }
}
