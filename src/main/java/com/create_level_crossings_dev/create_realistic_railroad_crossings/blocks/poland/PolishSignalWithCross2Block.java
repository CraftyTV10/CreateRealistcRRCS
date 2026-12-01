package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity.PolishSignalWithCrossBlockEntity;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.DualLightStatus;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class PolishSignalWithCross2Block extends FootRotatableBlock implements EntityBlock {

	public static final EnumProperty<DualLightStatus> DUAL_LIGHT_STATUS = Objects.requireNonNull(CRRCBlockStateProperties.DUAL_LIGHT_STATUS);

	public static final @NotNull VoxelShape BASE = Block.box(
		-5, 0, -5,
		5, 1, 5
	);

	public static final @NotNull VoxelShape POLE = Block.box(
		-1, 0, -1,
		1, 54, 1
	);

	public static final @NotNull VoxelShape HOUSING = Block.box(
		-11, 32, -4,
		11, 42, 2
	);

	public static final @NotNull VoxelShape CROSSBUCKS = Block.box(
		-10, 42, -2,
		10, 57, 0
	);

	public static final @NotNull VoxelShape SHAPE = Shapes.or(
		BASE,
		POLE,
		HOUSING,
		CROSSBUCKS
	).move(0.5, 0, 0.5);

	public PolishSignalWithCross2Block(BlockBehaviour.Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any()
			.setValue(DUAL_LIGHT_STATUS, DualLightStatus.BOTH_OFF)
		);
	}

	@Override
	public @NotNull RenderShape getRenderShape(@NotNull BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
		// this is where the properties are actually added to the state
		builder.add(DUAL_LIGHT_STATUS);
	}

	@Override
	protected void neighborChanged(@NotNull BlockState state,
								   @NotNull Level level,
								   @NotNull BlockPos pos,
								   @NotNull Block neighborBlock,
								   @NotNull BlockPos neighborPos,
								   boolean movedByPiston) {

		if (!level.isClientSide) {
			BlockEntity be = level.getBlockEntity(pos);

			if (be instanceof PolishSignalWithCrossBlockEntity crossing) {
				crossing.updateRedstone();
			}
		}

		super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
	}

	@Override
	public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state, @Nullable LivingEntity placer, @NotNull ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack, (short) 180, (short) 180);
	}

	private static <E extends BlockEntity, A extends BlockEntity> @Nullable BlockEntityTicker<A> createTickerHelper(
		BlockEntityType<A> type, BlockEntityType<E> checkedType, BlockEntityTicker<? super E> ticker
	) {
		return checkedType == type ? (BlockEntityTicker<A>) ticker : null;
	}

	@Override
	public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
		return new PolishSignalWithCrossBlockEntity(pos, state);
	}

	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
		return createTickerHelper(type, CRRCBlockEntities.Polish.POLISH_SIGNAL_WITH_CROSS.get(), PolishSignalWithCrossBlockEntity::tick);
	}

}