package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Objects;

/**
 * A typed literal or an explicit reference to a runtime input.
 *
 * <p>Input references are deliberately not interchangeable with strings. They are
 * resolved only when a condition is evaluated.</p>
 */
public sealed interface ConditionValue permits
        ConditionValue.BooleanValue,
        ConditionValue.IntegerValue,
        ConditionValue.DecimalValue,
        ConditionValue.StringValue,
        ConditionValue.NullValue,
        ConditionValue.InputReference {

    Codec<ConditionValue> CODEC = Codec.STRING.dispatch(
            "TYPE",
            ConditionValue::type,
            ConditionValue::codecForType
    );

    Codec<Double> FINITE_DOUBLE = Codec.DOUBLE.flatXmap(
            value -> Double.isFinite(value)
                    ? DataResult.success(value)
                    : DataResult.error(() -> "Decimal condition values must be finite"),
            value -> Double.isFinite(value)
                    ? DataResult.success(value)
                    : DataResult.error(() -> "Decimal condition values must be finite")
    );

    String type();

    private static Codec<? extends ConditionValue> codecForType(String type) {
        return switch (type) {
            case "BOOLEAN" -> RecordCodecBuilder.create(instance -> instance.group(
                    Codec.BOOL.fieldOf("VALUE").forGetter(value -> ((BooleanValue) value).value())
            ).apply(instance, BooleanValue::new));
            case "INTEGER" -> RecordCodecBuilder.create(instance -> instance.group(
                    Codec.LONG.fieldOf("VALUE").forGetter(value -> ((IntegerValue) value).value())
            ).apply(instance, IntegerValue::new));
            case "DECIMAL" -> RecordCodecBuilder.create(instance -> instance.group(
                    FINITE_DOUBLE.fieldOf("VALUE").forGetter(value -> ((DecimalValue) value).value())
            ).apply(instance, DecimalValue::new));
            case "STRING" -> RecordCodecBuilder.create(instance -> instance.group(
                    Codec.STRING.fieldOf("VALUE").forGetter(value -> ((StringValue) value).value())
            ).apply(instance, StringValue::new));
            case "NULL" -> Codec.unit(NullValue.INSTANCE);
            case "INPUT" -> RecordCodecBuilder.create(instance -> instance.group(
                    Codec.STRING.fieldOf("ID").forGetter(value -> ((InputReference) value).id())
            ).apply(instance, InputReference::new));
            default -> Codec.STRING.flatXmap(
                    ignored -> DataResult.<ConditionValue>error(() -> "Unknown condition value type: " + type),
                    ignored -> DataResult.error(() -> "Unknown condition value type: " + type)
            );
        };
    }

    default ConditionValue resolve(InputResolver resolver) {
        Objects.requireNonNull(resolver, "resolver");
        if (!(this instanceof InputReference input)) {
            return this;
        }

        ConditionValue resolved = resolver.resolve(input.id());
        if (resolved == null) {
            throw new ConditionEvaluationException(
                    ConditionEvaluationException.Reason.INVALID_VALUE,
                    "Input '" + input.id() + "' resolved to Java null; use NullValue.INSTANCE for explicit null"
            );
        }
        if (resolved instanceof InputReference) {
            throw new ConditionEvaluationException(
                    ConditionEvaluationException.Reason.INVALID_REFERENCE,
                    "Input '" + input.id() + "' resolved to another input reference"
            );
        }
        return resolved;
    }

    record BooleanValue(boolean value) implements ConditionValue {
        @Override
        public String type() {
            return "BOOLEAN";
        }
    }

    record IntegerValue(long value) implements ConditionValue {
        @Override
        public String type() {
            return "INTEGER";
        }
    }

    record DecimalValue(double value) implements ConditionValue {
        public DecimalValue {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Decimal condition values must be finite");
            }
        }

        @Override
        public String type() {
            return "DECIMAL";
        }
    }

    record StringValue(String value) implements ConditionValue {
        public StringValue {
            Objects.requireNonNull(value, "value");
        }

        @Override
        public String type() {
            return "STRING";
        }
    }

    enum NullValue implements ConditionValue {
        INSTANCE;

        @Override
        public String type() {
            return "NULL";
        }
    }

    record InputReference(String id) implements ConditionValue {
        public InputReference {
            Objects.requireNonNull(id, "id");
            if (id.isBlank()) {
                throw new IllegalArgumentException("Input identifier cannot be blank");
            }
        }

        @Override
        public String type() {
            return "INPUT";
        }
    }

    @FunctionalInterface
    interface InputResolver {
        /**
         * Resolve an identifier to a typed value. Return NullValue.INSTANCE for an
         * explicit null; throw ConditionEvaluationException with UNKNOWN_INPUT,
         * UNAVAILABLE, or RESOLUTION_ERROR when resolution fails.
         */
        ConditionValue resolve(String id);
    }
}
