package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.BehaviourBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;

public class CzSkBarrierBlock extends BehaviourBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public CzSkBarrierBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(POWERED);
    }
    @Override public boolean isSignalSource(@NotNull BlockState state) { return true; }
    @Override public int getSignal(@NotNull BlockState state, @NotNull BlockGetter level,
            @NotNull BlockPos pos, @NotNull Direction direction) {
        if (direction != Direction.DOWN || !state.getValue(POWERED)) return 0;
        return level.getBlockState(pos.above()).is(CRRCBlocks.CzSk.AZD71.get()) ? 15 : 0;
    }
}
