package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.entity;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.CzSkBarrierBlock;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.footdablit2310.footlib.api.animation.AnimationAPI;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class CzSkBarrierBlockEntity extends FootAnimatedBlockEntity {

    // The longest supplied animation is 6.20833 seconds (125 game ticks).
    private static final int MIN_ANIMATION_TICKS = 125;
    private static final String OPEN_ANIMATION = "open";
    private static final String CLOSE_ANIMATION = "close";

    private boolean initialized;
    private boolean lastPowered;
    private boolean animatedPowered;
    private int animationCooldown;

    public CzSkBarrierBlockEntity(BlockPos pos, BlockState state) {
        super(CRRCBlockEntities.CzSk.CZ_SK_BARRIER.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, CzSkBarrierBlockEntity blockEntity) {
        if (blockEntity.tickRotation()) {
            blockEntity.setChanged();
        }

        if (!level.isClientSide) {
            blockEntity.tickAnimation(state);
        }
    }

    private void tickAnimation(BlockState state) {
        boolean powered = state.getValue(CzSkBarrierBlock.POWERED);

        if (!initialized) {
            initialized = true;
            lastPowered = powered;
            animatedPowered = false;
            setChanged();
        }

        if (powered != lastPowered) {
            lastPowered = powered;
            setChanged();
        }

        if (animationCooldown > 0) {
            animationCooldown--;
            if (animationCooldown == 0) {
                setChanged();
            }
        }

        if (animationCooldown != 0 || powered == animatedPowered) {
            return;
        }

        String animationName = powered ? CLOSE_ANIMATION : OPEN_ANIMATION;
        boolean animationStarted = AnimationAPI.play(this, animationName);

        // A missing animation resource is valid: the barrier still follows redstone,
        // but has no visual animation.
        animatedPowered = powered;
        if (animationStarted) {
            animationCooldown = MIN_ANIMATION_TICKS;
        }
        setChanged();
    }

    public boolean isFullyRaised() {
        return !getBlockState().getValue(CzSkBarrierBlock.POWERED)
                && !animatedPowered
                && animationCooldown == 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Initialized", initialized);
        tag.putBoolean("LastPowered", lastPowered);
        tag.putBoolean("AnimatedPowered", animatedPowered);
        tag.putInt("AnimationCooldown", animationCooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        initialized = tag.getBoolean("Initialized");
        lastPowered = tag.getBoolean("LastPowered");
        animatedPowered = tag.getBoolean("AnimatedPowered");
        animationCooldown = tag.getInt("AnimationCooldown");
    }
}
