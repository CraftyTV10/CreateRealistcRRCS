package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.BehaviourBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.DualLightStatus;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

public class PolishSignalWithCross2Block extends BehaviourBlock {
    public static final EnumProperty<DualLightStatus> DUAL_LIGHT_STATUS = CRRCBlockStateProperties.DUAL_LIGHT_STATUS;
    public PolishSignalWithCross2Block(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DUAL_LIGHT_STATUS, DualLightStatus.BOTH_OFF));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        builder.add(DUAL_LIGHT_STATUS);
    }
}
