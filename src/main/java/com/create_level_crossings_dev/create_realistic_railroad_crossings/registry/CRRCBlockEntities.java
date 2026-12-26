package com.create_level_crossings_dev.create_realistic_railroad_crossings.registry;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CreateRealisticRailroadCrossings;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.BehaviourBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.RegisterEvent;

public final class CRRCBlockEntities {
    public static BlockEntityType<BehaviourBlockEntity> BEHAVIOUR;

    private CRRCBlockEntities() {}

    public static void register(RegisterEvent event) {
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> {
            Block[] validBlocks = BlockDefinitionRegistry.blocks().values().toArray(Block[]::new);
            if (validBlocks.length == 0) {
                throw new IllegalStateException("Cannot register the behaviour block entity without block definitions");
            }
            BEHAVIOUR = BlockEntityType.Builder.of(BehaviourBlockEntity::new, validBlocks).build(null);
            helper.register(ResourceLocation.fromNamespaceAndPath(
                    CreateRealisticRailroadCrossings.MODID, "behaviour"), BEHAVIOUR);
        });
    }
}
