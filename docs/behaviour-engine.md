# Data-driven behaviour engine

## Status

This document specifies the planned behaviour engine. It does not claim that the engine is already implemented. The current block entities, including `Azd71BlockEntity`, remain the runtime implementation until the new engine has been implemented and verified against them.

Target platform: Minecraft 1.21.1, NeoForge 21.1.x, Java 21.

## Goals

The engine will allow datapack definitions to describe the logical behaviour of already-registered crossing blocks. Java supplies the interpreter, typed inputs, actions, Minecraft integration, and persistence. Datapack JSON supplies immutable behaviour definitions.

The engine must:

- Express nested Boolean logic using conventional, fixed-arity gates.
- Compare typed runtime values.
- Execute ordered statements and nested conditional branches.
- Support timers, events, and state machines.
- Keep runtime state independent for every placed block entity.
- Validate definitions before they are made available to block entities.
- Keep world interaction server-authoritative.
- Avoid runtime Java compilation, generated classes, scripts, and arbitrary code execution.

This is a declarative behaviour language, not a general-purpose programming language.

## Lifecycle and registration

Registration and behaviour configuration are separate concerns.

### Static game-object registration

Java and the existing FootEasyRegisterSystem remain responsible for registering:

- Blocks and block items.
- Block entity types.
- Items and tools.
- Block entity renderers and other client registrations.
- Registered behaviour action and input implementations.

Datapack definitions cannot create new Java classes or register new Minecraft blocks after registry freeze. A datapack definition selects and configures behaviour for game objects that already exist.

### Datapack registry lifecycle

Behaviour definitions will be loaded through NeoForge datapack registries and decoded using the mod's Codecs. The project policy is world-load-only: this configuration system will not support `/reload`. Changing these definitions requires restarting the world/server.

Definitions are immutable after successful loading. A block entity stores its behaviour identifier, not a mutable copy of the definition.

The exact custom registry keys and network synchronization requirements will be finalized when the registry integration is implemented. Any definition needed by client rendering must be synchronized deliberately; server-only execution data should remain server-side.

## Runtime model

Keep four concerns separate:

1. **Definition:** immutable, Codec-decoded behaviour data from a datapack registry.
2. **Evaluation:** pure evaluation of conditions against a read-only execution context.
3. **Execution:** ordered execution of validated actions and statements.
4. **Instance state:** per-block-entity variables, timers, current state-machine state, and other persistent runtime data.

Two block entities may use the same definition but must never share timers, variables, phase progress, or transition state.

The execution context should provide controlled access to:

- The owning level and block position.
- The owning block entity and block state.
- Registered input resolvers.
- The current game tick.
- That block entity's runtime state.
- A bounded action dispatcher.

Conditions must not mutate the world or runtime state. Side effects happen only through actions.

## Condition language

A condition always evaluates to a Boolean result. Conditions form a recursive expression tree: a gate input can itself be another gate or a comparison.

### Fixed-arity Boolean gates

Gate arity is fixed and must match conventional Boolean logic:

| Gate | Required inputs |
| --- | ---: |
| `AND` | 2 |
| `OR` | 2 |
| `NOT` | 1 |
| `XOR` | 2 |
| `NAND` | 2 |
| `NOR` | 2 |
| `XNOR` | 2 |

No gate accepts a variable-length list. Binary gates have explicit `A` and `B` inputs. `NOT` has exactly one `INPUT`. Missing or additional operands are invalid.

For binary `XOR`, the result is true when exactly one operand is true. `XNOR` is its inverse. These are binary gates, not multi-input parity operators.

### Comparisons

Comparisons are Boolean-producing leaves, not logic gates. The initial comparison set is:

- `EQUALS`
- `NOT_EQUALS`
- `GREATER_THAN`
- `GREATER_THAN_OR_EQUALS`
- `LESS_THAN`
- `LESS_THAN_OR_EQUALS`
- `IS_NULL`
- `IS_NOT_NULL`

Binary comparisons have exactly two operands, named `LEFT` and `RIGHT`. Null checks have exactly one value operand.

