# Technical notes

## Runtime requirements

The project targets Minecraft 1.21.1 on NeoForge and Java 21. FootLib provides rotatable blocks, animated
block entities, and the shared animated block-entity renderer.

The mod also declares Create and JEI dependencies. The current JEI plugin is a registration stub.

## Generic block entities and rendering

Every generated block uses the same `BehaviourBlockEntity` type and generic renderer. Per-instance behaviour
IDs, state-machine state, state-entry times, timers, and primitive variables are persisted in NBT.

Block entity type registration occurs after the dynamic block registration event and includes every
`BehaviourBlock` discovered during startup. The client renderer and tint handlers also operate on the
registered block set rather than generated Java constants.

## Block-definition packs

Block definitions use datapack resource paths but are discovered from
`config/create_realistic_railroad_crossings/blockpacks/` before NeoForge registry events. The layout is
`data/<namespace>/block_definitions/<path>.json`. This is necessary because the vanilla block registry
freezes before the server loads its world datapacks.

The definitions are parsed once, validated, and registered using NeoForge `RegisterEvent`. The resulting
registry entries and their block-state properties are immutable for the server session. Datapack
`/reload` cannot apply definition changes; a restart is required.

Installed block-pack directories are also offered as ordinary server-data and client-resource packs, allowing
the same pack to carry behaviour data and assets. Those normal resources can reload, but the block-definition
loader is not a reload listener.

## Behaviour data

A block with ID `<namespace>:<path>` reads its matching definition from
`data/<namespace>/crrc_behaviours/<path>.json`. The behaviour repository takes one immutable snapshot at
server startup. Behaviour JSON changes require a server restart; datapack `/reload` does not reload these
definitions.

Inputs and actions are registered by Java. Datapacks can compose conditions, statements, state machines, and
registered actions, but cannot provide executable code.

## Model and resource expectations

Block packs may provide `assets/<namespace>/blockstates`, `models`, `textures`, and language resources.
Item models must be checked independently from in-world rendering. OBJ-based models need an item model that
references a compatible block model/model loader; a flat item texture does not reproduce OBJ geometry.

Sound event registry IDs and sound resource names must match `assets/create_realistic_railroad_crossings/sounds.json`.
FootLib animation names must match the animation resources exactly.
