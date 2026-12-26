package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.Condition;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;
import java.util.Objects;

/** Declarative finite-state machine. The first matching transition wins. */
public record StateMachineDefinition(String id, String initialState, List<StateDefinition> states) {
    public static final Codec<StateMachineDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("id").forGetter(StateMachineDefinition::id),
            Codec.STRING.fieldOf("initial_state").forGetter(StateMachineDefinition::initialState),
            StateDefinition.CODEC.listOf().fieldOf("states").forGetter(StateMachineDefinition::states)
    ).apply(instance, StateMachineDefinition::new));

    public StateMachineDefinition {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("State machine ID cannot be blank");
        if (initialState == null || initialState.isBlank()) throw new IllegalArgumentException("Initial state cannot be blank");
        states = List.copyOf(states);
        if (states.stream().noneMatch(state -> state.id().equals(initialState))) {
            throw new IllegalArgumentException("Initial state '" + initialState + "' is not declared in machine '" + id + "'");
        }
        long distinct = states.stream().map(StateDefinition::id).distinct().count();
        if (distinct != states.size()) throw new IllegalArgumentException("Duplicate state ID in machine '" + id + "'");
    }

    public record StateDefinition(String id, List<TransitionDefinition> transitions) {
        public static final Codec<StateDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("id").forGetter(StateDefinition::id),
                TransitionDefinition.CODEC.listOf().optionalFieldOf("transitions", List.of()).forGetter(StateDefinition::transitions)
        ).apply(instance, StateDefinition::new));
        public StateDefinition {
            Objects.requireNonNull(id);
            if (id.isBlank()) throw new IllegalArgumentException("State ID cannot be blank");
            transitions = List.copyOf(transitions);
        }
    }

    /** timeout_ticks is an optional elapsed-time trigger, in game ticks; -1 means absent. */
    public record TransitionDefinition(String target, Condition condition, List<Statement> actions, long timeoutTicks) {
        public static final Codec<TransitionDefinition> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("target").forGetter(TransitionDefinition::target),
                Condition.CODEC.fieldOf("condition").forGetter(TransitionDefinition::condition),
                Statement.CODEC.listOf().optionalFieldOf("actions", List.of()).forGetter(TransitionDefinition::actions),
                Codec.LONG.optionalFieldOf("timeout_ticks", -1L).forGetter(TransitionDefinition::timeoutTicks)
        ).apply(instance, TransitionDefinition::new));
        public TransitionDefinition {
            Objects.requireNonNull(target);
            Objects.requireNonNull(condition);
            actions = List.copyOf(actions);
            if (target.isBlank()) throw new IllegalArgumentException("Transition target cannot be blank");
            if (timeoutTicks < -1) throw new IllegalArgumentException("Transition timeout cannot be negative");
        }
    }
}
