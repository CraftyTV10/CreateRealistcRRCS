package com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour;

import com.create_level_crossings_dev.create_realistic_railroad_crossings.behaviour.condition.ConditionValue;
import com.footdablit2310.footlib.api.animation.AnimationAPI;
import com.footdablit2310.footlib.api.animation.FootAnimatedBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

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

        ActionRegistry.register("set_boolean_property", (parameters, context) -> {
            ConditionValue nameValue = parameters.get("property");
            ConditionValue value = parameters.get("value");
            if (!(nameValue instanceof ConditionValue.StringValue name)
                    || !(value instanceof ConditionValue.BooleanValue bool)) {
                throw new BehaviourExecutionException("set_boolean_property requires string 'property' and boolean 'value'");
            }
            var property = context.blockState().getBlock().getStateDefinition().getProperty(name.value());
            if (!(property instanceof BooleanProperty booleanProperty)) {
                throw new BehaviourExecutionException("Unknown boolean block property: " + name.value());
            }
            var next = context.blockState().setValue(booleanProperty, bool.value());
            if (next != context.blockState()) context.level().setBlock(context.position(), next, 3);
        });

        ActionRegistry.register("start_animation", (parameters, context) -> {
            ConditionValue animation = parameters.get("name");
            if (!(animation instanceof ConditionValue.StringValue name)
                    || !(context.blockEntity() instanceof FootAnimatedBlockEntity animated)) {
                throw new BehaviourExecutionException("start_animation requires a FootAnimatedBlockEntity and string 'name'");
            }
            if (!AnimationAPI.play(animated, name.value())) {
                throw new BehaviourExecutionException("Animation could not be started: " + name.value());
            }
        });

        ActionRegistry.register("play_sound", (parameters, context) -> {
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
}
