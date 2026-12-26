package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.renderer;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCSoundEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.Map;

/** Client-side looping audio for a powered Polish crossing signal. */
final class PolishSignalLoopSound extends AbstractTickableSoundInstance {
    private static final Map<BlockPos, PolishSignalLoopSound> ACTIVE = new HashMap<>();
    private static final String BLOCK_ID = "create_realistic_railroad_crossings:polish_signal_with_cross";
    private final BlockPos position;

    private PolishSignalLoopSound(BlockPos position) {
        super(CRRCSoundEvents.POLISH_RAIL_CROSSING.get(), SoundSource.BLOCKS, RandomSource.create());
        this.position = position.immutable();
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        moveToBlock();
    }

    static void ensurePlaying(BlockPos position, BlockState state) {
        if (!state.hasProperty(BlockStateProperties.POWERED)
                || !state.getValue(BlockStateProperties.POWERED)
                || !BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(BLOCK_ID)) {
            return;
        }
        BlockPos key = position.immutable();
        if (ACTIVE.containsKey(key)) return;
        PolishSignalLoopSound sound = new PolishSignalLoopSound(key);
        ACTIVE.put(key, sound);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    @Override
    public void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !level.hasChunkAt(position)) {
            stopAndForget();
            return;
        }
        BlockState state = level.getBlockState(position);
        if (!state.hasProperty(BlockStateProperties.POWERED)
                || !state.getValue(BlockStateProperties.POWERED)
                || !BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(BLOCK_ID)) {
            stopAndForget();
            return;
        }
        moveToBlock();
    }

    private void moveToBlock() {
        this.x = position.getX() + 0.5D;
        this.y = position.getY() + 0.5D;
        this.z = position.getZ() + 0.5D;
    }

    private void stopAndForget() {
        stop();
        ACTIVE.remove(position, this);
    }
}
