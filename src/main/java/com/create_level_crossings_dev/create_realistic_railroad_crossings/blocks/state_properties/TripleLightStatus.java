package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public enum TripleLightStatus implements StringRepresentable {
    // RED WARNING LIGHTS
    LEFT_LIGHT_ON(LightLevel.ON, LightLevel.OFF, LightLevel.OFF),
    LEFT_LIGHT_DIM(LightLevel.DIM, LightLevel.OFF, LightLevel.OFF),
    RIGHT_LIGHT_ON(LightLevel.OFF, LightLevel.ON, LightLevel.OFF),
    RIGHT_LIGHT_DIM(LightLevel.OFF, LightLevel.DIM, LightLevel.OFF),
    BOTH_ON(LightLevel.ON, LightLevel.ON, LightLevel.OFF),
    BOTH_DIM(LightLevel.DIM, LightLevel.DIM, LightLevel.OFF),

    // WHITE POSITIVE LIGHT
    WHITE_LIGHT_ON(LightLevel.OFF, LightLevel.OFF, LightLevel.ON),
    WHITE_LIGHT_DIM(LightLevel.OFF, LightLevel.OFF, LightLevel.DIM),

    // RED / WHITE TRANSITION COMBINATIONS
    LEFT_WHITE_DIM(LightLevel.DIM, LightLevel.OFF, LightLevel.DIM),
    RIGHT_WHITE_DIM(LightLevel.OFF, LightLevel.DIM, LightLevel.DIM),
    LEFT_ON_WHITE_DIM(LightLevel.ON, LightLevel.OFF, LightLevel.DIM),
    RIGHT_ON_WHITE_DIM(LightLevel.OFF, LightLevel.ON, LightLevel.DIM),
    BOTH_WHITE_DIM(LightLevel.DIM, LightLevel.DIM, LightLevel.DIM),

    // ALL THREE LAMPS OFF
    ALL_OFF(LightLevel.OFF, LightLevel.OFF, LightLevel.OFF);

    private static final Map<LightCombination, TripleLightStatus> LOOKUP = createLookup();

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
        return Objects.requireNonNull(
                LOOKUP.get(new LightCombination(leftRed, rightRed, white)),
                () -> "Unsupported AŽD71 lamp combination: "
                        + leftRed + "/" + rightRed + "/" + white
        );
    }

    private static Map<LightCombination, TripleLightStatus> createLookup() {
        Map<LightCombination, TripleLightStatus> lookup = new HashMap<>();
        for (TripleLightStatus status : values()) {
            lookup.put(new LightCombination(status.leftRed, status.rightRed, status.white), status);
        }
        return Map.copyOf(lookup);
    }

    @Override
    public @NotNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public enum LightLevel {
        OFF,
        DIM,
        ON
    }

    private record LightCombination(LightLevel leftRed, LightLevel rightRed, LightLevel white) {
    }
}
