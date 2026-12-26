package com.create_level_crossings_dev.create_realistic_railroad_crossings;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.BehaviourRepository;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.BuiltinBehaviourRegistry;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.renderer.BehaviourBlockEntityRenderer;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.DualLightStatus;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.LightLevel;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.TripleLightStatus;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.BlockDefinitionRegistry;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCItems;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCSoundEvents;
import com.footdablit2310.footlib.api.easy_register.FootEasyRegisterSystem;
import com.footdablit2310.footlib.api.easy_register.config.TabConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import java.util.Optional;

@Mod(value = CreateRealisticRailroadCrossings.MODID, dist = {Dist.CLIENT, Dist.DEDICATED_SERVER})
public class CreateRealisticRailroadCrossings {
    public static final String MODID = "create_realistic_railroad_crossings";
    public static final String MODNAME = "Create: Realistic Railroad Crossings";
    public static final String ABBREVIATED_MOD_NAME = "CRRC";
    public static FootEasyRegisterSystem REGISTRAR;
    public static final Logger LOGGER = LogUtils.getLogger();

    public CreateRealisticRailroadCrossings(IEventBus modbus, Dist dist) {
        REGISTRAR = new FootEasyRegisterSystem(MODID, modbus, MODNAME);
        BlockDefinitionRegistry.load();
        modbus.addListener(BlockDefinitionRegistry::registerBlocks);
        modbus.addListener(BlockDefinitionRegistry::registerItems);
        modbus.addListener(CRRCBlockEntities::register);
        modbus.addListener(event -> BlockDefinitionRegistry.registerPackFinders(event));
        NeoForge.EVENT_BUS.addListener(BlockDefinitionRegistry::addCreativeTabEntries);
        CRRCSoundEvents.register();
        CRRCItems.register();
        BuiltinBehaviourRegistry.register();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (ServerStartedEvent event) -> BehaviourRepository.load(event.getServer()));
        if (dist.isClient()) {
            modbus.addListener(CreateRealisticRailroadCrossings::registerRenderers);
            modbus.addListener(CreateRealisticRailroadCrossings::registerBlockColors);
        }
        REGISTRAR.registerCreativeTab(new TabConfig("create_realistic_railroad_crossings_creative_mode_tab",
                Component.literal(MODNAME), Optional.empty(), true, 96,
                Optional.empty(), Optional.empty(), Optional.empty()));
    }

    public static void registerRenderers(final EntityRenderersEvent.@NotNull RegisterRenderers event) {
        event.registerBlockEntityRenderer(CRRCBlockEntities.BEHAVIOUR, BehaviourBlockEntityRenderer::new);
    }

    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        for (var block : BlockDefinitionRegistry.blocks().values()) {
            var defaultState = block.defaultBlockState();
            if (defaultState.hasProperty(CRRCBlockStateProperties.DUAL_LIGHT_STATUS)) {
                event.register((state, level, pos, tintIndex) -> dualLightColor(state, tintIndex), block);
            }
            if (defaultState.hasProperty(CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS)) {
                event.register((state, level, pos, tintIndex) -> tripleLightColor(state, tintIndex), block);
            }
        }
    }

    private static int dualLightColor(BlockState state, int tintIndex) {
        if (!state.hasProperty(CRRCBlockStateProperties.DUAL_LIGHT_STATUS) || tintIndex < 0 || tintIndex > 1) return 0xFFFFFFFF;
        DualLightStatus status = state.getValue(CRRCBlockStateProperties.DUAL_LIGHT_STATUS);
        return lightColor(tintIndex == 0 ? status.leftRed() : status.rightRed(), false);
    }

    private static int tripleLightColor(BlockState state, int tintIndex) {
        if (!state.hasProperty(CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS) || tintIndex < 0 || tintIndex > 2) return 0xFFFFFFFF;
        TripleLightStatus status = state.getValue(CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS);
        LightLevel light = switch (tintIndex) {
            case 0 -> status.leftRed();
            case 1 -> status.rightRed();
            default -> status.white();
        };
        return lightColor(light, tintIndex == 2);
    }

    private static int lightColor(LightLevel level, boolean white) {
        if (white) return switch (level) {
            case OFF -> 0xFF696969;
            case DIM -> 0xFFB4B4B4;
            case ON -> 0xFFFFFFFF;
        };
        return switch (level) {
            case OFF -> 0xFF690000;
            case DIM -> 0xFFB40000;
            case ON -> 0xFFFF0000;
        };
    }
}
