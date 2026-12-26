package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.CRRCBlockStateProperties;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.LightLevel;
import com.create_level_crossings_dev.create_realistic_railroad_crossings.blocks.state_properties.TripleLightStatus;
import com.footdablit2310.footlib.api.animation.AnimationAPI;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Map;

public final class BuiltinBehaviourRegistry {
    private static boolean registered;
    private BuiltinBehaviourRegistry() {}

    public static synchronized void register() {
        if (registered) return;
        registered = true;

        InputRegistry.register("redstone_power", context ->
                new ConditionValue.IntegerValue(context.level().getBestNeighborSignal(context.position())));
        InputRegistry.register("game_time", context ->
                new ConditionValue.IntegerValue(context.level().getGameTime()));
        InputRegistry.register("block_id", context ->
                new ConditionValue.StringValue(BuiltInRegistries.BLOCK.getKey(context.blockState().getBlock()).toString()));
        InputRegistry.register("is_powered", context ->
                new ConditionValue.BooleanValue(context.level().hasNeighborSignal(context.position())));
        InputRegistry.register("block_below_id", context ->
                new ConditionValue.StringValue(BuiltInRegistries.BLOCK.getKey(context.level().getBlockState(context.position().below()).getBlock()).toString()));
        InputRegistry.register("block_above_id", context ->
                new ConditionValue.StringValue(BuiltInRegistries.BLOCK.getKey(context.level().getBlockState(context.position().above()).getBlock()).toString()));
        InputRegistry.register("adjacent_barriers_raised", context -> {
            ResourceLocation barrierId = ResourceLocation.fromNamespaceAndPath(
                    "create_realistic_railroad_crossings", "cz_sk_barrier");
            for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.values()) {
                net.minecraft.core.BlockPos neighbour = context.position().relative(direction);
                if (!context.level().hasChunkAt(neighbour)) return new ConditionValue.BooleanValue(false);
                var state = context.level().getBlockState(neighbour);
                if (BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(barrierId)
                        && state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED)) {
                    return new ConditionValue.BooleanValue(false);
                }
            }
            return new ConditionValue.BooleanValue(true);
        });

        ActionRegistry.register("set_boolean_property", Map.of("property", ConditionValue.StringValue.class, "value", ConditionValue.BooleanValue.class), (parameters, context) -> {
            ConditionValue nameValue = parameters.get("property");
            ConditionValue value = parameters.get("value");
            if (!(nameValue instanceof ConditionValue.StringValue name)
                    || !(value instanceof ConditionValue.BooleanValue bool)) {
                throw new BehaviourExecutionException("set_boolean_property requires string 'property' and boolean 'value'");
            }
            Property<?> property = context.blockState().getBlock().getStateDefinition().getProperty(name.value());
            if (!(property instanceof BooleanProperty booleanProperty)) {
                throw new BehaviourExecutionException("Unknown boolean block property: " + name.value());
            }
            var next = context.blockState().setValue(booleanProperty, bool.value());
            if (next != context.blockState()) {
                context.level().setBlock(context.position(), next, 3);
                context.blockEntity().setChanged();
            }
        });

        ActionRegistry.register("set_enum_property", Map.of("property", ConditionValue.StringValue.class, "value", ConditionValue.StringValue.class), (parameters, context) -> {
            ConditionValue nameValue = parameters.get("property");
            ConditionValue value = parameters.get("value");
            if (!(nameValue instanceof ConditionValue.StringValue name)
                    || !(value instanceof ConditionValue.StringValue serialized)) {
                throw new BehaviourExecutionException("set_enum_property requires string 'property' and string 'value'");
            }
            Property<?> property = context.blockState().getBlock().getStateDefinition().getProperty(name.value());
            if (property == null) throw new BehaviourExecutionException("Unknown block property: " + name.value());
            setEnumProperty(context, property, serialized.value());
        });

        ActionRegistry.register("set_light_component", Map.of("component", ConditionValue.StringValue.class, "level", ConditionValue.StringValue.class), (parameters, context) -> {
            ConditionValue componentValue = parameters.get("component");
            ConditionValue levelValue = parameters.get("level");
            if (!(componentValue instanceof ConditionValue.StringValue component)
                    || !(levelValue instanceof ConditionValue.StringValue level)) {
                throw new BehaviourExecutionException("set_light_component requires string 'component' and 'level'");
            }
            LightLevel light;
            try { light = LightLevel.valueOf(level.value().toUpperCase(java.util.Locale.ROOT)); }
            catch (IllegalArgumentException exception) { throw new BehaviourExecutionException("Unknown light level: " + level.value()); }
            String key = component.value();
            if (!key.equals("left_red") && !key.equals("right_red") && !key.equals("white")) {
                throw new BehaviourExecutionException("Unknown light component: " + key);
            }
            LightLevel left = variableLight(context, "left_red");
            LightLevel right = variableLight(context, "right_red");
            LightLevel white = variableLight(context, "white");
            if (key.equals("left_red")) left = light;
            else if (key.equals("right_red")) right = light;
            else white = light;
            context.variables().put("light_left_red", left.name());
            context.variables().put("light_right_red", right.name());
            context.variables().put("light_white", white.name());
            // The model's enum has combined red+white DIM variants, but no combined ON variants.
            LightLevel renderedWhite = white == LightLevel.ON && (left != LightLevel.OFF || right != LightLevel.OFF)
                    ? LightLevel.DIM : white;
            TripleLightStatus status;
            try {
                status = TripleLightStatus.of(left, right, renderedWhite);
            } catch (IllegalArgumentException exception) {
                throw new BehaviourExecutionException("Unsupported red/white light combination", exception);
            }
            var next = context.blockState().setValue(CRRCBlockStateProperties.TRIPLE_LIGHT_STATUS, status);
            if (next != context.blockState()) context.level().setBlock(context.position(), next, 3);
            context.blockEntity().setChanged();
        });

        ActionRegistry.register("set_block_state", Map.of("block", ConditionValue.StringValue.class), (parameters, context) -> {
            ConditionValue blockValue = parameters.get("block");
            if (!(blockValue instanceof ConditionValue.StringValue id)) {
                throw new BehaviourExecutionException("set_block_state requires string 'block'");
            }
            ResourceLocation location = ResourceLocation.tryParse(id.value());
            if (location == null) throw new BehaviourExecutionException("Invalid block ID: " + id.value());
            var block = BuiltInRegistries.BLOCK.getOptional(location)
                    .orElseThrow(() -> new BehaviourExecutionException("Unknown block: " + id.value()));
            context.level().setBlock(context.position(), block.defaultBlockState(), 3);
        });

        ActionRegistry.register("set_variable", Map.of("key", ConditionValue.StringValue.class, "value", ConditionValue.class), (parameters, context) -> {
            ConditionValue keyValue = parameters.get("key");
            ConditionValue value = parameters.get("value");
            if (!(keyValue instanceof ConditionValue.StringValue key) || value == null) {
                throw new BehaviourExecutionException("set_variable requires string 'key' and typed 'value'");
            }
            Object stored;
            if (value instanceof ConditionValue.BooleanValue bool) stored = bool.value();
            else if (value instanceof ConditionValue.IntegerValue number) stored = number.value();
            else if (value instanceof ConditionValue.DecimalValue number) stored = number.value();
            else if (value instanceof ConditionValue.StringValue string) stored = string.value();
            else if (value instanceof ConditionValue.NullValue) stored = null;
            else throw new BehaviourExecutionException("Input references cannot be stored as variables");
            if (stored == null) context.variables().remove(key.value());
            else context.variables().put(key.value(), stored);
            context.blockEntity().setChanged();
        });

        ActionRegistry.register("start_timer", Map.of("id", ConditionValue.StringValue.class, "ticks", ConditionValue.IntegerValue.class), (parameters, context) -> {
            ConditionValue idValue = parameters.get("id");
            ConditionValue ticksValue = parameters.get("ticks");
            if (!(idValue instanceof ConditionValue.StringValue id)
                    || !(ticksValue instanceof ConditionValue.IntegerValue ticks)) {
                throw new BehaviourExecutionException("start_timer requires string 'id' and integer 'ticks'");
            }
            context.runtime().startTimer(id.value(), ticks.value(), context.level().getGameTime());
            context.blockEntity().setChanged();
        });
        ActionRegistry.register("stop_timer", Map.of("id", ConditionValue.StringValue.class), (parameters, context) -> {
            ConditionValue idValue = parameters.get("id");
            if (!(idValue instanceof ConditionValue.StringValue id)) {
                throw new BehaviourExecutionException("stop_timer requires string 'id'");
            }
            context.runtime().stopTimer(id.value());
            context.blockEntity().setChanged();
        });

        ActionRegistry.register("start_animation", Map.of("name", ConditionValue.StringValue.class), (parameters, context) -> {
            ConditionValue animation = parameters.get("name");
            if (!(animation instanceof ConditionValue.StringValue name)
                    || !(context.blockEntity() instanceof FootAnimatedBlockEntity animated)) {
                throw new BehaviourExecutionException("start_animation requires a FootAnimatedBlockEntity and string 'name'");
            }
            if (!AnimationAPI.play(animated, name.value())) {
                throw new BehaviourExecutionException("Animation could not be started: " + name.value());
            }
        });

        ActionRegistry.register("play_sound", Map.of("sound", ConditionValue.StringValue.class), (parameters, context) -> {
            ConditionValue sound = parameters.get("sound");
            if (!(sound instanceof ConditionValue.StringValue id)) {
                throw new BehaviourExecutionException("play_sound requires string 'sound'");
            }
            ResourceLocation location = ResourceLocation.tryParse(id.value());
            if (location == null || !BuiltInRegistries.SOUND_EVENT.containsKey(location)) {
                throw new BehaviourExecutionException("Unknown sound event: " + id.value());
            }
            var event = BuiltInRegistries.SOUND_EVENT.get(location);
            context.level().playSound(null, context.position(), event, SoundSource.BLOCKS, 1.0F, 1.0F);
        });
    }

    private static LightLevel variableLight(ExecutionContext context, String component) {
        Object value = context.variables().get("light_" + component);
        if (!(value instanceof String string)) return LightLevel.OFF;
        try { return LightLevel.valueOf(string); }
        catch (IllegalArgumentException ignored) { return LightLevel.OFF; }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void setEnumProperty(ExecutionContext context, Property property, String value) {
        var parsedValue = property.getValue(value);
        if (parsedValue.isEmpty()) {
            throw new BehaviourExecutionException(
                    "Invalid value '" + value + "' for property " + property.getName());
        }
        Comparable parsed = (Comparable) parsedValue.get();
        var next = context.blockState().setValue(property, parsed);
        if (next != context.blockState()) {
            context.level().setBlock(context.position(), next, 3);
            context.blockEntity().setChanged();
        }
    }
}
