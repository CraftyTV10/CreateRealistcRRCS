package com.create_level_crossings_dev.create_realistic_railroad_crossings.registry;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CRRCUtils;
import com.footdablit2310.footlib.api.easy_register.FootEasyRegisterSystem;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

public class CRRCSoundEvents {
	private static final FootEasyRegisterSystem REGISTRAR = CRRCUtils.REGISTRAR;
	public static DeferredHolder<SoundEvent, SoundEvent> POLISH_RAIL_CROSSING;
	private static DeferredHolder<SoundEvent, SoundEvent> CZ_SK_RAIL_CROSSING;
	public static void register() {
		POLISH_RAIL_CROSSING = REGISTRAR.soundEvent().createVariableRangeEvent("polish_rail_crossing");
		CZ_SK_RAIL_CROSSING = REGISTRAR.soundEvent().createVariableRangeEvent("cz_sk_rail_crossing");

	}
}
