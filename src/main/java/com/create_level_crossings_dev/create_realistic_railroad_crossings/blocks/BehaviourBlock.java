package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.BehaviourBlockEntity;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.footdablit2310.footlib.api.generic_base.block.FootRotatableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class BehaviourBlock extends FootRotatableBlock implements EntityBlock {
    protected BehaviourBlock(Properties properties) { super(properties); }

    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new BehaviourBlockEntity(pos, state);
    }

    @SuppressWarnings("unchecked")
    @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        return type == CRRCBlockEntities.BEHAVIOUR.get()
                ? (BlockEntityTicker<T>) (BlockEntityTicker<BehaviourBlockEntity>) BehaviourBlockEntity::tick
                : null;
    }

    @Override public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
            @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack, (short) 0, (short) 0);
    }

    @Override protected void neighborChanged(@NotNull BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, @NotNull Block neighborBlock, @NotNull BlockPos neighborPos,
            boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BehaviourBlockEntity entity) {
            entity.onNeighbourChanged();
        }
    }
}
