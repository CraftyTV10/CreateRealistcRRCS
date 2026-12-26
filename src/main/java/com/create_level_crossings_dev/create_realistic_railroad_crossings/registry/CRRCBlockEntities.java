package com.create_level_crossings_dev.create_realistic_railroad_crossings.registry;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CRRCUtils;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.BehaviourBlockEntity;
import com.footdablit2310.footlib.api.easy_register.FootEasyRegisterSystem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class CRRCBlockEntities {
    public static final FootEasyRegisterSystem REGISTRAR = CRRCUtils.REGISTRAR;
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<BehaviourBlockEntity>> BEHAVIOUR;

    private CRRCBlockEntities() {}

    public static void register() {
        BEHAVIOUR = REGISTRAR.blockEntity("behaviour", BehaviourBlockEntity::new)
                .validBlocks(
                        CRRCBlocks.Polish.POLISH_SIGNAL_WITH_CROSS_1,
                        CRRCBlocks.Polish.POLISH_SIGNAL_WITH_CROSS_2,
                        CRRCBlocks.Polish.POLISH_GATE,
                        CRRCBlocks.Polish.POLISH_GATE_LONG,
                        CRRCBlocks.CzSk.AZD71,
                        CRRCBlocks.CzSk.AZD71_WHITE_LIGHT,
                        CRRCBlocks.CzSk.CZ_SK_BARRIER
                ).register();
    }
}
