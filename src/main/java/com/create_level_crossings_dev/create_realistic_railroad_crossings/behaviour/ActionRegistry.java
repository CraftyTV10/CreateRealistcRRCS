package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Java-registered, parameter-typed actions. Datapacks can invoke but cannot implement them. */
public final class ActionRegistry {
    @FunctionalInterface public interface Handler {
        void execute(Map<String, ConditionValue> parameters, ExecutionContext context);
    }
    private record RegisteredAction(Map<String, Class<?>> parameterTypes, Handler handler) {}
    private static final Map<String, RegisteredAction> ACTIONS = new ConcurrentHashMap<>();
    private ActionRegistry() {}

    public static void register(String id, Handler handler) {
        register(id, Map.of(), handler);
    }

    /** Every declared parameter is required; undeclared parameters are rejected. */
    public static void register(String id, Map<String, Class<?>> parameterTypes, Handler handler) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Action ID cannot be blank");
        RegisteredAction action = new RegisteredAction(Map.copyOf(parameterTypes), handler);
        if (ACTIONS.putIfAbsent(id, action) != null) throw new IllegalStateException("Duplicate action: " + id);
    }

    public static void validateParameters(String id, Map<String, ConditionValue> parameters) {
        RegisteredAction action = ACTIONS.get(id);
        if (action == null) throw new BehaviourExecutionException("Unknown behaviour action: " + id);
        Set<String> expected = action.parameterTypes().keySet();
        if (!parameters.keySet().equals(expected)) {
            throw new BehaviourExecutionException("Action '" + id + "' requires exactly parameters "
                    + expected + "; received " + parameters.keySet());
        }
        parameters.forEach((name, value) -> {
            Class<?> expectedType = action.parameterTypes().get(name);
            if (value instanceof ConditionValue.InputReference || expectedType == ConditionValue.class) return;
            if (!expectedType.isInstance(value)) {
                throw new BehaviourExecutionException("Action '" + id + "' parameter '" + name
                        + "' requires " + expectedType.getSimpleName() + ", received " + value.type());
            }
        });
    }

    public static void execute(String id, Map<String, ConditionValue> parameters, ExecutionContext context) {
        RegisteredAction action = ACTIONS.get(id);
        if (action == null) throw new BehaviourExecutionException("Unknown behaviour action: " + id);
        validateParameters(id, parameters);
        try {
            action.handler().execute(parameters, context);
        } catch (BehaviourExecutionException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new BehaviourExecutionException("Action '" + id + "' failed", exception);
        }
    }

    public static boolean contains(String id) { return ACTIONS.containsKey(id); }
}
