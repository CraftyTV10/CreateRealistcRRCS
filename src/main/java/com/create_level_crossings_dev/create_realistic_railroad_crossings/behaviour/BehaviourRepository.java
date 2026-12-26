package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.CreateRealisticRailroadCrossings;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import java.io.Reader;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Immutable server-lifetime snapshot; intentionally not a datapack reload listener. */
public final class BehaviourRepository {
    private static volatile Map<ResourceLocation, BehaviourDefinition> definitions = Map.of();
    private BehaviourRepository() {}

    public static void load(MinecraftServer server) {
        Map<ResourceLocation, BehaviourDefinition> loaded = new HashMap<>();
        server.getResourceManager().listResources("crrc_behaviours",
                location -> location.getPath().endsWith(".json")).forEach((file, resource) -> {
            String path = file.getPath();
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    file.getNamespace(),
                    path.substring("crrc_behaviours/".length(), path.length() - ".json".length())
            );
            try (Reader reader = resource.openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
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

    public static BehaviourDefinition get(ResourceLocation id) { return definitions.get(id); }
    public static Map<ResourceLocation, BehaviourDefinition> all() { return definitions; }
}
