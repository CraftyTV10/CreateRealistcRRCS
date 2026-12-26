package com.create_level_crossings_dev.create_realistic_railroad_crossings.registry;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CRRCUtils;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class CRRCItems {
    private CRRCItems() {}

    public static void register() {
        Poland.register();
        Serbia.register();
        CzSk.register();
        German.register();
        Dutch.register();
        Belgium.register();
        Soviet.register();
    }

    public static final class Poland {
        public static DeferredHolder<Item, Item> CROSSBUCK_WRENCH;
        private Poland() {}

        public static void register() {
            CROSSBUCK_WRENCH = CRRCUtils.REGISTRAR.item("crossbuck_wrench",
                    () -> new Item(new Item.Properties()))
                    .creativeTab(CRRCUtils.CREATIVE_MODE_TAB_NAME)
                    .register();
        }
    }

    public static final class Serbia {
        private Serbia() {}
        public static void register() {}
    }
    public static final class CzSk {
        private CzSk() {}
        public static void register() {}
    }
    public static final class German {
        private German() {}
        public static void register() {}
    }
    public static final class Dutch {
        private Dutch() {}
        public static void register() {}
    }
    public static final class Belgium {
        private Belgium() {}
        public static void register() {}
    }
    public static final class Soviet {
        private Soviet() {}
        public static void register() {}
    }
}
