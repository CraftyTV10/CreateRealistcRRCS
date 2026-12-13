package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

public enum DualLightStatus implements StringRepresentable {
	// LEFT
	LEFT_LIGHT_ON(LightLevel.ON, LightLevel.OFF),
	LEFT_LIGHT_DIM(LightLevel.DIM, LightLevel.OFF),

	// RIGHT
	RIGHT_LIGHT_ON(LightLevel.OFF, LightLevel.ON),
	RIGHT_LIGHT_DIM(LightLevel.OFF, LightLevel.DIM),

	// BOTH
	BOTH_ON(LightLevel.ON, LightLevel.ON),
	BOTH_DIM(LightLevel.DIM, LightLevel.DIM),
	BOTH_OFF(LightLevel.OFF, LightLevel.OFF);

	private final LightLevel leftRed;
	private final LightLevel rightRed;

	DualLightStatus(LightLevel leftRed, LightLevel rightRed) {
		this.leftRed = leftRed;
		this.rightRed = rightRed;
	}

	public LightLevel leftRed() {
		return leftRed;
	}

	public LightLevel rightRed() {
		return rightRed;
	}

	@Override
	public @NotNull String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}
}