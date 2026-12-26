package com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.BehaviourBlockEntity;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.BlockPropertyRegistry;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCBlockEntities;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.registry.CRRCItems;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.footdablit2310.footlib.api.generic_base.block.FootRotatableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class BehaviourBlock extends FootRotatableBlock implements EntityBlock {
    private static final ThreadLocal<List<String>> CONSTRUCTION_PROPERTIES = new ThreadLocal<>();
    private final Map<String, String> defaults;
    private final boolean signalSource;
    private final Set<ResourceLocation> signalAbove;

    private BehaviourBlock(Properties properties, Map<String, String> defaults, boolean signalSource,
            String signalAbove, String defaultNamespace) {
        super(properties);
        this.defaults = Map.copyOf(defaults);
        this.signalSource = signalSource;
        this.signalAbove = parseSignalTargets(signalAbove, defaultNamespace);
        registerDefaultState(BlockPropertyRegistry.applyDefaults(stateDefinition.any(), this.defaults));
    }

    public static BehaviourBlock create(Properties properties, List<String> propertyIds, Map<String, String> defaults,
                                        boolean signalSource, String signalAbove, String defaultNamespace) {
        if (CONSTRUCTION_PROPERTIES.get() != null) throw new IllegalStateException("Nested block construction");
        CONSTRUCTION_PROPERTIES.set(List.copyOf(propertyIds));
        try {
            return new BehaviourBlock(properties, defaults, signalSource, signalAbove, defaultNamespace);
        } finally {
            CONSTRUCTION_PROPERTIES.remove();
        }
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        List<String> ids = CONSTRUCTION_PROPERTIES.get();
        if (ids == null) throw new IllegalStateException("BehaviourBlock must be created through BehaviourBlock.create");
        builder.add(ids.stream().map(BlockPropertyRegistry::get).toArray(Property<?>[]::new));
    }

    @Override public @NotNull RenderShape getRenderShape(@NotNull BlockState state) { return RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new BehaviourBlockEntity(pos, state);
    }

    @SuppressWarnings("unchecked")
    @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
            @NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> type) {
        return type == CRRCBlockEntities.BEHAVIOUR
                ? (BlockEntityTicker<T>) (BlockEntityTicker<BehaviourBlockEntity>) BehaviourBlockEntity::tick : null;
    }

    @Override public void setPlacedBy(@NotNull Level level, @NotNull BlockPos pos, @NotNull BlockState state,
            @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack, (short) 0, (short) 0);
    }

    @Override protected void neighborChanged(@NotNull BlockState state, @NotNull Level level,
            @NotNull BlockPos pos, @NotNull Block neighborBlock, @NotNull BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof BehaviourBlockEntity entity) entity.onNeighbourChanged();
    }

    @Override
    public @NotNull ItemInteractionResult useItemOn(@NotNull ItemStack stack, @NotNull BlockState state,
            @NotNull Level level, @NotNull BlockPos pos, @NotNull Player player,
            @NotNull InteractionHand hand, @NotNull BlockHitResult hit) {
        if (!stack.is(CRRCItems.Poland.CROSSBUCK_WRENCH.get())
                || !state.hasProperty(CRRCBlockStateProperties.CROSSBUCK_COUNT)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide) {
            int current = state.getValue(CRRCBlockStateProperties.CROSSBUCK_COUNT);
            int next = current == 1 ? 2 : 1;
            level.setBlock(pos, state.setValue(CRRCBlockStateProperties.CROSSBUCK_COUNT, next), Block.UPDATE_ALL);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static Set<ResourceLocation> parseSignalTargets(String configuredTargets, String defaultNamespace) {
        if (configuredTargets == null || configuredTargets.isBlank()) return Set.of();
        return java.util.Arrays.stream(configuredTargets.split(","))
                .map(String::trim)
                .filter(target -> !target.isEmpty())
                .map(target -> {
                    ResourceLocation id = ResourceLocation.tryParse(
                            target.indexOf(':') >= 0
                                    ? target
                                    : defaultNamespace + ":" + target);
                    if (id == null) throw new IllegalArgumentException("Invalid signal_above block ID: " + target);
                    return id;
                })
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    @Override public boolean isSignalSource(@NotNull BlockState state) {
        return signalSource || super.isSignalSource(state);
    }

    @Override public int getSignal(@NotNull BlockState state, @NotNull BlockGetter level,
            @NotNull BlockPos pos, @NotNull Direction direction) {
        if (!signalSource || direction != Direction.DOWN
                || !state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED)
                || !state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED)) {
            return 0;
        }
        ResourceLocation target = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(
                level.getBlockState(pos.above()).getBlock());
        return target != null && signalAbove.contains(target) ? 15 : 0;
    }
}
