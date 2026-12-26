# Technical notes

## Runtime requirements

The project targets Minecraft 1.21.1 on NeoForge and Java 21. FootLib provides rotatable blocks, animated block entities,
and the shared animated block-entity renderer.

The mod also declares Create and JEI dependencies. The current JEI plugin is a registration stub.

## Generic block entities and rendering

The Polish gates, Polish warning signals, AŽD71 signals, and Czech/Slovak barrier all use the same
`BehaviourBlockEntity` type. Its per-instance behaviour ID, state-machine state, state-entry times, timers, and
primitive variables are persisted in NBT. Immutable behaviour definitions remain in the server's startup-loaded
repository.

One generic FootLib renderer handles animation and rotation. Dynamic lamp tint is registered through NeoForge's block
colour event and reads the existing `DualLightStatus` and `TripleLightStatus` properties.

## Behaviour data

A block with ID `<namespace>:<path>` reads the matching definition from
`data/<namespace>/crrc_behaviours/<path>.json`. The server loads definitions once at startup. Behaviour JSON changes
require a server restart; datapack `/reload` does not reload these definitions.

Inputs and actions are registered by Java. Datapacks can compose conditions, statements, state machines, and registered
actions, but cannot provide executable code.

## Model and resource expectations

Item models must be checked independently from in-world rendering. OBJ-based models need an item model that references a
compatible block model/model loader; a flat item texture does not reproduce OBJ geometry.

Sound event registry IDs and sound resource names must match `assets/create_realistic_railroad_crossings/sounds.json`.
FootLib animation names must match the animation resources exactly.
