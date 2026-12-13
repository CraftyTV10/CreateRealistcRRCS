package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties;

import net.minecraft.world.level.block.state.properties.EnumProperty;

public class CRRCBlockStateProperties {
    public static final EnumProperty<DualLightStatus> DUAL_LIGHT_STATUS =
            EnumProperty.create("dual_light_status", DualLightStatus.class);

    public static final EnumProperty<TripleLightStatus> TRIPLE_LIGHT_STATUS =
            EnumProperty.create("triple_light_status", TripleLightStatus.class);
}