Comparisons must be type-safe. Numeric comparisons accept numeric values; ordered comparisons must not silently compare unrelated types. Equality rules for each supported value type must be explicit.

A missing input is not the same thing as an explicit null. Input resolution must preserve that distinction so that `IS_NULL` does not hide misspelled or unavailable input identifiers.

### Example: recursive condition

```json
{
  "AND": {
    "A": {
      "IS_NOT_NULL": {
        "INPUT": "blockpos"
      }
    },
    "B": {
      "OR": {
        "A": {
          "GREATER_THAN": {
            "LEFT": { "INPUT": "redstone_power" },
            "RIGHT": { "INTEGER": 0 }
          }
        },
        "B": {
          "NOT": {
            "INPUT": {
              "EQUALS": {
                "LEFT": { "INPUT": "signal_status" },
                "RIGHT": { "ENUM": "BOTH_OFF" }
              }
            }
          }
        }
      }
    }
  }
}
```

The example illustrates recursive composition. The final JSON schema and exact Codec field names must be kept in sync with MCDatagenPy.

### Evaluation rules

- Evaluation is recursive and short-circuiting.
- `AND` stops after its first false input.
- `OR` stops after its first true input.
- `NOT` evaluates its single child once.
- Conditions are pure and must not perform world mutations.
- Maximum expression depth and total node count are bounded.
- Invalid input resolution produces a diagnostic evaluation result, not an arbitrary truth value.

## Typed values and inputs

Values must be explicit in JSON. A string that happens to match an input identifier is not implicitly an input.

Initial literal/value categories:

- Boolean.
- Integer.
- Decimal.
- String and resource identifier.
- Enum value.
- Block position.
- Block state.
- Duration in game ticks.
- Explicit null.
- Input reference.

Input references use an explicit form such as `{"INPUT":"redstone_power"}`.

Each registered input declares its result type and resolver. Initial crossing-related inputs may include block position, block state, redstone power, current light status, neighbouring block/state, barrier state, and game time. The available inputs must be documented and registered in Java; JSON cannot invent resolver implementations.

Input resolution must distinguish:

- A successfully resolved value.
- An explicit null value.
- An unknown input identifier.
- A value unavailable in the current context.
- A resolver/type error.

## Statements and actions

A behaviour is an ordered list of statements. The initial statement forms are:

- `IF`: evaluate one condition and execute either `THEN` or optional `ELSE` statements.
- `ACTION`: invoke one registered Java action with validated parameters.

Branches contain statement lists and can contain further `IF` statements. Statement order is significant.

Example:

```json
{
  "IF": {
    "CONDITION": {
      "AND": {
        "A": {
          "IS_NOT_NULL": { "INPUT": "blockpos" }
        },
        "B": {
          "GREATER_THAN": {
            "LEFT": { "INPUT": "redstone_power" },
            "RIGHT": { "INTEGER": 0 }
          }
        }
      }
    },
    "THEN": [
      {
        "ACTION": "create_realistic_railroad_crossings:start_timer",
        "ID": "warning_timer",
        "DURATION": 20
      },
      {
        "ACTION": "create_realistic_railroad_crossings:set_light_status",
        "VALUE": "BOTH_ON"
      }
    ],
    "ELSE": [
      {
        "ACTION": "create_realistic_railroad_crossings:set_light_status",
        "VALUE": "BOTH_OFF"
      }
    ]
  }
}
```

Action identifiers resolve to Java-registered action types. Each action type owns a Codec for its parameters and a controlled implementation. Unknown actions and invalid parameters are rejected during definition validation.

Initial action families may include setting supported light/block states, starting/stopping timers, changing a state-machine phase, playing registered sounds, and starting/stopping supported animations. The final action catalogue is a separate implementation task.

Actions must validate their context and target before mutating the world. The engine must define how failures are reported and prevent an action failure from leaving internal runtime state half-updated.

## State machines and timers

State machines are a first-class feature rather than a collection of manually repeated conditional statements.

