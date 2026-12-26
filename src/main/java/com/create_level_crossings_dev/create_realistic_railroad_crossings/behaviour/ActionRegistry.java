package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Java-registered, bounded actions. Datapacks can invoke but cannot implement them. */
public final class ActionRegistry {
    @FunctionalInterface public interface Handler {
        void execute(Map<String, ConditionValue> parameters, ExecutionContext context);
    }
    private static final Map<String, Handler> ACTIONS = new ConcurrentHashMap<>();
    private ActionRegistry() {}

    public static void register(String id, Handler handler) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Action ID cannot be blank");
        if (ACTIONS.putIfAbsent(id, handler) != null) throw new IllegalStateException("Duplicate action: " + id);
    }

    public static void execute(String id, Map<String, ConditionValue> parameters, ExecutionContext context) {
        Handler handler = ACTIONS.get(id);
        if (handler == null) throw new BehaviourExecutionException("Unknown behaviour action: " + id);
        try {
            handler.execute(parameters, context);
        } catch (BehaviourExecutionException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new BehaviourExecutionException("Action '" + id + "' failed", exception);
        }
    }

    public static boolean contains(String id) { return ACTIONS.containsKey(id); }
}
