package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.repository.Pack;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Root-level .crrcmeta metadata for a CRRRC datapack. */
public record CrrcMetadata(String namespace, Map<String, String> environment) {
    public static final int SUPPORTED_FORMAT_VERSION = 1;
    private static final Pattern NAMESPACE = Pattern.compile("[a-z0-9_.-]+");
    private static final Pattern VARIABLE_NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final Pattern VARIABLE = Pattern.compile("\\$\\{([A-Za-z_][A-Za-z0-9_]*)}");

    public CrrcMetadata {
        if (namespace == null || !NAMESPACE.matcher(namespace).matches()) {
            throw new IllegalArgumentException(".crrcmeta namespace must be a valid non-empty resource namespace");
        }
        environment = Map.copyOf(environment);
    }

    /** Reads .crrcmeta from each selected pack root. Packs without CRRRC data may omit it. */
    public static Map<String, CrrcMetadata> loadSelectedPacks(MinecraftServer server) {
        Map<String, CrrcMetadata> metadata = new HashMap<>();
        for (Pack pack : server.getPackRepository().getSelectedPacks()) {
            try (PackResources resources = pack.open()) {
                var rootResource = resources.getRootResource(".crrcmeta");
                if (rootResource == null) continue;
                try (InputStream input = rootResource.get();
                     InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                    CrrcMetadata parsed = parse(JsonParser.parseReader(reader), pack.getId());
                    metadata.put(pack.getId(), parsed);
                }
            } catch (Exception exception) {
                throw new IllegalStateException("Could not read .crrcmeta from datapack '" + pack.getId() + "'", exception);
            }
        }
        return Map.copyOf(metadata);
    }

    public static CrrcMetadata read(Path path, String packId) throws IOException {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return parse(JsonParser.parseReader(reader), packId);
        }
    }

    private static CrrcMetadata parse(JsonElement element, String packId) {
        if (element == null || !element.isJsonObject()) {
            throw new IllegalArgumentException(".crrcmeta in pack '" + packId + "' must contain a JSON object");
        }
        JsonObject root = element.getAsJsonObject();
        for (String key : root.keySet()) {
            if (!Set.of("format_version", "namespace", "environment").contains(key)) {
                throw new IllegalArgumentException(".crrcmeta in pack '" + packId + "' has unknown field '" + key + "'");
            }
        }
        JsonElement version = root.get("format_version");
        if (version == null || !version.isJsonPrimitive() || !version.getAsJsonPrimitive().isNumber()
                || !version.getAsString().equals(Integer.toString(SUPPORTED_FORMAT_VERSION))) {
            throw new IllegalArgumentException("Unsupported .crrcmeta format_version in pack '" + packId
                    + "': expected exactly " + SUPPORTED_FORMAT_VERSION);
        }
        JsonElement namespaceElement = root.get("namespace");
        if (namespaceElement == null || !namespaceElement.isJsonPrimitive()
                || !namespaceElement.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(".crrcmeta namespace in pack '" + packId + "' must be a string");
        }

        Map<String, String> environment = new HashMap<>();
        JsonElement environmentElement = root.get("environment");
        if (environmentElement != null) {
            if (!environmentElement.isJsonObject()) {
                throw new IllegalArgumentException(".crrcmeta environment in pack '" + packId + "' must be an object");
            }
            for (Map.Entry<String, JsonElement> entry : environmentElement.getAsJsonObject().entrySet()) {
                if (!VARIABLE_NAME.matcher(entry.getKey()).matches()
                        || !entry.getValue().isJsonPrimitive()
                        || !entry.getValue().getAsJsonPrimitive().isString()) {
                    throw new IllegalArgumentException("Invalid environment entry '" + entry.getKey()
                            + "' in .crrcmeta from pack '" + packId + "': names and values must be strings");
                }
                environment.put(entry.getKey(), entry.getValue().getAsString());
            }
        }
        return new CrrcMetadata(namespaceElement.getAsString(), environment);
    }

    /** Replaces variables in JSON string values only; object keys and non-string values are untouched. */
    public static JsonElement substitute(JsonElement element, Map<String, String> environment) {
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                entry.setValue(substitute(entry.getValue(), environment));
            }
        } else if (element.isJsonArray()) {
            for (int i = 0; i < element.getAsJsonArray().size(); i++) {
                element.getAsJsonArray().set(i, substitute(element.getAsJsonArray().get(i), environment));
            }
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            String input = element.getAsString();
            Matcher matcher = VARIABLE.matcher(input);
            StringBuffer output = new StringBuffer();
            while (matcher.find()) {
                String name = matcher.group(1);
                String value = environment.get(name);
                if (value == null) {
                    throw new IllegalArgumentException("Undefined CRRC environment variable ${" + name + "}");
                }
                matcher.appendReplacement(output, Matcher.quoteReplacement(value));
            }
            matcher.appendTail(output);
            return new com.google.gson.JsonPrimitive(output.toString());
        }
        return element;
    }
}
