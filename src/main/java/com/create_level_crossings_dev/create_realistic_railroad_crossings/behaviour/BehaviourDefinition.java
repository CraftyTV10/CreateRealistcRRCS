package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.Condition;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Objects;

/** Immutable behaviour program loaded once when a server starts. */
public record BehaviourDefinition(
        ResourceLocation id,
        List<Statement> onTick,
        List<Statement> onNeighbourChanged,
        List<StateMachineDefinition> stateMachines
) {
    public static final Codec<BehaviourDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(BehaviourDefinition::id),
            Statement.CODEC.listOf().optionalFieldOf("on_tick", List.of()).forGetter(BehaviourDefinition::onTick),
            Statement.CODEC.listOf().optionalFieldOf("on_neighbour_changed", List.of()).forGetter(BehaviourDefinition::onNeighbourChanged),
            StateMachineDefinition.CODEC.listOf().optionalFieldOf("state_machines", List.of()).forGetter(BehaviourDefinition::stateMachines)
    ).apply(instance, BehaviourDefinition::new));

    public BehaviourDefinition {
        Objects.requireNonNull(id, "id");
        onTick = List.copyOf(onTick);
        onNeighbourChanged = List.copyOf(onNeighbourChanged);
        stateMachines = List.copyOf(stateMachines);
    }
}
