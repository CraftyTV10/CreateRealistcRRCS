package com.create_level_crossings_dev.create_realistic_railroad_crossings.registry;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CreateRealisticRailroadCrossings;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.CrrcMetadata;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.BehaviourBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.BlockPropertyRegistry;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class BlockDefinitionRegistry {
    private static final String DIRECTORY = "block_definitions";
    private static final Path EXTERNAL_PACKS = FMLPaths.CONFIGDIR.get()
            .resolve(CreateRealisticRailroadCrossings.MODID).resolve("blockpacks");
    private static final Map<ResourceLocation, Definition> DEFINITIONS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, BehaviourBlock> BLOCKS = new LinkedHashMap<>();
    private static final List<Path> PACK_DIRECTORIES = new ArrayList<>();
    private static boolean loaded;

    private BlockDefinitionRegistry() {}

    public static synchronized void load() {
        if (loaded) throw new IllegalStateException("Block definitions have already been loaded");
        try {
            Files.createDirectories(EXTERNAL_PACKS);
            Path builtIn = ModList.get().getModFileById(CreateRealisticRailroadCrossings.MODID)
                    .getFile().findResource("data", CreateRealisticRailroadCrossings.MODID, DIRECTORY);
            if (Files.isDirectory(builtIn)) {
                Path metadataPath = ModList.get().getModFileById(CreateRealisticRailroadCrossings.MODID)
                        .getFile().findResource(".crrcmeta");
                CrrcMetadata metadata = CrrcMetadata.read(metadataPath, CreateRealisticRailroadCrossings.MODID);
                loadDefinitionDirectory(builtIn, CreateRealisticRailroadCrossings.MODID, metadata.environment());
            }

            try (var packs = Files.list(EXTERNAL_PACKS)) {
                for (Path pack : packs.filter(Files::isDirectory).sorted().toList()) {
                    Path data = pack.resolve("data");
                    if (!Files.isDirectory(data)) continue;
                    ensurePackMetadata(pack);
                    CrrcMetadata metadata = CrrcMetadata.read(
                            pack.resolve(".crrcmeta"), pack.getFileName().toString());
                    PACK_DIRECTORIES.add(pack);
                    try (var namespaces = Files.list(data)) {
                        for (Path namespace : namespaces.filter(Files::isDirectory).sorted().toList()) {
                            Path definitions = namespace.resolve(DIRECTORY);
                            if (Files.isDirectory(definitions)) {
                                loadDefinitionDirectory(definitions, namespace.getFileName().toString(),
                                        metadata.environment());
                            }
                        }
                    }
                }
            }

            if (DEFINITIONS.isEmpty()) throw new IllegalStateException("No block definitions were discovered");
            loaded = true;
            CreateRealisticRailroadCrossings.LOGGER.info(
                    "Discovered {} immutable block definitions from {} external block packs",
                    DEFINITIONS.size(), PACK_DIRECTORIES.size());
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to discover startup block definition packs", exception);
        }
    }

    private static void ensurePackMetadata(Path pack) throws IOException {
        Path metadata = pack.resolve("pack.mcmeta");
        if (!Files.exists(metadata)) {
            String name = pack.getFileName().toString().replace("\\", "\\\\").replace("\"", "\\\"");
            Files.writeString(metadata, """
                    {
                      "pack": {
                        "pack_format": 48,
                        "supported_formats": { "min_inclusive": 34, "max_inclusive": 48 },
                        "description": "CRRC block pack: %s"
                      }
                    }
                    """.formatted(name));
        }
    }

    private static void loadDefinitionDirectory(Path directory, String namespace,
                                                Map<String, String> environment) throws IOException {
        if (!namespace.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid block-pack namespace: " + namespace);
        }
        try (var files = Files.walk(directory)) {
            for (Path file : files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted(Comparator.naturalOrder()).toList()) {
                String relative = directory.relativize(file).toString().replace('\\', '/');
                String resourcePath = relative.substring(0, relative.length() - ".json".length());
                ResourceLocation id = ResourceLocation.tryParse(namespace + ":" + resourcePath);
                if (id == null) throw new IllegalArgumentException("Invalid block ID from " + file);
                try (Reader reader = Files.newBufferedReader(file)) {
                    JsonElement parsed = CrrcMetadata.substitute(JsonParser.parseReader(reader), environment);
                    Definition definition = parseDefinition(parsed, id, file);
                    if (DEFINITIONS.putIfAbsent(id, definition) != null) {
                        throw new IllegalArgumentException("Duplicate block definition ID: " + id);
                    }
                }
            }
        }
    }

    private static Definition parseDefinition(JsonElement element, ResourceLocation id, Path source) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException("Block definition must be an object: " + source);
        }
        JsonObject json = element.getAsJsonObject();
        Set<String> allowed = Set.of("id", "destroy_time", "explosion_resistance", "no_occlusion",
                "properties", "signal_source", "signal_above");
        for (String key : json.keySet()) {
            if (!allowed.contains(key)) throw new IllegalArgumentException("Unknown field '" + key + "' in " + source);
        }
        String declaredId = requiredString(json, "id", source);
        if (!declaredId.equals(id.getPath())) {
            throw new IllegalArgumentException("Definition ID '" + declaredId + "' does not match resource path '" + id + "'");
        }
        float destroyTime = optionalNumber(json, "destroy_time", 3.0F, source);
        float explosionResistance = optionalNumber(json, "explosion_resistance", 5.0F, source);
        if (destroyTime < 0 || explosionResistance < 0) {
            throw new IllegalArgumentException("Block hardness and explosion resistance must be non-negative: " + id);
        }
        boolean noOcclusion = optionalBoolean(json, "no_occlusion", true, source);
        if (!json.has("properties") || !json.get("properties").isJsonObject()) {
            throw new IllegalArgumentException("Missing properties object in " + source);
        }
        Map<String, String> properties = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("properties").entrySet()) {
            if (!entry.getValue().isJsonPrimitive() || !entry.getValue().getAsJsonPrimitive().isString()) {
                throw new IllegalArgumentException("Property defaults must be strings in " + source);
            }
            BlockPropertyRegistry.get(entry.getKey());
            properties.put(entry.getKey(), entry.getValue().getAsString());
        }
        boolean signalSource = optionalBoolean(json, "signal_source", false, source);
        String signalAbove = json.has("signal_above") ? requiredString(json, "signal_above", source) : "";
        if (signalSource && signalAbove.isBlank()) {
            throw new IllegalArgumentException("signal_source requires signal_above in " + source);
        }
        return new Definition(id, destroyTime, explosionResistance, noOcclusion,
                Map.copyOf(properties), signalSource, signalAbove);
    }

    private static String requiredString(JsonObject json, String key, Path source) {
        if (!json.has(key) || !json.get(key).isJsonPrimitive()
                || !json.getAsJsonPrimitive(key).isString()) {
            throw new IllegalArgumentException("Missing or invalid string '" + key + "' in " + source);
        }
        return json.get(key).getAsString();
    }

    private static float optionalNumber(JsonObject json, String key, float fallback, Path source) {
        if (!json.has(key)) return fallback;
        try {
            float value = json.get(key).getAsFloat();
            if (!Float.isFinite(value)) throw new NumberFormatException("not finite");
            return value;
        } catch (RuntimeException exception) {
            throw new IllegalArgumentException("Invalid numeric field '" + key + "' in " + source, exception);
        }
    }

    private static boolean optionalBoolean(JsonObject json, String key, boolean fallback, Path source) {
        if (!json.has(key)) return fallback;
        if (!json.get(key).isJsonPrimitive() || !json.getAsJsonPrimitive(key).isBoolean()) {
            throw new IllegalArgumentException("Invalid boolean field '" + key + "' in " + source);
        }
        return json.get(key).getAsBoolean();
    }

    public static void registerBlocks(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> DEFINITIONS.forEach((id, definition) -> {
            BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                    .destroyTime(definition.destroyTime())
                    .explosionResistance(definition.explosionResistance());
            if (definition.noOcclusion()) properties.noOcclusion();
            BehaviourBlock block = BehaviourBlock.create(properties,
                    List.copyOf(definition.properties().keySet()), definition.properties(),
                    definition.signalSource(), definition.signalAbove(), id.getNamespace());
            helper.register(id, block);
            BLOCKS.put(id, block);
        }));
    }

    public static void registerItems(RegisterEvent event) {
        event.register(Registries.ITEM, helper -> BLOCKS.forEach((id, block) -> {
            Item.Properties properties = new Item.Properties();
            helper.register(id, new BlockItem(block, properties));
        }));
    }

    public static void registerPackFinders(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA
                && event.getPackType() != PackType.CLIENT_RESOURCES) return;
        for (Path directory : PACK_DIRECTORIES) {
            Pack pack = Pack.readMetaAndCreate(
                    new PackLocationInfo("crrc_" + directory.getFileName(),
                            Component.literal("CRRC Block Pack: " + directory.getFileName()),
                            PackSource.BUILT_IN, Optional.empty()),
                    new PathPackResources.PathResourcesSupplier(directory),
                    event.getPackType(),
                    new PackSelectionConfig(true, Pack.Position.TOP, false)
            );
            if (pack != null) event.addRepositorySource(consumer -> consumer.accept(pack));
            else CreateRealisticRailroadCrossings.LOGGER.error(
                    "Could not load block pack metadata from {}", directory);
        }
    }

    public static void addCreativeTabEntries(BuildCreativeModeTabContentsEvent event) {
        ResourceLocation tabId = ResourceLocation.fromNamespaceAndPath(
                CreateRealisticRailroadCrossings.MODID,
                CreateRealisticRailroadCrossings.MODID + "_creative_mode_tab");
        if (event.getTabKey().location().equals(tabId)) BLOCKS.values().forEach(event::accept);
    }

    public static Map<ResourceLocation, BehaviourBlock> blocks() {
        return Collections.unmodifiableMap(BLOCKS);
    }

    private record Definition(ResourceLocation id, float destroyTime, float explosionResistance,
                              boolean noOcclusion, Map<String, String> properties,
                              boolean signalSource, String signalAbove) {}
}
