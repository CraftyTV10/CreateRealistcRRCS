package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.Condition;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ordered, bounded instruction tree. Datapacks select registered actions; they cannot supply code. */
public sealed interface Statement permits Statement.If, Statement.Action {
    int MAX_DEPTH = 32;
    int MAX_NODES = 512;

    Codec<Statement> CODEC = Codec.recursive("crrc_statement", self ->
            Codec.STRING.dispatch("TYPE", Statement::type, type -> switch (type) {
                case "IF" -> RecordCodecBuilder.create(instance -> instance.group(
                        Condition.CODEC.fieldOf("CONDITION").forGetter(value -> ((If) value).condition()),
                        self.listOf().fieldOf("THEN").forGetter(value -> ((If) value).thenStatements()),
                        self.listOf().optionalFieldOf("ELSE", List.of()).forGetter(value -> ((If) value).elseStatements())
                ).apply(instance, If::new));
                case "ACTION" -> RecordCodecBuilder.create(instance -> instance.group(
                        Codec.STRING.fieldOf("ID").forGetter(value -> ((Action) value).id()),
                        Codec.unboundedMap(Codec.STRING, com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue.CODEC)
                                .optionalFieldOf("PARAMETERS", Map.of())
                                .forGetter(value -> ((Action) value).parameters())
                ).apply(instance, Action::new));
                default -> Codec.STRING.flatXmap(
                        ignored -> DataResult.error(() -> "Unknown statement type: " + type),
                        ignored -> DataResult.error(() -> "Unknown statement type: " + type)
                );
            }).flatXmap(Statement::validate, Statement::validate)
    );

    String type();

    default void execute(ExecutionContext context, int depth) {
        if (depth > MAX_DEPTH) throw new BehaviourExecutionException("Statement depth exceeds " + MAX_DEPTH);
        if (this instanceof If branch) {
            boolean result = branch.condition().evaluate(context::resolveInput);
            List<Statement> selected = result ? branch.thenStatements() : branch.elseStatements();
            for (Statement statement : selected) statement.execute(context, depth + 1);
        } else if (this instanceof Action action) {
            Map<String, com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue> resolved = new HashMap<>();
            action.parameters().forEach((key, value) -> resolved.put(key, value.resolve(context::resolveInput)));
            ActionRegistry.execute(action.id(), Map.copyOf(resolved), context);
        }
    }

    private static DataResult<Statement> validate(Statement statement) {
        try {
            int nodes = count(statement, 1);
            return nodes > MAX_NODES
                    ? DataResult.error(() -> "Statement tree exceeds " + MAX_NODES + " nodes")
                    : DataResult.success(statement);
        } catch (IllegalArgumentException exception) {
            return DataResult.error(exception::getMessage);
        }
    }

    private static int count(Statement statement, int depth) {
        if (depth > MAX_DEPTH) throw new IllegalArgumentException("Statement tree exceeds depth " + MAX_DEPTH);
        if (statement instanceof If branch) {
            int count = 1;
            for (Statement child : branch.thenStatements()) count += count(child, depth + 1);
            for (Statement child : branch.elseStatements()) count += count(child, depth + 1);
            return count;
        }
        return 1;
    }

    record If(Condition condition, List<Statement> thenStatements, List<Statement> elseStatements) implements Statement {
        public If {
            thenStatements = List.copyOf(thenStatements);
            elseStatements = List.copyOf(elseStatements);
        }
        @Override public String type() { return "IF"; }
    }

    record Action(String id, Map<String, com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue> parameters) implements Statement {
        public Action {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("Action ID cannot be blank");
            parameters = Map.copyOf(parameters);
        }
        @Override public String type() { return "ACTION"; }
    }
}
