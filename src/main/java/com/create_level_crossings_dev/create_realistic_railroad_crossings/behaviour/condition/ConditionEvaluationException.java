package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition;

/**
 * Raised when a condition cannot be evaluated because an input is invalid,
 * unavailable, or incompatible with the requested comparison.
 */
public class ConditionEvaluationException extends RuntimeException {
    public ConditionEvaluationException(String message) {
        super(message);
    }

    public ConditionEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}
