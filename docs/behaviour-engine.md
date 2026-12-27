# CRRC Behaviour Engine

The behaviour engine is a server-side interpreter. Datapacks provide declarative data; Java owns every executable input and action. No scripts, generated Java classes, reflection-based class loading, or runtime compilation are permitted.

## Resource format and loading

Definitions live at:

`data/<namespace>/crrc_behaviours/<path>.json`

The resource location becomes the behaviour ID. For a block with ID `<namespace>:<path>`, the matching definition is `data/<namespace>/crrc_behaviours/<path>.json`, and its top-level `id` must be the full ID `<namespace>:<path>`.

A datapack that supplies CRRC behaviour definitions must have a root-level `.crrcmeta`. The server uses the metadata belonging to the pack that supplied each behaviour file. Environment variables are substituted before the behaviour JSON is validated and decoded. See [CRRC metadata](crrcmeta.md) for the schema and substitution rules.

The server reads definitions when the behaviour repository is loaded at server startup and publishes an immutable snapshot. The engine is deliberately not a datapack reload listener: changing behaviour definitions requires restarting the server. A resource reload does not replace the behaviour snapshot.

## Behaviour structure

The top-level object supports:

- `id` — required full resource location.
- `on_tick` — optional ordered list of statements run by the block entity's server-side tick.
- `on_neighbour_changed` — optional ordered list of statements run when the block receives a neighbour-change notification.
- `state_machines` — optional list of independent finite-state machines.

Statements execute in list order. `IF` contains one condition, a required `THEN` list, and optional `ELSE`. `ACTION` invokes a Java-registered action with typed parameters. Unknown JSON fields, unknown condition/value types, and unknown registered input/action IDs are rejected during loading.

## Conditions and values

Values use a typed object:

```json
{ "TYPE": "INTEGER", "VALUE": 15 }
```

Supported value types are `BOOLEAN`, `INTEGER`, `DECIMAL`, `STRING`, `NULL`, and `INPUT`. An input reference has the form:

```json
{ "TYPE": "INPUT", "ID": "redstone_power" }
```

Conditions support binary logical operators `AND`, `OR`, `XOR`, `NAND`, `NOR`, and `XNOR`; unary `NOT`; comparisons `EQUALS`, `NOT_EQUALS`, `GREATER_THAN`, `GREATER_THAN_OR_EQUALS`, `LESS_THAN`, and `LESS_THAN_OR_EQUALS`; plus `IS_NULL` and `IS_NOT_NULL`.

## State machines and timers

Each state machine declares an initial state and a list of states with ordered transitions. The first eligible transition wins, and at most one transition is taken per machine per tick.

A transition without `timeout_ticks` is eligible when its condition evaluates to true. A transition with `timeout_ticks` is time-triggered: it becomes eligible once that many game ticks have elapsed since entering the current state, and its condition is not evaluated. The timeout is measured in Minecraft game ticks. Transition actions execute before the machine changes to its target state.

Per-instance timers are started and stopped by registered actions. The dynamic input `timer_remaining:<id>` returns remaining game ticks, or `-1` when the timer does not exist. Timers, machine states, state-entry times, and primitive variables are saved in block-entity NBT.

## Built-in inputs

The current Java registry provides these fixed input IDs:

| Input ID | Result |
|---|---|
| `redstone_power` | Best neighbouring redstone signal strength (integer). |
| `game_time` | Current level game time (integer). |
| `block_id` | Current block's full registry ID (string). |
| `is_powered` | Whether the position has a neighbouring redstone signal (boolean). |
| `block_below_id` | Block registry ID immediately below (string). |
| `block_above_id` | Block registry ID immediately above (string). |
| `adjacent_barriers_raised` | Whether no adjacent CRRC Czech/Slovak barrier is powered (boolean); unloaded neighbouring chunks cause `false`. |

Two dynamic input families are also supported:

- `timer_remaining:<id>` — remaining ticks for a named per-block timer.
- `variable:<id>` — a stored per-block primitive variable, or null when unset.

Input IDs are case-sensitive. An unknown fixed input is a load-time error. Custom inputs can be registered in Java with `InputRegistry.register(id, resolver)`; datapacks can reference them but cannot implement them.

## Built-in actions

The current Java registry provides:

| Action ID | Required parameters |
|---|---|
| `set_boolean_property` | `property` (string), `value` (boolean) |
| `set_enum_property` | `property` (string), `value` (string) |
| `set_light_component` | `component` (string), `level` (string) |
| `set_block_state` | `block` (string registry ID) |
| `set_variable` | `key` (string), `value` (typed value) |
| `start_timer` | `id` (string), `ticks` (integer) |
| `stop_timer` | `id` (string) |
| `start_animation` | `name` (string animation name) |
| `play_sound` | `sound` (string sound-event ID) |

Each action requires exactly the listed parameters. Missing, extra, or incorrectly typed parameters are rejected. Unknown action IDs are errors, not no-ops. Custom actions can be registered in Java with `ActionRegistry.register(id, parameterTypes, handler)`.

## Java extension points

- `InputRegistry.register(id, resolver)` registers a typed runtime input.
- `ActionRegistry.register(id, parameterTypes, handler)` registers a side-effecting operation with an explicit parameter schema.
- Duplicate IDs are rejected.
- Resolvers receive an `ExecutionContext` containing the level, position, block entity, block state, runtime, and per-instance variables.
- Input providers must return an explicit `ConditionValue.NullValue.INSTANCE` for null. Returning Java null is an error.

Registries are populated during mod initialization, before behaviour definitions are loaded. Datapacks may reference registered identifiers but cannot add executable implementations.

## Limits and execution

Conditions and statements are recursively bounded to prevent unbounded JSON nesting and execution. Runtime execution is server-only. There are no loops, arbitrary scripts, blocking I/O, or unrestricted code execution. Action implementations must validate parameters and avoid partial state mutation when they fail.

## Generic block integration

Registered blocks use the shared `BehaviourBlockEntity` and FootLib animated renderer. Neighbour notifications enter the generic runtime. Rotation and animation support are provided by FootLib.
