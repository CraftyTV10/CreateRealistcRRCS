package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum TripleLightStatus implements StringRepresentable {
    // LEFT RED
    LEFT_LIGHT_ON,
    LEFT_LIGHT_DIM,

    // RIGHT RED
    RIGHT_LIGHT_ON,
    RIGHT_LIGHT_DIM,

    // BOTH RED
    BOTH_ON,
    BOTH_DIM,

    // WHITE
    WHITE_ON,
    WHITE_DIM,

    // RED + WHITE TRANSITIONS
    LEFT_WHITE_DIM,
    RIGHT_WHITE_DIM,

    LEFT_ON_WHITE_DIM,
    RIGHT_ON_WHITE_DIM,

    // ALL LIGHTS OFF
    ALL_OFF;

    @Override
    public @NotNull String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}