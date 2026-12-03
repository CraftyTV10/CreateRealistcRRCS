package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.PolishGateBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.PolishGateLongBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.footdablit2310.footlib.api.animation.AnimationAPI;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class PolishGateBlockEntity extends FootAnimatedBlockEntity implements GeoBlockEntity {

    private static final int MIN_ANIMATION_TICKS = 100;

    private int animationCooldown = 0;

    private boolean initialized = false;
    private boolean lastPowered;
    private boolean pendingPowered;
    private boolean animatedPowered;

    // GeckoLib playback state is retained exclusively for polish_gate_long.
    private boolean animationRequested = false;
    private boolean requestedOpen = false;

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    private static final RawAnimation OPEN =
            RawAnimation.begin().thenPlay("Otwarcie");

    private static final RawAnimation CLOSE =
            RawAnimation.begin().thenPlay("Zamykanie");

    public PolishGateBlockEntity(BlockPos pos, BlockState state) {
        super(CRRCBlockEntities.Polish.POLISH_GATE.get(), pos, state);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(
                this, "polish_gate_controller", 0, state -> {

            if (animationRequested) {
                animationRequested = false;

                return state.setAndContinue(
                        requestedOpen ? OPEN : CLOSE
                );
            }

            return PlayState.CONTINUE;
        }));
    }

    public static void tick(
            Level level,
            BlockPos pos,
            BlockState state,
            PolishGateBlockEntity blockEntity
    ) {
        if (blockEntity.tickRotation()) {
            blockEntity.setChanged();
        }

        // The short gate uses FootLib's server-authoritative animation playback.
        if (state.getBlock() instanceof PolishGateBlock) {
            if (!level.isClientSide) {
                tickFootLibAnimation(level, state, blockEntity);
            }
            return;
        }

        // The long gate remains on its existing GeckoLib client-side playback.
        if (state.getBlock() instanceof PolishGateLongBlock && level.isClientSide) {
            tickGeckoLibAnimation(state, blockEntity);
        }
    }

    private static void tickFootLibAnimation(
            Level level,
            BlockState state,
            PolishGateBlockEntity blockEntity
    ) {
        boolean powered = state.getValue(BlockStateProperties.POWERED);

        if (!blockEntity.initialized) {
            blockEntity.lastPowered = powered;
            blockEntity.pendingPowered = powered;
            blockEntity.animatedPowered = powered;
            blockEntity.initialized = true;
            return;
        }

        if (powered != blockEntity.lastPowered) {
            blockEntity.lastPowered = powered;
            blockEntity.pendingPowered = powered;
        }

        if (blockEntity.animationCooldown > 0) {
            blockEntity.animationCooldown--;
        }

        if (blockEntity.animationCooldown != 0
                || blockEntity.pendingPowered == blockEntity.animatedPowered) {
            return;
        }

        // POWERED=true closes the gate; POWERED=false opens it.
        String animationName = blockEntity.pendingPowered ? "Zamykanie" : "Otwarcie";

        if (AnimationAPI.play(blockEntity, animationName)) {
            blockEntity.animatedPowered = blockEntity.pendingPowered;
            blockEntity.animationCooldown = MIN_ANIMATION_TICKS;
        }
    }

    private static void tickGeckoLibAnimation(
            BlockState state,
            PolishGateBlockEntity blockEntity
    ) {
        boolean powered = state.getValue(BlockStateProperties.POWERED);

        if (!blockEntity.initialized) {
            blockEntity.lastPowered = powered;
            blockEntity.pendingPowered = powered;
            blockEntity.animatedPowered = powered;
            blockEntity.initialized = true;
            return;
        }

        if (powered != blockEntity.lastPowered) {
            blockEntity.lastPowered = powered;
            blockEntity.pendingPowered = powered;
        }

        if (blockEntity.animationCooldown > 0) {
            blockEntity.animationCooldown--;
        }

        if (blockEntity.animationCooldown == 0
                && blockEntity.pendingPowered != blockEntity.animatedPowered) {
            blockEntity.animatedPowered = blockEntity.pendingPowered;
            blockEntity.requestedOpen = !blockEntity.animatedPowered;
            blockEntity.animationRequested = true;
            blockEntity.animationCooldown = MIN_ANIMATION_TICKS;
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
