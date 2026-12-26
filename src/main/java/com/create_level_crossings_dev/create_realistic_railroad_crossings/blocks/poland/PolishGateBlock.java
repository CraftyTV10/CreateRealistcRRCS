package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.BehaviourBlock;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PolishGateBlock extends BehaviourBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public PolishGateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }
}
