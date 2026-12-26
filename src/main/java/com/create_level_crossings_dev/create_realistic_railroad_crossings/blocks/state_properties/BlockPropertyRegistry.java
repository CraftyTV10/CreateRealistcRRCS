package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Map;

public final class BlockPropertyRegistry {
    private static final Map<String, Property<?>> PROPERTIES = Map.of(
            "powered", BlockStateProperties.POWERED,
            "has_barrier", BooleanProperty.create("has_barrier"),
            "crossbuck_count", CRRCBlockStateProperties.CROSSBUCK_COUNT,
            "dual_light_status", CRRCBlockStateProperties.DUAL_LIGHT_STATUS,
            "triple_light_status", CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS
    );
    private BlockPropertyRegistry() {}

    public static Property<?> get(String id) {
        Property<?> property = PROPERTIES.get(id);
        if (property == null) throw new IllegalArgumentException("Unknown block-state property: " + id);
        return property;
    }

    public static BlockState applyDefaults(BlockState state, Map<String, String> defaults) {
        for (Map.Entry<String, String> entry : defaults.entrySet()) state = apply(state, entry.getKey(), entry.getValue());
        return state;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static BlockState apply(BlockState state, String id, String value) {
        Property property = get(id);
        Comparable parsed;
        if (id.equals("powered") || id.equals("has_barrier")) {
            parsed = Boolean.valueOf(value);
        } else if (property == CRRCBlockStateProperties.CROSSBUCK_COUNT) {
            parsed = Integer.valueOf(value);
        } else if (property == CRRCBlockStateProperties.DUAL_LIGHT_STATUS) {
            parsed = DualLightStatus.valueOf(value.toUpperCase(java.util.Locale.ROOT));
        } else if (property == CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS) {
            parsed = TripleLightStatus.valueOf(value.toUpperCase(java.util.Locale.ROOT));
        } else throw new IllegalArgumentException("No default parser for property " + id);
        return state.setValue(property, parsed);
    }
}
