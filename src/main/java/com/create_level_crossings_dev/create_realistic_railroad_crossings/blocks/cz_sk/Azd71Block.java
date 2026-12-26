package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.BehaviourBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.TripleLightStatus;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.NotNull;

public class Azd71Block extends BehaviourBlock {
    public static final BooleanProperty HAS_BARRIER = BooleanProperty.create("has_barrier");
    public static final EnumProperty<TripleLightStatus> TRIPLE_LIGHT_STATUS = CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS;
    public Azd71Block(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(HAS_BARRIER, false)
                .setValue(TRIPLE_LIGHT_STATUS, TripleLightStatus.ALL_OFF));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        builder.add(HAS_BARRIER, TRIPLE_LIGHT_STATUS);
    }
}
