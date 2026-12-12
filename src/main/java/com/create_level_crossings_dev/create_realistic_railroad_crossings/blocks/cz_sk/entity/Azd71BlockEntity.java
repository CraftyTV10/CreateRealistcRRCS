package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.cz_sk.entity;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.footdablit2310.footlib.api.generic_base.block.entity.FootRotatableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class Azd71BlockEntity extends FootRotatableBlockEntity {

    public Azd71BlockEntity(BlockPos pos, BlockState state) {
        super(CRRCBlockEntities.CzSk.AZD71.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, Azd71BlockEntity blockEntity) {
        if (blockEntity.tickRotation()) {
            blockEntity.setChanged();
        }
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