A state-machine definition contains:

- An initial state.
- Named states.
- Ordered transitions.
- A target state for each transition.
- A condition for each transition.
- Optional actions associated with a transition.
- Optional timeout/timer configuration.

Transition ordering must be deterministic. The default is declaration order; an explicit priority may be added if a real use case requires it. By default, at most one transition occurs per state machine per evaluation cycle. This prevents accidental chains of transitions in one tick.

Timers use Minecraft game ticks, not wall-clock time. Timer state belongs to the individual behaviour instance. Persist enough information to resume correctly after saving and loading; do not rely on transient Java timer objects.

## Persistence and synchronization

Persist per-instance data in the owning block entity's NBT using the registry-aware serialization APIs where required. This includes:

- Behaviour identifier.
- Current state-machine state/phase.
- Runtime variables.
- Timer state and relevant start/elapsed information.
- Any transition memory required to resume deterministically.

Do not store the full immutable behaviour definition in every block entity.

The server is authoritative for behaviour execution. Synchronize only the resulting state required by clients, such as light status, animation state, or renderer inputs. Do not send the full execution tree to clients unless a concrete client-side requirement justifies it.

## Codec and validation design

Use typed Mojang Codecs for every definition component. Recursive condition and statement Codecs must decode nested structures without converting the definition into untyped maps.

Validation is performed in distinct stages:

1. **Structural decoding:** required fields, correct JSON shapes, and exact gate arity.
2. **Type validation:** compatible operands and declared input/output types.
3. **Reference validation:** known input identifiers, action identifiers, enum values, and referenced definitions.
4. **Semantic validation:** valid durations, reachable/valid state transitions where checkable, and action/context compatibility.
5. **Runtime checks:** world availability, loaded targets, and other conditions that cannot be guaranteed during loading.

Use bounded recursion and bounded total node/statement counts. Unknown condition/value discriminators and unknown input identifiers should produce useful diagnostics. Strict rejection of unrelated extra JSON object keys remains a validation hardening task.

No arbitrary Java, Python, shell, or other script execution is permitted from datapack JSON. No runtime Java source compilation or dynamic class generation is required.

## Performance and execution safety

- Use short-circuit Boolean evaluation. The recursive condition Codec validates depth and node limits as each nested condition is decoded.
- Prefer event-driven evaluation when a relevant input changes.
- Schedule time-dependent checks and timer expirations rather than reevaluating every full behaviour tree every tick.
- Bound expression depth, statement depth, node count, action count, timer count, and transitions per evaluation cycle.
- Do not perform blocking I/O or expensive work in block entity ticks.
- Keep server-side world mutations on the logical server.
- Keep the condition evaluator side-effect-free.
- Report execution failures with the behaviour identifier, block position, and useful diagnostic context.

Limits must have safe hard maxima even if configurable values are later exposed.

## MCDatagenPy

MCDatagenPy is the authoring and generation companion. It should eventually expose Python builders for values, conditions, gates, statements, actions, state machines, and datapack registry entries.

It should validate structural rules before writing JSON, especially exact gate arity, required operands, nesting limits, and identifier formats. Java remains authoritative for validation that depends on runtime-registered inputs, actions, enum types, and Minecraft registries.

The Java Codec schema and Python schema must have shared examples and compatibility tests to prevent drift.

## Migration and acceptance test: AŽD71

AŽD71 is the first full migration target because its existing block entity already contains interacting timing, transition, redstone, barrier, sound, persistence, and visual-state logic.

The generic engine is not considered ready for migration until it can reproduce the existing implementation, including:

- Red warning cycle and its initial-cycle distinction.
- White-light cycle and optional white lamp.
- Two-tick transition behaviour.
- Redstone activation and deactivation.
- Waiting for adjacent barriers to be fully raised before returning to idle.
- Warning sound timing.
- Independent runtime state for multiple placed signals.
- Save/load continuity.
- Correct client-visible light status.

The old implementation should remain available until behaviour parity has been tested. Migration must not silently change crossing timing or gameplay semantics.
