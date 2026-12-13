package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.entity.Azd71BlockEntity;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.TripleLightStatus;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlocks;
import com.footdablit2310.footlib.api.generic_base.block.FootRotatableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Azd71Block extends FootRotatableBlock implements EntityBlock {

    public static final BooleanProperty HAS_BARRIER = BooleanProperty.create("has_barrier");
    public static final EnumProperty<TripleLightStatus> TRIPLE_LIGHT_STATUS =
            CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS;

    public Azd71Block(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(HAS_BARRIER, false)
                .setValue(TRIPLE_LIGHT_STATUS, TripleLightStatus.ALL_OFF));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        builder.add(HAS_BARRIER, TRIPLE_LIGHT_STATUS);
    }

    @Override
    public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new Azd71BlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull BlockState state,
            @Nullable LivingEntity placer,
            @NotNull ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack, (short) 0, (short) 0);
        updateBarrierState(level, pos, level.getBlockState(pos));
    }

    @Override
    protected void onPlace(
            @NotNull BlockState state,
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull BlockState oldState,
            boolean movedByPiston
    ) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!oldState.is(state.getBlock())) {
            updateBarrierState(level, pos, state);
        }
    }

    @Override
    protected void neighborChanged(
            @NotNull BlockState state,
            @NotNull Level level,
            @NotNull BlockPos pos,
            @NotNull Block neighborBlock,
            @NotNull BlockPos neighborPos,
            boolean movedByPiston
    ) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        updateBarrierState(level, pos, state);
    }

    private static void updateBarrierState(@NotNull Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide || !state.hasProperty(HAS_BARRIER)) {
            return;
        }

        boolean adjacentBarrier = false;
        for (Direction direction : Direction.values()) {
            if (level.getBlockState(pos.relative(direction)).is(CRRCBlocks.CzSk.CZ_SK_BARRIER.get())) {
                adjacentBarrier = true;
                break;
            }
        }

        if (state.getValue(HAS_BARRIER) != adjacentBarrier) {
            level.setBlock(pos, state.setValue(HAS_BARRIER, adjacentBarrier), Block.UPDATE_ALL);
        }
    }

    private static <E extends BlockEntity, A extends BlockEntity> @Nullable BlockEntityTicker<A> createTickerHelper(
            BlockEntityType<A> type,
            BlockEntityType<E> checkedType,
            BlockEntityTicker<? super E> ticker
    ) {
        return checkedType == type ? (BlockEntityTicker<A>) ticker : null;
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            @NotNull Level level,
            @NotNull BlockState state,
            @NotNull BlockEntityType<T> type
    ) {
        return createTickerHelper(type, CRRCBlockEntities.CzSk.AZD71.get(), Azd71BlockEntity::tick);
    }
}
