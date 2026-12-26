package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;

/** Mutable per-instance state; immutable programs remain in BehaviourRepository. */
public final class BehaviourRuntime {
    private static final String VARIABLES = "BehaviourVariables";
    private final Map<String, Object> variables = new HashMap<>();
    private final Map<String, String> machineStates = new HashMap<>();
    private final Map<String, Long> machineEnteredAt = new HashMap<>();
    private final Map<String, Long> timers = new HashMap<>();
    private ResourceLocation behaviourId;
    private boolean dirty;

    public BehaviourRuntime(ResourceLocation behaviourId) { this.behaviourId = behaviourId; }
    public ResourceLocation behaviourId() { return behaviourId; }
    public void setBehaviourId(ResourceLocation id) { behaviourId = id; dirty = true; }
    public Map<String, Object> variables() { return variables; }
    public boolean consumeDirty() { boolean changed = dirty; dirty = false; return changed; }

    public void startTimer(String id, long duration, long gameTime) {
        if (duration < 0) throw new BehaviourExecutionException("Timer duration cannot be negative");
        timers.put(id, Math.addExact(gameTime, duration));
        dirty = true;
    }
    public void stopTimer(String id) { if (timers.remove(id) != null) dirty = true; }
    public long timerRemaining(String id, long gameTime) {
        Long end = timers.get(id);
        return end == null ? -1L : Math.max(0L, end - gameTime);
    }

    public void executeTick(Level level, BlockPos pos, BlockEntity blockEntity) {
        if (level == null || level.isClientSide || behaviourId == null) return;
        BehaviourDefinition definition = BehaviourRepository.get(behaviourId);
        if (definition == null) return;
        ExecutionContext context = new ExecutionContext(level, pos, blockEntity, this,
                id -> InputRegistry.resolve(id, contextHolder.get()));
        contextHolder.set(context);
        try {
            for (Statement statement : definition.onTick()) statement.execute(context, 1);
            tickMachines(definition, context);
        } finally {
            contextHolder.remove();
        }
    }

    private final ThreadLocal<ExecutionContext> contextHolder = new ThreadLocal<>();

    public void executeNeighbourChanged(Level level, BlockPos pos, BlockEntity blockEntity) {
        if (level == null || level.isClientSide || behaviourId == null) return;
        BehaviourDefinition definition = BehaviourRepository.get(behaviourId);
        if (definition == null) return;
        ExecutionContext context = new ExecutionContext(level, pos, blockEntity, this,
                id -> InputRegistry.resolve(id, contextHolder.get()));
        contextHolder.set(context);
        try {
            for (Statement statement : definition.onNeighbourChanged()) statement.execute(context, 1);
        } finally {
            contextHolder.remove();
        }
    }

    private void tickMachines(BehaviourDefinition definition, ExecutionContext context) {
        long now = context.level().getGameTime();
        for (StateMachineDefinition machine : definition.stateMachines()) {
            String current = machineStates.computeIfAbsent(machine.id(), ignored -> machine.initialState());
            long enteredAt = machineEnteredAt.computeIfAbsent(machine.id(), ignored -> now);
            StateMachineDefinition.StateDefinition state = machine.states().stream()
                    .filter(candidate -> candidate.id().equals(current)).findFirst().orElse(null);
            if (state == null) {
                throw new BehaviourExecutionException("Unknown runtime state '" + current + "' in " + machine.id());
            }
            for (StateMachineDefinition.TransitionDefinition transition : state.transitions()) {
                // A configured timeout is a time-triggered transition. Without one,
                // the condition controls eligibility.
                boolean eligible = transition.timeoutTicks() >= 0
                        ? now - enteredAt >= transition.timeoutTicks()
                        : transition.condition().evaluate(context::resolveInput);
                if (!eligible) continue;
                for (Statement action : transition.actions()) action.execute(context, 1);
                machineStates.put(machine.id(), transition.target());
                machineEnteredAt.put(machine.id(), now);
                dirty = true;
                break;
            }
        }
    }

    public void save(CompoundTag tag) {
        if (behaviourId != null) tag.putString("BehaviourId", behaviourId.toString());
        CompoundTag states = new CompoundTag();
        machineStates.forEach(states::putString);
        tag.put("BehaviourStates", states);
        CompoundTag entered = new CompoundTag();
        machineEnteredAt.forEach(entered::putLong);
        tag.put("BehaviourStateEnteredAt", entered);
        CompoundTag timerTag = new CompoundTag();
        timers.forEach(timerTag::putLong);
        tag.put("BehaviourTimers", timerTag);
        CompoundTag variableTag = new CompoundTag();
        variables.forEach((key, value) -> {
            if (value instanceof Boolean bool) variableTag.putBoolean(key, bool);
            else if (value instanceof Integer number) variableTag.putInt(key, number);
            else if (value instanceof Long number) variableTag.putLong(key, number);
            else if (value instanceof Double number && Double.isFinite(number)) variableTag.putDouble(key, number);
            else if (value instanceof String string) variableTag.putString(key, string);
        });
        tag.put(VARIABLES, variableTag);
    }

    public void load(CompoundTag tag) {
        if (tag.contains("BehaviourId")) behaviourId = ResourceLocation.tryParse(tag.getString("BehaviourId"));
        machineStates.clear();
        if (tag.contains("BehaviourStates", CompoundTag.TAG_COMPOUND)) {
            CompoundTag states = tag.getCompound("BehaviourStates");
            states.getAllKeys().forEach(key -> machineStates.put(key, states.getString(key)));
        }
        machineEnteredAt.clear();
        if (tag.contains("BehaviourStateEnteredAt", CompoundTag.TAG_COMPOUND)) {
            CompoundTag entered = tag.getCompound("BehaviourStateEnteredAt");
            entered.getAllKeys().forEach(key -> machineEnteredAt.put(key, entered.getLong(key)));
        }
        timers.clear();
        if (tag.contains("BehaviourTimers", CompoundTag.TAG_COMPOUND)) {
            CompoundTag savedTimers = tag.getCompound("BehaviourTimers");
            savedTimers.getAllKeys().forEach(key -> timers.put(key, savedTimers.getLong(key)));
        }
        variables.clear();
        if (tag.contains(VARIABLES, CompoundTag.TAG_COMPOUND)) {
            CompoundTag saved = tag.getCompound(VARIABLES);
            saved.getAllKeys().forEach(key -> {
                switch (saved.getTagType(key)) {
                    case CompoundTag.TAG_BYTE -> variables.put(key, saved.getBoolean(key));
                    case CompoundTag.TAG_INT -> variables.put(key, saved.getInt(key));
                    case CompoundTag.TAG_LONG -> variables.put(key, saved.getLong(key));
                    case CompoundTag.TAG_DOUBLE -> variables.put(key, saved.getDouble(key));
                    case CompoundTag.TAG_STRING -> variables.put(key, saved.getString(key));
                    default -> { }
                }
            });
        }
        dirty = false;
    }
}
