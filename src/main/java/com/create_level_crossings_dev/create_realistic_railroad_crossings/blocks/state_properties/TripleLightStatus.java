package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum TripleLightStatus implements StringRepresentable {
    // LEFT RED
    LEFT_LIGHT_ON(LightLevel.ON, LightLevel.OFF, LightLevel.OFF),
    LEFT_LIGHT_DIM(LightLevel.DIM, LightLevel.OFF, LightLevel.OFF),

    // RIGHT RED
    RIGHT_LIGHT_ON(LightLevel.OFF, LightLevel.ON, LightLevel.OFF),
    RIGHT_LIGHT_DIM(LightLevel.OFF, LightLevel.DIM, LightLevel.OFF),

    // BOTH RED
    BOTH_ON(LightLevel.ON, LightLevel.ON, LightLevel.OFF),
    BOTH_DIM(LightLevel.DIM, LightLevel.DIM, LightLevel.OFF),

    // WHITE
    WHITE_ON(LightLevel.OFF, LightLevel.OFF, LightLevel.ON),
    WHITE_DIM(LightLevel.OFF, LightLevel.OFF, LightLevel.DIM),

    // RED + WHITE TRANSITIONS
    LEFT_WHITE_DIM(LightLevel.DIM, LightLevel.OFF, LightLevel.DIM),
    RIGHT_WHITE_DIM(LightLevel.OFF, LightLevel.DIM, LightLevel.DIM),
    LEFT_ON_WHITE_DIM(LightLevel.ON, LightLevel.OFF, LightLevel.DIM),
    RIGHT_ON_WHITE_DIM(LightLevel.OFF, LightLevel.ON, LightLevel.DIM),
    BOTH_WHITE_DIM(LightLevel.DIM, LightLevel.DIM, LightLevel.DIM),

    // ALL LIGHTS OFF
    ALL_OFF(LightLevel.OFF, LightLevel.OFF, LightLevel.OFF);

    public enum LightLevel {
        OFF,
        DIM,
        ON
    }

    private final LightLevel leftRed;
    private final LightLevel rightRed;
    private final LightLevel white;

    TripleLightStatus(LightLevel leftRed, LightLevel rightRed, LightLevel white) {
        this.leftRed = leftRed;
        this.rightRed = rightRed;
        this.white = white;
    }

    public LightLevel leftRed() {
        return leftRed;
    }

    public LightLevel rightRed() {
        return rightRed;
    }

    public LightLevel white() {
        return white;
    }

    public static TripleLightStatus of(LightLevel leftRed, LightLevel rightRed, LightLevel white) {
        for (TripleLightStatus status : values()) {
            if (status.leftRed == leftRed
                    && status.rightRed == rightRed
                    && status.white == white) {
                return status;
            }
        }

        throw new IllegalArgumentException(
                "Unsupported triple-light combination: left=" + leftRed
                        + ", right=" + rightRed + ", white=" + white
        );
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
