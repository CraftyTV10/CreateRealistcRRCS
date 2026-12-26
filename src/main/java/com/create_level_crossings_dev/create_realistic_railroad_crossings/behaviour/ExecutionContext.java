package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/** One server-side execution scope for a single block entity. */
public final class ExecutionContext {
    private final Level level;
    private final BlockPos position;
    private final BlockEntity blockEntity;
    private final BehaviourRuntime runtime;
    private final Function<String, ConditionValue> inputResolver;

    public ExecutionContext(Level level, BlockPos position, BlockEntity blockEntity,
                            BehaviourRuntime runtime,
                            Function<String, ConditionValue> inputResolver) {
        this.level = Objects.requireNonNull(level);
        this.position = Objects.requireNonNull(position);
        this.blockEntity = Objects.requireNonNull(blockEntity);
        this.runtime = Objects.requireNonNull(runtime);
        this.inputResolver = Objects.requireNonNull(inputResolver);
        if (level.isClientSide) throw new IllegalArgumentException("Behaviour execution is server-only");
    }

    public Level level() { return level; }
    public BlockPos position() { return position; }
    public BlockEntity blockEntity() { return blockEntity; }
    public BlockState blockState() { return blockEntity.getBlockState(); }
    public BehaviourRuntime runtime() { return runtime; }
    public Map<String, Object> variables() { return runtime.variables(); }
    public ConditionValue resolveInput(String id) { return inputResolver.apply(id); }
}
