# CRRC Behaviour Engine

The behaviour engine is a server-side interpreter. Datapacks provide declarative data; Java owns every executable input and action. No scripts, generated Java classes, reflection-based class loading, or runtime compilation are permitted.

## Loading and lifetime

Definitions live at `data/<namespace>/crrc_behaviours/<path>.json`. The server reads them once during server startup and publishes an immutable snapshot. The engine is deliberately not a datapack reload listener: changing definitions requires restarting the server. Definitions are identified by their resource location, and block entities persist only that identifier plus mutable instance state.

For a block with ID `<namespace>:<path>`, the matching definition is `data/<namespace>/crrc_behaviours/<path>.json` and its top-level `id` must be `<namespace>:<path>`.

A malformed definition, duplicate ID, unknown action, or invalid state-machine target fails loading with the resource location in the error. A definition cannot silently fall back to another behaviour.

## Statements

Statements execute in list order:

```json
{
  "TYPE": "IF",
  "CONDITION": {
    "TYPE": "GREATER_THAN",
    "LEFT": {"TYPE": "INPUT", "ID": "redstone_power"},
    "RIGHT": {"TYPE": "INTEGER", "VALUE": 0}
  },
  "THEN": [
    {"TYPE": "ACTION", "ID": "set_boolean_property", "PARAMETERS": {
      "property": {"TYPE": "STRING", "VALUE": "powered"},
      "value": {"TYPE": "BOOLEAN", "VALUE": true}
    }}
  ],
  "ELSE": []
}
```

An `ACTION` names a Java-registered action. Parameters are typed `ConditionValue` values. An `IF` contains one condition, a required `THEN` list, and an optional `ELSE` list. Recursive depth and node counts are bounded.

## State machines

A behaviour may declare named state machines. Each machine has an initial state and ordered transitions. The first transition whose condition evaluates true is selected; at most one transition is taken per machine per evaluation cycle. Targets are validated before the server starts. Actions attached to a transition execute before the new state is stored.

```json
{
  "id": "crossing",
  "initial_state": "idle",
  "states": [
    {
      "id": "idle",
      "transitions": [
        {
          "target": "warning",
          "condition": {"TYPE": "EQUALS", "LEFT": {"TYPE": "INPUT", "ID": "redstone_power"}, "RIGHT": {"TYPE": "INTEGER", "VALUE": 15}},
          "actions": []
        }
      ]
    },
    {"id": "warning", "transitions": []}
  ]
}
```

## Java extension points

Built-in inputs currently include `redstone_power`, `game_time`, `block_id`, and `is_powered`. Built-in actions currently include `set_boolean_property`, `start_animation`, and `play_sound`.

- `InputRegistry.register(id, resolver)` registers a typed runtime input.
- `ActionRegistry.register(id, handler)` registers a side-effecting operation.
- Duplicate IDs are rejected. Unknown IDs are errors, not null values.
- Resolvers receive an `ExecutionContext` containing the server level, position, block entity, block state, and per-instance variables.
- Input providers return explicit `ConditionValue.NullValue.INSTANCE` for null. Java null is an error.

Registries are populated during mod initialization, before behaviour definitions are loaded. Datapacks may reference registered identifiers but cannot add executable implementations.

## Instance state and safety limits

Each generic block entity stores its behaviour resource location, state-machine states, timers, and supported primitive variables in NBT. Immutable definitions are never copied into block-entity NBT. Runtime execution is server-only.

There are hard limits on condition depth/nodes and statement depth/nodes. The engine does not expose loops, arbitrary scripts, blocking I/O, or unrestricted code execution. Timers use game ticks and are instance-local.

## Generic block integration

All seven existing Polish and Czech/Slovak blocks now use one `BehaviourBlockEntity` registration and one FootLib animated renderer. Rotation remains provided by FootLib. Neighbour notifications enter the generic runtime instead of country-specific ticking code.

The former country-specific block entities and renderers have been removed. Rendering-specific light tinting is not yet a generic feature; the existing light-status blockstate properties remain, but the old per-country tint renderers are gone. Add a generic material/tint action or rendering-state contract before relying on dynamic light colours.
