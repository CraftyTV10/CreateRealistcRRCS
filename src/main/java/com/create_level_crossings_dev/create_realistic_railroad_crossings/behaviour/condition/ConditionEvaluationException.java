package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition;

/**
 * Describes why a condition could not be evaluated. Input resolvers should use
 * UNKNOWN_INPUT, UNAVAILABLE, or RESOLUTION_ERROR rather than returning null.
 */
public class ConditionEvaluationException extends RuntimeException {
    public enum Reason {
        UNKNOWN_INPUT,
        UNAVAILABLE,
        RESOLUTION_ERROR,
        TYPE_MISMATCH,
        INVALID_VALUE,
        INVALID_REFERENCE,
        LIMIT_EXCEEDED
    }

    private final Reason reason;

    public ConditionEvaluationException(String message) {
        this(Reason.RESOLUTION_ERROR, message);
    }

    public ConditionEvaluationException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public ConditionEvaluationException(Reason reason, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
