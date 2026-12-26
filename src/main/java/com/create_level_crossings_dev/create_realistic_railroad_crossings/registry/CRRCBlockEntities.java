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
                .validBlocks(CRRCBlocks.AZD71, CRRCBlocks.AZD71_WHITE_LIGHT, CRRCBlocks.CZ_SK_BARRIER,
                        CRRCBlocks.POLISH_GATE, CRRCBlocks.POLISH_GATE_LONG,
                        CRRCBlocks.POLISH_SIGNAL_WITH_CROSS_1, CRRCBlocks.POLISH_SIGNAL_WITH_CROSS_2)
                .register();
    }
}
