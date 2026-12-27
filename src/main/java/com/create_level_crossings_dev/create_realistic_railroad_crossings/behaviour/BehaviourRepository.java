package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CreateRealisticRailroadCrossings;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Immutable server-lifetime snapshot; intentionally not a datapack reload listener. */
public final class BehaviourRepository {
    private static volatile Map<ResourceLocation, BehaviourDefinition> definitions = Map.of();
    private BehaviourRepository() {}

    public static void load(MinecraftServer server) {
        Map<ResourceLocation, BehaviourDefinition> loaded = new HashMap<>();
        Map<String, CrrcMetadata> metadataByPack = CrrcMetadata.loadSelectedPacks(server);
        server.getResourceManager().listResourceStacks("crrc_behaviours",
                location -> location.getPath().endsWith(".json")).forEach((file, resources) -> {
            if (resources.isEmpty()) return;
            var resource = resources.get(resources.size() - 1);
            String path = file.getPath();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    file.getNamespace(),
                    path.substring("crrc_behaviours/".length(), path.length() - ".json".length())
            );
            try (Reader reader = resource.openAsReader()) {
                CrrcMetadata metadata = metadataByPack.get(resource.getSourcePackId());
                if (metadata == null) {
                    throw new IllegalArgumentException("Datapack '" + resource.getSourcePackId()
                            + "' contains CRRRC behaviour data but has no root .crrcmeta file");
                }
                JsonElement json = CrrcMetadata.substitute(JsonParser.parseReader(reader), metadata.environment());
                validateDefinitionJson(json, id);
                BehaviourDefinition definition = BehaviourDefinition.CODEC.parse(JsonOps.INSTANCE, json)
                        .resultOrPartial(message -> CreateRealisticRailroadCrossings.LOGGER.error(
                                "Invalid behaviour {}: {}", id, message))
                        .orElseThrow(() -> new IllegalStateException("Invalid behaviour definition: " + id));
                if (!definition.id().equals(id)) {
                    throw new IllegalArgumentException("Behaviour ID mismatch: resource " + id + " declares " + definition.id());
                }
                validateReferences(definition);
                if (loaded.putIfAbsent(id, definition) != null) {
                    throw new IllegalArgumentException("Duplicate behaviour definition: " + id);
                }
            } catch (Exception exception) {
                throw new IllegalStateException("Could not load behaviour definition " + id, exception);
            }
        });
        definitions = Collections.unmodifiableMap(loaded);
        CreateRealisticRailroadCrossings.LOGGER.info("Loaded {} CRRC behaviour definitions", definitions.size());
    }

    private static void validateReferences(BehaviourDefinition definition) {
        definition.onTick().forEach(statement -> validateStatement(statement, definition.id()));
        definition.onNeighbourChanged().forEach(statement -> validateStatement(statement, definition.id()));
        definition.stateMachines().forEach(machine -> machine.states().forEach(state ->
                state.transitions().forEach(transition -> {
                    if (machine.states().stream().noneMatch(candidate -> candidate.id().equals(transition.target()))) {
                        throw new IllegalArgumentException("Unknown transition target '" + transition.target()
                                + "' in behaviour " + definition.id());
                    }
                    validateCondition(transition.condition(), definition.id());
                    transition.actions().forEach(statement -> validateStatement(statement, definition.id()));
                })));
    }

    private static void validateCondition(com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.Condition condition,
                                          ResourceLocation behaviourId) {
        for (String input : condition.inputReferences()) validateInput(input, behaviourId);
    }

    private static void validateInput(String input, ResourceLocation behaviourId) {
        boolean dynamic = input.startsWith("timer_remaining:") && input.length() > "timer_remaining:".length()
                || input.startsWith("variable:") && input.length() > "variable:".length();
        if (!dynamic && !InputRegistry.contains(input)) {
            throw new IllegalArgumentException("Behaviour " + behaviourId + " references unknown input '" + input + "'");
        }
    }

    private static void validateStatement(Statement statement, ResourceLocation id) {
        if (statement instanceof Statement.Action action) {
            if (!ActionRegistry.contains(action.id())) {
                throw new IllegalArgumentException("Behaviour " + id + " references unregistered action '" + action.id() + "'");
            }
            ActionRegistry.validateParameters(action.id(), action.parameters());
            action.parameters().values().forEach(value -> {
                if (value instanceof com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue.InputReference input) {
                    validateInput(input.id(), id);
                }
            });
        }
        if (statement instanceof Statement.If branch) {
            validateCondition(branch.condition(), id);
            branch.thenStatements().forEach(child -> validateStatement(child, id));
            branch.elseStatements().forEach(child -> validateStatement(child, id));
        }
    }


    private static void validateDefinitionJson(JsonElement json, ResourceLocation id) {
        JsonObject root = object(json, "behaviour " + id);
        keys(root, Set.of("id"), Set.of("on_tick", "on_neighbour_changed", "state_machines"), "behaviour " + id);
        for (String field : List.of("on_tick", "on_neighbour_changed")) {
            if (root.has(field)) validateStatementArray(root.get(field), field + " in " + id);
        }
        if (root.has("state_machines")) {
            JsonArray machines = array(root.get("state_machines"), "state_machines in " + id);
            if (machines.size() > 32) throw new IllegalArgumentException("Too many state machines in " + id);
            for (int i = 0; i < machines.size(); i++) validateMachineJson(machines.get(i), "state_machines[" + i + "]");
        }
    }

    private static void validateMachineJson(JsonElement element, String path) {
        JsonObject machine = object(element, path);
        keys(machine, Set.of("id", "initial_state", "states"), Set.of(), path);
        JsonArray states = array(machine.get("states"), path + ".states");
        if (states.size() == 0 || states.size() > 128) throw new IllegalArgumentException(path + " must declare 1..128 states");
        for (int i = 0; i < states.size(); i++) {
            String statePath = path + ".states[" + i + "]";
            JsonObject state = object(states.get(i), statePath);
            keys(state, Set.of("id"), Set.of("transitions"), statePath);
            if (!state.has("transitions")) continue;
            JsonArray transitions = array(state.get("transitions"), statePath + ".transitions");
            if (transitions.size() > 128) throw new IllegalArgumentException(statePath + " has too many transitions");
            for (int j = 0; j < transitions.size(); j++) {
                String transitionPath = statePath + ".transitions[" + j + "]";
                JsonObject transition = object(transitions.get(j), transitionPath);
                keys(transition, Set.of("target", "condition"), Set.of("actions", "timeout_ticks"), transitionPath);
                validateConditionJson(transition.get("condition"), transitionPath + ".condition");
                if (transition.has("actions")) validateStatementArray(transition.get("actions"), transitionPath + ".actions");
            }
        }
    }

    private static void validateStatementArray(JsonElement element, String path) {
        JsonArray statements = array(element, path);
        if (statements.size() > 512) throw new IllegalArgumentException(path + " exceeds 512 statements");
        for (int i = 0; i < statements.size(); i++) validateStatementJson(statements.get(i), path + "[" + i + "]");
    }

    private static void validateStatementJson(JsonElement element, String path) {
        JsonObject statement = object(element, path);
        String type = string(statement.get("TYPE"), path + ".TYPE");
        if (type.equals("IF")) {
            keys(statement, Set.of("TYPE", "CONDITION", "THEN"), Set.of("ELSE"), path);
            validateConditionJson(statement.get("CONDITION"), path + ".CONDITION");
            validateStatementArray(statement.get("THEN"), path + ".THEN");
            if (statement.has("ELSE")) validateStatementArray(statement.get("ELSE"), path + ".ELSE");
        } else if (type.equals("ACTION")) {
            keys(statement, Set.of("TYPE", "ID"), Set.of("PARAMETERS"), path);
            if (statement.has("PARAMETERS")) {
                JsonObject parameters = object(statement.get("PARAMETERS"), path + ".PARAMETERS");
                for (Map.Entry<String, JsonElement> parameter : parameters.entrySet()) {
                    validateValueJson(parameter.getValue(), path + ".PARAMETERS." + parameter.getKey());
                }
            }
        } else {
            throw new IllegalArgumentException(path + " has unknown statement TYPE '" + type + "'");
        }
    }

    private static void validateConditionJson(JsonElement element, String path) {
        JsonObject condition = object(element, path);
        String type = string(condition.get("TYPE"), path + ".TYPE");
        switch (type) {
            case "AND", "OR", "XOR", "NAND", "NOR", "XNOR" -> {
                keys(condition, Set.of("TYPE", "A", "B"), Set.of(), path);
                validateConditionJson(condition.get("A"), path + ".A");
                validateConditionJson(condition.get("B"), path + ".B");
            }
            case "NOT" -> {
                keys(condition, Set.of("TYPE", "INPUT"), Set.of(), path);
                validateConditionJson(condition.get("INPUT"), path + ".INPUT");
            }
            case "EQUALS", "NOT_EQUALS", "GREATER_THAN", "GREATER_THAN_OR_EQUALS",
                    "LESS_THAN", "LESS_THAN_OR_EQUALS" -> {
                keys(condition, Set.of("TYPE", "LEFT", "RIGHT"), Set.of(), path);
                validateValueJson(condition.get("LEFT"), path + ".LEFT");
                validateValueJson(condition.get("RIGHT"), path + ".RIGHT");
            }
            case "IS_NULL", "IS_NOT_NULL" -> {
                keys(condition, Set.of("TYPE", "VALUE"), Set.of(), path);
                validateValueJson(condition.get("VALUE"), path + ".VALUE");
            }
            default -> throw new IllegalArgumentException(path + " has unknown condition TYPE '" + type + "'");
        }
    }

    private static void validateValueJson(JsonElement element, String path) {
        JsonObject value = object(element, path);
        String type = string(value.get("TYPE"), path + ".TYPE");
        if (type.equals("INPUT")) keys(value, Set.of("TYPE", "ID"), Set.of(), path);
        else if (type.equals("NULL")) keys(value, Set.of("TYPE"), Set.of(), path);
        else if (Set.of("BOOLEAN", "INTEGER", "DECIMAL", "STRING").contains(type)) {
            keys(value, Set.of("TYPE", "VALUE"), Set.of(), path);
        } else throw new IllegalArgumentException(path + " has unknown value TYPE '" + type + "'");
    }

    private static JsonObject object(JsonElement element, String path) {
        if (element == null || !element.isJsonObject()) throw new IllegalArgumentException(path + " must be an object");
        return element.getAsJsonObject();
    }

    private static JsonArray array(JsonElement element, String path) {
        if (element == null || !element.isJsonArray()) throw new IllegalArgumentException(path + " must be an array");
        return element.getAsJsonArray();
    }

    private static String string(JsonElement element, String path) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(path + " must be a string");
        }
        return element.getAsString();
    }

    private static void keys(JsonObject object, Set<String> required, Set<String> optional, String path) {
        for (String key : required) {
            if (!object.has(key)) throw new IllegalArgumentException(path + " is missing required field '" + key + "'");
        }
        for (String key : object.keySet()) {
            if (!required.contains(key) && !optional.contains(key)) {
                throw new IllegalArgumentException(path + " contains unknown field '" + key + "'");
            }
        }
    }

    public static BehaviourDefinition get(ResourceLocation id) { return definitions.get(id); }
    public static Map<ResourceLocation, BehaviourDefinition> all() { return definitions; }
}
