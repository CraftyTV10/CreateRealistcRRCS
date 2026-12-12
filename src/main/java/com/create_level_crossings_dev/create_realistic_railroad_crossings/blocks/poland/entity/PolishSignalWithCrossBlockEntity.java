package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.poland.entity;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.DualLightStatus;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCSoundEvents;
import com.footdablit2310.footlib.api.generic_base.block.entity.FootRotatableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class PolishSignalWithCrossBlockEntity extends FootRotatableBlockEntity {

	//Tinting
	public static final int LIGHT_OFF = 0xFF690000;
	public static final int LIGHT_DIM = 0xFFB40000;
	public static final int LIGHT_ON = 0xFFFF0000;

	public static final Map<DualLightStatus, int[]> LIGHT_TINTS;

	static {
		Map<DualLightStatus, int[]> tints = new EnumMap<>(DualLightStatus.class);

		tints.put(DualLightStatus.BOTH_OFF, new int[]{LIGHT_OFF, LIGHT_OFF});
		tints.put(DualLightStatus.LEFT_LIGHT_DIM, new int[]{LIGHT_DIM, LIGHT_OFF});
		tints.put(DualLightStatus.LEFT_LIGHT_ON, new int[]{LIGHT_ON, LIGHT_OFF});
		tints.put(DualLightStatus.RIGHT_LIGHT_DIM, new int[]{LIGHT_OFF, LIGHT_DIM});
		tints.put(DualLightStatus.RIGHT_LIGHT_ON, new int[]{LIGHT_OFF, LIGHT_ON});
		tints.put(DualLightStatus.BOTH_DIM, new int[]{LIGHT_DIM, LIGHT_DIM});
		tints.put(DualLightStatus.BOTH_ON, new int[]{LIGHT_ON, LIGHT_ON});

		LIGHT_TINTS = Collections.unmodifiableMap(tints);
	}

	private boolean audioOn = false;

	private static final int CYCLE_LENGTH = 20;

	/**
	 * Starts at 20 so the first powered tick becomes 1.
	 */
	private int tickCounter = CYCLE_LENGTH;

	private boolean powered;

	public PolishSignalWithCrossBlockEntity(
		BlockPos pos,
		BlockState state
	) {
		super(
			CRRCBlockEntities.Polish.POLISH_SIGNAL_WITH_CROSS.get(),
			pos,
			state
		);
	}

	public static void tick(
		Level level,
		BlockPos pos,
		@NotNull BlockState state,
		@NotNull PolishSignalWithCrossBlockEntity be
	) {

        if (be.tickRotation()) {
            be.setChanged();
        }

		if (level == null) {
			return;
		}
		be.updateRedstone();

		DualLightStatus currentStatus =
			state.getValue(CRRCBlockStateProperties.DUAL_LIGHT_STATUS);

		if (!be.isPowered()) {

			be.tickCounter = CYCLE_LENGTH;

			if (currentStatus != DualLightStatus.BOTH_OFF) {

				level.setBlock(
					pos,
					state.setValue(
						CRRCBlockStateProperties.DUAL_LIGHT_STATUS,
						DualLightStatus.BOTH_OFF
					),
					3
				);
			}
			if (be.audioOn) {
				be.audioOn = false;
			}

			return;
		}

		be.tickCounter++;

		if (be.tickCounter > CYCLE_LENGTH) {
			be.tickCounter = 1;
		}

		DualLightStatus targetStatus =
			getTargetStatus(be.tickCounter);

		if (targetStatus != currentStatus) {

			level.setBlock(
				pos,
				state.setValue(
					CRRCBlockStateProperties.DUAL_LIGHT_STATUS,
					targetStatus
				),
				3
			);
		}

		if (!be.isPowered()) {
			be.audioOn = false;
		} else if (be.tickCounter == 1) {
			be.audioOn = true;
		}

		if (be.audioOn && be.tickCounter == 1) {
			level.playSound(
				null,
				pos.above(2),
					CRRCSoundEvents.POLISH_RAIL_CROSSING.get(),
					SoundSource.BLOCKS,
				1.0F,
				1.0F
			);
		}
	}

	private static @NotNull DualLightStatus getTargetStatus(
		int tickCounter
	) {

		// LEFT SIDE
		if (tickCounter <= 10) {

			if (tickCounter == 1 || tickCounter == 9) {
				return DualLightStatus.LEFT_LIGHT_DIM;
			}

			if (tickCounter == 10) {
				return DualLightStatus.BOTH_OFF;
			}

			return DualLightStatus.LEFT_LIGHT_ON;
		}

		// RIGHT SIDE
		if (tickCounter == 11 || tickCounter == 19) {
			return DualLightStatus.RIGHT_LIGHT_DIM;
		}

		if (tickCounter == 20) {
			return DualLightStatus.BOTH_OFF;
		}

		return DualLightStatus.RIGHT_LIGHT_ON;
	}

	public void updateRedstone() {

		assert level != null;

		boolean newPowered =
			level.hasNeighborSignal(worldPosition);

		if (newPowered != powered) {

			powered = newPowered;

			setChanged();
		}
	}

	public boolean isPowered() {
		return powered;
	}

    @Override
	public @NotNull CompoundTag getUpdateTag(HolderLookup.@NotNull Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
	public void handleUpdateTag(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider registries) {
        loadAdditional(tag, registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
