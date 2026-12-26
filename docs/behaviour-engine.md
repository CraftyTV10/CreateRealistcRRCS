# CRRC Behaviour Engine

The behaviour engine is a server-side interpreter. Datapacks provide declarative data; Java owns every executable input and action. No scripts, generated Java classes, reflection-based class loading, or runtime compilation are permitted.

## Loading and lifetime

Definitions live at `data/<namespace>/crrc_behaviours/<path>.json`. The server reads them once during server startup and publishes an immutable snapshot. The engine is deliberately not a datapack reload listener: changing definitions requires restarting the server. Definitions are identified by their resource location, and block entities persist only that identifier plus mutable instance state.

For a block with ID `<namespace>:<path>`, the matching definition is `data/<namespace>/crrc_behaviours/<path>.json` and its top-level `id` must be `<namespace>:<path>`.

## Statements and state machines

Statements execute in list order. `IF` contains one condition, a required `THEN` list, and optional `ELSE`. `ACTION` invokes a Java-registered action with typed parameters. Recursive depth and node counts are bounded. Unknown JSON fields and unknown registered input/action IDs are rejected during startup validation.

Each state machine declares an initial state and ordered transitions. The first eligible transition wins, and only one transition is taken per machine per tick. Without `timeout_ticks`, the condition determines eligibility. With `timeout_ticks`, the transition is time-triggered and becomes eligible once that many game ticks have elapsed since entering the current state; its condition is not evaluated. State entry timestamps are persisted as absolute Minecraft game times.

Per-instance timers are started and stopped by registered actions. The built-in input `timer_remaining:<id>` returns remaining game ticks or -1 if the timer does not exist. Timers, machine states, state-entry times, and primitive variables are saved in NBT.

## Java extension points

Built-in inputs: `redstone_power`, `game_time`, `block_id`, `is_powered`, `block_below_id`, `block_above_id`, `adjacent_barriers_raised`, `timer_remaining:<id>`, and `variable:<id>`.

Built-in actions: `set_boolean_property`, `set_enum_property`, `set_light_component`, `set_block_state`, `set_variable`, `start_timer`, `stop_timer`, `start_animation`, and `play_sound`.

- `InputRegistry.register(id, resolver)` registers a typed runtime input.
- `ActionRegistry.register(id, handler)` registers a side-effecting operation.
- Duplicate IDs are rejected. Unknown IDs are errors, not null values.
- Resolvers receive an `ExecutionContext` containing the server level, position, block entity, block state, and per-instance variables.
- Input providers return explicit `ConditionValue.NullValue.INSTANCE` for null. Java null is an error.

Registries are populated during mod initialization, before definitions are loaded. Datapacks may reference registered identifiers but cannot add executable implementations.

## Generic block integration

All seven existing Polish and Czech/Slovak blocks use one `BehaviourBlockEntity` registration and one FootLib animated renderer. Rotation remains provided by FootLib. Neighbour notifications enter the generic runtime instead of country-specific ticking code.

The former country-specific block entities and renderers are removed. Light tinting is registered through the normal block-colour handler and uses the existing dual/triple light-state properties.

## Limits

Conditions are bounded to 32 levels and 256 nodes. Statements are bounded to 32 levels and 512 nodes. The engine exposes no loops, arbitrary scripts, blocking I/O, or unrestricted code execution. Runtime execution is server-only. Action implementations must validate parameters and avoid partial state mutation when they fail.
