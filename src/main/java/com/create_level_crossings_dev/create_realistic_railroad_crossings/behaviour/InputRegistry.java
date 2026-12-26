package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionEvaluationException;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Java-owned input providers. Definitions may reference IDs, never Java code. */
public final class InputRegistry {
    @FunctionalInterface public interface Resolver { ConditionValue resolve(ExecutionContext context); }
    private static final Map<String, Resolver> INPUTS = new ConcurrentHashMap<>();
    private InputRegistry() {}

    public static void register(String id, Resolver resolver) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Input ID cannot be blank");
        if (INPUTS.putIfAbsent(id, resolver) != null) throw new IllegalStateException("Duplicate input: " + id);
    }

    public static ConditionValue resolve(String id, ExecutionContext context) {
        if (context == null) throw new ConditionEvaluationException(
                ConditionEvaluationException.Reason.RESOLUTION_ERROR, "Input resolution has no execution context");
        if (id.startsWith("timer_remaining:")) {
            return new ConditionValue.IntegerValue(context.runtime().timerRemaining(
                    id.substring("timer_remaining:".length()), context.level().getGameTime()));
        }
        if (id.startsWith("variable:")) {
            Object value = context.variables().get(id.substring("variable:".length()));
            if (value instanceof Boolean bool) return new ConditionValue.BooleanValue(bool);
            if (value instanceof Integer number) return new ConditionValue.IntegerValue(number);
            if (value instanceof Long number) return new ConditionValue.IntegerValue(number);
            if (value instanceof Double number) return new ConditionValue.DecimalValue(number);
            if (value instanceof String string) return new ConditionValue.StringValue(string);
            if (value == null) return ConditionValue.NullValue.INSTANCE;
            throw new ConditionEvaluationException(ConditionEvaluationException.Reason.INVALID_VALUE,
                    "Variable is not a supported primitive: " + id);
        }
        Resolver resolver = INPUTS.get(id);
        if (resolver == null) throw new ConditionEvaluationException(
                ConditionEvaluationException.Reason.UNKNOWN_INPUT, "Unknown behaviour input: " + id);
        try {
            ConditionValue value = resolver.resolve(context);
            if (value == null) throw new ConditionEvaluationException(
                    ConditionEvaluationException.Reason.INVALID_VALUE, "Input returned Java null: " + id);
            return value;
        } catch (ConditionEvaluationException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new ConditionEvaluationException(
                    ConditionEvaluationException.Reason.RESOLUTION_ERROR,
                    "Input resolver failed: " + id + " (" + exception.getMessage() + ")");
        }
    }

    public static boolean contains(String id) { return INPUTS.containsKey(id); }
}
