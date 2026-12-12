package com.create_level_crossings_dev.create_realistic_railroad_crossings;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.renderer.Azd71Render;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.renderer.CzSkBarrierRender;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.renderer.PolishGateRender;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.renderer.PolishSignalWithCrossRender;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlocks;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCItems;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCSoundEvents;
import com.footdablit2310.footlib.api.easy_register.FootEasyRegisterSystem;
import com.footdablit2310.footlib.api.easy_register.config.TabConfig;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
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
        CRRCBlocks.register();
        CRRCBlockEntities.register();
        CRRCSoundEvents.register();
        CRRCItems.register();

        if (dist.isClient()) {
            modbus.addListener(CreateRealisticRailroadCrossings::registerRenderers);
        }

        // Register CreativeTab last so it can be populated beforehand.
        REGISTRAR.registerCreativeTab(
                new TabConfig(
                        "create_realistic_railroad_crossings_creative_mode_tab",
                        Component.literal(MODNAME),
                        Optional.empty(),
                        true,
                        96,
                        Optional.empty(),
                        Optional.empty(),
                        Optional.empty()
                )
        );
    }

    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.@NotNull RegisterRenderers event) {
        event.registerBlockEntityRenderer(CRRCBlockEntities.Polish.POLISH_GATE.get(), PolishGateRender::new);
        event.registerBlockEntityRenderer(CRRCBlockEntities.Polish.POLISH_SIGNAL_WITH_CROSS.get(), PolishSignalWithCrossRender::new);
        event.registerBlockEntityRenderer(CRRCBlockEntities.CzSk.AZD71.get(), Azd71Render::new);
        event.registerBlockEntityRenderer(CRRCBlockEntities.CzSk.CZ_SK_BARRIER.get(), CzSkBarrierRender::new);
    }
}
