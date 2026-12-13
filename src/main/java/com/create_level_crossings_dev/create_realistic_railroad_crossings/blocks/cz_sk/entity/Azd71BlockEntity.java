package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.entity;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.Azd71Block;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.TripleLightStatus;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlocks;
import com.footdablit2310.footlib.api.generic_base.block.entity.FootRotatableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class Azd71BlockEntity extends FootRotatableBlockEntity {
    private static final long UNINITIALIZED_TIME = Long.MIN_VALUE;
    private static final int RED_CYCLE_TICKS = 20;
    private static final int WHITE_CYCLE_TICKS = 36;
    private static final int TRANSITION_TICKS = 2;

    public static final int RED_OFF = 0xFF690000;
    public static final int RED_DIM = 0xFFB40000;
    public static final int RED_ON = 0xFFFF0000;
    public static final int WHITE_OFF = 0xFF505050;
    public static final int WHITE_DIM = 0xFFB4B4B4;
    public static final int WHITE_ON = 0xFFFFFFFF;
    public static final Map<TripleLightStatus, int[]> LIGHT_TINTS = createLightTints();

    private boolean powerInitialized;
    private boolean redstonePowered;
    private boolean warningActive;
    private long redCycleStartTime = UNINITIALIZED_TIME;
    private long whiteCycleStartTime = UNINITIALIZED_TIME;
    private long transitionStartTime = UNINITIALIZED_TIME;
    private boolean transitionToIdle;
    private boolean transitionWhiteFade;
    private boolean transitionLeftRed;
    private boolean transitionRightRed;

    private static final long UNINITIALIZED_TIME = Long.MIN_VALUE;
    private static final int RED_CYCLE_TICKS = 20;
    private static final int WHITE_CYCLE_TICKS = 36;
    private static final int TRANSITION_TICKS = 2;

    public static final int RED_OFF = 0xFF690000;
    public static final int RED_DIM = 0xFFB40000;
    public static final int RED_ON = 0xFFFF0000;
    public static final int WHITE_OFF = 0xFF505050;
    public static final int WHITE_DIM = 0xFFB4B4B4;
    public static final int WHITE_ON = 0xFFFFFFFF;

    public static final Map<TripleLightStatus, int[]> LIGHT_TINTS = createLightTints();

    private boolean powerInitialized;
    private boolean redstonePowered;
    private boolean warningActive;

    private long redCycleStartTime = UNINITIALIZED_TIME;
    private long whiteCycleStartTime = UNINITIALIZED_TIME;
    private long transitionStartTime = UNINITIALIZED_TIME;

    private boolean transitionToIdle;
    private boolean transitionWhiteFade;
    private boolean transitionLeftRed;
    private boolean transitionRightRed;

    public Azd71BlockEntity(BlockPos pos, BlockState state) {
        super(CRRCBlockEntities.CzSk.AZD71.get(), pos, state);
    }

    private static Map<TripleLightStatus, int[]> createLightTints() {
        Map<TripleLightStatus, int[]> tints = new EnumMap<>(TripleLightStatus.class);
        for (TripleLightStatus status : TripleLightStatus.values()) {
            tints.put(status, new int[]{
                    redTint(status.leftRed()), redTint(status.rightRed()), whiteTint(status.white())
            });
        }
        return Collections.unmodifiableMap(tints);
    }

    private static int redTint(TripleLightStatus.LightLevel level) {
        if (level == TripleLightStatus.LightLevel.ON) return RED_ON;
        if (level == TripleLightStatus.LightLevel.DIM) return RED_DIM;
        return RED_OFF;
    }

    private static int whiteTint(TripleLightStatus.LightLevel level) {
        if (level == TripleLightStatus.LightLevel.ON) return WHITE_ON;
        if (level == TripleLightStatus.LightLevel.DIM) return WHITE_DIM;
        return WHITE_OFF;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, Azd71BlockEntity be) {
        if (be.tickRotation()) be.setChanged();
        if (!level.isClientSide) be.tickSignal(level, pos);
    }

    private void tickSignal(Level level, BlockPos pos) {
        long now = level.getGameTime();
        boolean currentPower = level.hasNeighborSignal(pos);

        if (!powerInitialized) {
            powerInitialized = true;
            redstonePowered = currentPower;
            setChanged();
            if (currentPower) beginWarning(level, pos, now);
        } else if (currentPower != redstonePowered) {
            redstonePowered = currentPower;
            setChanged();
            if (currentPower && !warningActive) beginWarning(level, pos, now);
        }

        if (!redstonePowered && warningActive && areAdjacentBarriersRaised(level, pos)) {
            beginIdle(level, pos, now);
        }

        BlockState state = level.getBlockState(pos);
        boolean hasWhiteLamp = hasWhiteLamp(state);

        if (warningActive && redCycleStartTime == UNINITIALIZED_TIME) {
            redCycleStartTime = now;
            setChanged();
        } else if (!warningActive && whiteCycleStartTime == UNINITIALIZED_TIME) {
            whiteCycleStartTime = now;
            setChanged();
        }

        if (transitionToIdle && now - transitionStartTime >= TRANSITION_TICKS) {
            transitionToIdle = false;
            setChanged();
        }

        TripleLightStatus target = getCurrentStatus(now, hasWhiteLamp);
        if (state.hasProperty(Azd71Block.TRIPLE_LIGHT_STATUS)
                && state.getValue(Azd71Block.TRIPLE_LIGHT_STATUS) != target) {
            level.setBlock(pos, state.setValue(Azd71Block.TRIPLE_LIGHT_STATUS, target), Block.UPDATE_ALL);
        }
    }

    private void beginWarning(Level level, BlockPos pos, long now) {
        BlockState state = level.getBlockState(pos);
        TripleLightStatus current = state.getValue(Azd71Block.TRIPLE_LIGHT_STATUS);
        warningActive = true;
        redCycleStartTime = now;
        transitionStartTime = now;
        transitionToIdle = false;
        transitionWhiteFade = hasWhiteLamp(state)
                && current.white() != TripleLightStatus.LightLevel.OFF;
        transitionLeftRed = false;
        transitionRightRed = false;
        setChanged();
    }

    private void beginIdle(Level level, BlockPos pos, long now) {
        TripleLightStatus current = level.getBlockState(pos).getValue(Azd71Block.TRIPLE_LIGHT_STATUS);
        transitionLeftRed = current.leftRed() != TripleLightStatus.LightLevel.OFF;
        transitionRightRed = current.rightRed() != TripleLightStatus.LightLevel.OFF;
        warningActive = false;
        whiteCycleStartTime = now;
        transitionStartTime = now;
        transitionToIdle = true;
        transitionWhiteFade = false;
        setChanged();
    }

    private TripleLightStatus getCurrentStatus(long now, boolean hasWhiteLamp) {
        TripleLightStatus.LightLevel off = TripleLightStatus.LightLevel.OFF;
        TripleLightStatus.LightLevel dim = TripleLightStatus.LightLevel.DIM;
        TripleLightStatus.LightLevel on = TripleLightStatus.LightLevel.ON;

        if (warningActive) {
            long elapsed = Math.max(0L, now - redCycleStartTime);
            int tick = (int) (elapsed % RED_CYCLE_TICKS);
            boolean firstCycle = elapsed < RED_CYCLE_TICKS;
            TripleLightStatus.LightLevel left;
            TripleLightStatus.LightLevel right;

            if (tick == 0) {
                left = dim;
                right = firstCycle ? off : dim;
            } else if (tick <= 7) {
                left = on;
                right = off;
            } else if (tick <= 9) {
                left = dim;
                right = off;
            } else if (tick == 10) {
                left = off;
                right = dim;
            } else if (tick <= 17) {
                left = off;
                right = on;
            } else {
                left = off;
                right = dim;
            }

            TripleLightStatus.LightLevel white = hasWhiteLamp && transitionWhiteFade
                    && elapsed < TRANSITION_TICKS ? dim : off;
            return TripleLightStatus.of(left, right, white);
        }

        TripleLightStatus.LightLevel white = off;
        if (hasWhiteLamp) {
            long elapsed = Math.max(0L, now - whiteCycleStartTime);
            int tick = (int) (elapsed % WHITE_CYCLE_TICKS);
            if (tick <= 1 || tick >= 16 && tick <= 17) white = dim;
            else if (tick >= 2 && tick <= 15) white = on;
        }

        if (transitionToIdle && now - transitionStartTime < TRANSITION_TICKS) {
            TripleLightStatus.LightLevel left = transitionLeftRed ? dim : off;
            TripleLightStatus.LightLevel right = transitionRightRed ? dim : off;
            return TripleLightStatus.of(left, right, hasWhiteLamp ? dim : off);
        }
        return TripleLightStatus.of(off, off, white);
    }

    private boolean hasWhiteLamp(BlockState state) {
        return state.is(CRRCBlocks.CzSk.AZD71_WHITE_LIGHT.get());
    }

    private static boolean areAdjacentBarriersRaised(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            BlockPos adjacentPos = pos.relative(direction);
            if (!level.getBlockState(adjacentPos).is(CRRCBlocks.CzSk.CZ_SK_BARRIER.get())) continue;
            BlockEntity entity = level.getBlockEntity(adjacentPos);
            if (!(entity instanceof CzSkBarrierBlockEntity barrier) || !barrier.isFullyRaised()) return false;
        }
        return true;
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("PowerInitialized", powerInitialized);
        tag.putBoolean("RedstonePowered", redstonePowered);
        tag.putBoolean("WarningActive", warningActive);
        tag.putLong("RedCycleStartTime", redCycleStartTime);
        tag.putLong("WhiteCycleStartTime", whiteCycleStartTime);
        tag.putLong("TransitionStartTime", transitionStartTime);
        tag.putBoolean("TransitionToIdle", transitionToIdle);
        tag.putBoolean("TransitionWhiteFade", transitionWhiteFade);
        tag.putBoolean("TransitionLeftRed", transitionLeftRed);
        tag.putBoolean("TransitionRightRed", transitionRightRed);
    }

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        powerInitialized = tag.getBoolean("PowerInitialized");
        redstonePowered = tag.getBoolean("RedstonePowered");
        warningActive = tag.getBoolean("WarningActive");
        redCycleStartTime = tag.contains("RedCycleStartTime") ? tag.getLong("RedCycleStartTime") : UNINITIALIZED_TIME;
        whiteCycleStartTime = tag.contains("WhiteCycleStartTime") ? tag.getLong("WhiteCycleStartTime") : UNINITIALIZED_TIME;
        transitionStartTime = tag.contains("TransitionStartTime") ? tag.getLong("TransitionStartTime") : UNINITIALIZED_TIME;
        transitionToIdle = tag.getBoolean("TransitionToIdle");
        transitionWhiteFade = tag.getBoolean("TransitionWhiteFade");
        transitionLeftRed = tag.getBoolean("TransitionLeftRed");
        transitionRightRed = tag.getBoolean("TransitionRightRed");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
