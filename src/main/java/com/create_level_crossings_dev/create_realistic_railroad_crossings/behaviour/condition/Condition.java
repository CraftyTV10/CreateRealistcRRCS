package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Immutable, recursive Boolean expression tree for datapack-defined behaviours.
 *
 * <p>The discriminator-based JSON representation uses a TYPE field. Every gate
 * has a fixed shape, so an incorrectly sized gate cannot be decoded.</p>
 */
public sealed interface Condition permits
        Condition.And,
        Condition.Or,
        Condition.Not,
        Condition.Xor,
        Condition.Nand,
        Condition.Nor,
        Condition.Xnor,
        Condition.Equals,
        Condition.NotEquals,
        Condition.GreaterThan,
        Condition.GreaterThanOrEquals,
        Condition.LessThan,
        Condition.LessThanOrEquals,
        Condition.IsNull,
        Condition.IsNotNull {

    int MAX_DEPTH = 32;
    int MAX_NODES = 256;

    Codec<Condition> CODEC = Codec.recursive(
            "crrc_condition",
            self -> createCodec(self).flatXmap(Condition::validateLimits, Condition::validateLimits)
    );

    String type();

    List<Condition> children();

    default List<String> inputReferences() {
        List<String> references = new ArrayList<>();
        for (Condition child : children()) references.addAll(child.inputReferences());
        if (this instanceof Equals value) {
            collectInput(value.left(), references); collectInput(value.right(), references);
        } else if (this instanceof NotEquals value) {
            collectInput(value.left(), references); collectInput(value.right(), references);
        } else if (this instanceof GreaterThan value) {
            collectInput(value.left(), references); collectInput(value.right(), references);
        } else if (this instanceof GreaterThanOrEquals value) {
            collectInput(value.left(), references); collectInput(value.right(), references);
        } else if (this instanceof LessThan value) {
            collectInput(value.left(), references); collectInput(value.right(), references);
        } else if (this instanceof LessThanOrEquals value) {
            collectInput(value.left(), references); collectInput(value.right(), references);
        } else if (this instanceof IsNull value) {
            collectInput(value.value(), references);
        } else if (this instanceof IsNotNull value) {
            collectInput(value.value(), references);
        }
        return List.copyOf(references);
    }

    private static void collectInput(ConditionValue value, List<String> references) {
        if (value instanceof ConditionValue.InputReference input) references.add(input.id());
    }

    boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth);

    default boolean evaluate(ConditionValue.InputResolver resolver) {
        Objects.requireNonNull(resolver, "resolver");
        return evaluateInternal(resolver, 1);
    }

    private static Codec<Condition> createCodec(Codec<Condition> self) {
        return Codec.STRING.<Condition>partialDispatch(
                "TYPE",
                condition -> DataResult.success(condition.type()),
                type -> switch (type) {
                    case "AND" -> DataResult.success(binaryGateCodec(self, And::new, And::a, And::b));
                    case "OR" -> DataResult.success(binaryGateCodec(self, Or::new, Or::a, Or::b));
                    case "XOR" -> DataResult.success(binaryGateCodec(self, Xor::new, Xor::a, Xor::b));
                    case "NAND" -> DataResult.success(binaryGateCodec(self, Nand::new, Nand::a, Nand::b));
                    case "NOR" -> DataResult.success(binaryGateCodec(self, Nor::new, Nor::a, Nor::b));
                    case "XNOR" -> DataResult.success(binaryGateCodec(self, Xnor::new, Xnor::a, Xnor::b));
                    case "NOT" -> DataResult.success(unaryGateCodec(self, Not::new, Not::input));
                    case "EQUALS" -> DataResult.success(binaryValueCodec(Equals::new, Equals::left, Equals::right));
                    case "NOT_EQUALS" -> DataResult.success(binaryValueCodec(NotEquals::new, NotEquals::left, NotEquals::right));
                    case "GREATER_THAN" -> DataResult.success(binaryValueCodec(GreaterThan::new, GreaterThan::left, GreaterThan::right));
                    case "GREATER_THAN_OR_EQUALS" -> DataResult.success(binaryValueCodec(
                            GreaterThanOrEquals::new,
                            GreaterThanOrEquals::left,
                            GreaterThanOrEquals::right
                    ));
                    case "LESS_THAN" -> DataResult.success(binaryValueCodec(LessThan::new, LessThan::left, LessThan::right));
                    case "LESS_THAN_OR_EQUALS" -> DataResult.success(binaryValueCodec(
                            LessThanOrEquals::new,
                            LessThanOrEquals::left,
                            LessThanOrEquals::right
                    ));
                    case "IS_NULL" -> DataResult.success(unaryValueCodec(IsNull::new, IsNull::value));
                    case "IS_NOT_NULL" -> DataResult.success(unaryValueCodec(IsNotNull::new, IsNotNull::value));
                    default -> DataResult.error(() -> "Unknown condition type: " + type);
                }
        );
    }

    private static <T extends Condition> MapCodec<T> binaryGateCodec(
            Codec<Condition> child,
            BiFunction<Condition, Condition, T> factory,
            Function<T, Condition> aGetter,
            Function<T, Condition> bGetter
    ) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                child.fieldOf("A").forGetter(aGetter),
                child.fieldOf("B").forGetter(bGetter)
        ).apply(instance, factory));
    }

    private static <T extends Condition> MapCodec<T> unaryGateCodec(
            Codec<Condition> child,
            Function<Condition, T> factory,
            Function<T, Condition> inputGetter
    ) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                child.fieldOf("INPUT").forGetter(inputGetter)
        ).apply(instance, factory));
    }

    private static <T extends Condition> MapCodec<T> binaryValueCodec(
            BiFunction<ConditionValue, ConditionValue, T> factory,
            Function<T, ConditionValue> leftGetter,
            Function<T, ConditionValue> rightGetter
    ) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                ConditionValue.CODEC.fieldOf("LEFT").forGetter(leftGetter),
                ConditionValue.CODEC.fieldOf("RIGHT").forGetter(rightGetter)
        ).apply(instance, factory));
    }

    private static <T extends Condition> MapCodec<T> unaryValueCodec(
            Function<ConditionValue, T> factory,
            Function<T, ConditionValue> valueGetter
    ) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                ConditionValue.CODEC.fieldOf("VALUE").forGetter(valueGetter)
        ).apply(instance, factory));
    }

    private static DataResult<Condition> validateLimits(Condition condition) {
        try {
            int nodes = countNodes(condition, 1);
            if (nodes > MAX_NODES) {
                return DataResult.error(() -> "Condition exceeds maximum node count of " + MAX_NODES);
            }
            return DataResult.success(condition);
        } catch (ConditionEvaluationException exception) {
            return DataResult.error(exception::getMessage);
        }
    }

    private static int countNodes(Condition condition, int depth) {
        if (depth > MAX_DEPTH) {
            throw new ConditionEvaluationException(
                    ConditionEvaluationException.Reason.LIMIT_EXCEEDED,
                    "Condition exceeds maximum depth of " + MAX_DEPTH
            );
        }

        int count = 1;
        for (Condition child : condition.children()) {
            count += countNodes(child, depth + 1);
            if (count > MAX_NODES) {
                return count;
            }
        }
        return count;
    }

    private static void checkDepth(int depth) {
        if (depth > MAX_DEPTH) {
            throw new ConditionEvaluationException(
                    ConditionEvaluationException.Reason.LIMIT_EXCEEDED,
                    "Condition evaluation exceeded maximum depth of " + MAX_DEPTH
            );
        }
    }

    private static ConditionValue resolve(
            ConditionValue value,
            ConditionValue.InputResolver resolver
    ) {
        return value.resolve(resolver);
    }

    private static boolean equalValues(ConditionValue left, ConditionValue right) {
        if (isNumeric(left) && isNumeric(right)) {
            return asDecimal(left).compareTo(asDecimal(right)) == 0;
        }
        if (left instanceof ConditionValue.NullValue || right instanceof ConditionValue.NullValue) {
            return left == right;
        }
        if (left.getClass() != right.getClass()) {
            throw new ConditionEvaluationException(
                    ConditionEvaluationException.Reason.TYPE_MISMATCH,
                    "Cannot compare values of different types: " + left.type() + " and " + right.type()
            );
        }
        return left.equals(right);
    }

    private static int compareValues(ConditionValue left, ConditionValue right) {
        if (isNumeric(left) && isNumeric(right)) {
            return asDecimal(left).compareTo(asDecimal(right));
        }
        if (left instanceof ConditionValue.StringValue leftString
                && right instanceof ConditionValue.StringValue rightString) {
            return leftString.value().compareTo(rightString.value());
        }
        throw new ConditionEvaluationException(
                ConditionEvaluationException.Reason.TYPE_MISMATCH,
                "Ordered comparison requires two numeric values or two strings; got "
                        + left.type() + " and " + right.type()
        );
    }

    private static boolean isNumeric(ConditionValue value) {
        return value instanceof ConditionValue.IntegerValue || value instanceof ConditionValue.DecimalValue;
    }

    private static BigDecimal asDecimal(ConditionValue value) {
        if (value instanceof ConditionValue.IntegerValue integer) {
            return BigDecimal.valueOf(integer.value());
        }
        return BigDecimal.valueOf(((ConditionValue.DecimalValue) value).value());
    }

    record And(Condition a, Condition b) implements Condition {
        public And { Objects.requireNonNull(a); Objects.requireNonNull(b); }
        public String type() { return "AND"; }
        public List<Condition> children() { return List.of(a, b); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return a.evaluateInternal(resolver, depth + 1) && b.evaluateInternal(resolver, depth + 1);
        }
    }

    record Or(Condition a, Condition b) implements Condition {
        public Or { Objects.requireNonNull(a); Objects.requireNonNull(b); }
        public String type() { return "OR"; }
        public List<Condition> children() { return List.of(a, b); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return a.evaluateInternal(resolver, depth + 1) || b.evaluateInternal(resolver, depth + 1);
        }
    }

    record Not(Condition input) implements Condition {
        public Not { Objects.requireNonNull(input); }
        public String type() { return "NOT"; }
        public List<Condition> children() { return List.of(input); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return !input.evaluateInternal(resolver, depth + 1);
        }
    }

    record Xor(Condition a, Condition b) implements Condition {
        public Xor { Objects.requireNonNull(a); Objects.requireNonNull(b); }
        public String type() { return "XOR"; }
        public List<Condition> children() { return List.of(a, b); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return a.evaluateInternal(resolver, depth + 1) != b.evaluateInternal(resolver, depth + 1);
        }
    }

    record Nand(Condition a, Condition b) implements Condition {
        public Nand { Objects.requireNonNull(a); Objects.requireNonNull(b); }
        public String type() { return "NAND"; }
        public List<Condition> children() { return List.of(a, b); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return !(a.evaluateInternal(resolver, depth + 1) && b.evaluateInternal(resolver, depth + 1));
        }
    }

    record Nor(Condition a, Condition b) implements Condition {
        public Nor { Objects.requireNonNull(a); Objects.requireNonNull(b); }
        public String type() { return "NOR"; }
        public List<Condition> children() { return List.of(a, b); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return !(a.evaluateInternal(resolver, depth + 1) || b.evaluateInternal(resolver, depth + 1));
        }
    }

    record Xnor(Condition a, Condition b) implements Condition {
        public Xnor { Objects.requireNonNull(a); Objects.requireNonNull(b); }
        public String type() { return "XNOR"; }
        public List<Condition> children() { return List.of(a, b); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return a.evaluateInternal(resolver, depth + 1) == b.evaluateInternal(resolver, depth + 1);
        }
    }

    record Equals(ConditionValue left, ConditionValue right) implements Condition {
        public Equals { Objects.requireNonNull(left); Objects.requireNonNull(right); }
        public String type() { return "EQUALS"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return equalValues(resolve(left, resolver), resolve(right, resolver));
        }
    }

    record NotEquals(ConditionValue left, ConditionValue right) implements Condition {
        public NotEquals { Objects.requireNonNull(left); Objects.requireNonNull(right); }
        public String type() { return "NOT_EQUALS"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return !equalValues(resolve(left, resolver), resolve(right, resolver));
        }
    }

    record GreaterThan(ConditionValue left, ConditionValue right) implements Condition {
        public GreaterThan { Objects.requireNonNull(left); Objects.requireNonNull(right); }
        public String type() { return "GREATER_THAN"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return compareValues(resolve(left, resolver), resolve(right, resolver)) > 0;
        }
    }

    record GreaterThanOrEquals(ConditionValue left, ConditionValue right) implements Condition {
        public GreaterThanOrEquals { Objects.requireNonNull(left); Objects.requireNonNull(right); }
        public String type() { return "GREATER_THAN_OR_EQUALS"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return compareValues(resolve(left, resolver), resolve(right, resolver)) >= 0;
        }
    }

    record LessThan(ConditionValue left, ConditionValue right) implements Condition {
        public LessThan { Objects.requireNonNull(left); Objects.requireNonNull(right); }
        public String type() { return "LESS_THAN"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return compareValues(resolve(left, resolver), resolve(right, resolver)) < 0;
        }
    }

    record LessThanOrEquals(ConditionValue left, ConditionValue right) implements Condition {
        public LessThanOrEquals { Objects.requireNonNull(left); Objects.requireNonNull(right); }
        public String type() { return "LESS_THAN_OR_EQUALS"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return compareValues(resolve(left, resolver), resolve(right, resolver)) <= 0;
        }
    }

    record IsNull(ConditionValue value) implements Condition {
        public IsNull { Objects.requireNonNull(value); }
        public String type() { return "IS_NULL"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return resolve(value, resolver) instanceof ConditionValue.NullValue;
        }
    }

    record IsNotNull(ConditionValue value) implements Condition {
        public IsNotNull { Objects.requireNonNull(value); }
        public String type() { return "IS_NOT_NULL"; }
        public List<Condition> children() { return List.of(); }
        public boolean evaluateInternal(ConditionValue.InputResolver resolver, int depth) {
            checkDepth(depth);
            return !(resolve(value, resolver) instanceof ConditionValue.NullValue);
        }
    }
}
