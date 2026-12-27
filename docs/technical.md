# Technical notes

## Runtime requirements

The project targets Minecraft 1.21.1 on NeoForge and Java 21. FootLib provides rotatable blocks, animated block entities, and the shared animated block-entity renderer.

The mod also declares Create and JEI dependencies. The current JEI plugin is a registration stub.

## Startup registration

Block definitions are discovered by `BlockDefinitionRegistry` during mod initialization, before NeoForge's block registry events. Built-in definitions are read from the mod resources; external definitions are read from:

`config/create_realistic_railroad_crossings/blockpacks/<pack_name>/data/<namespace>/block_definitions/`

The relative JSON path becomes the block registry path. The containing data directory supplies the namespace. The loader reads the source pack's root `.crrcmeta`, applies its environment to CRRC block-definition JSON string values, validates all definitions, and then registers blocks and block items.

The resulting registry entries and block-state property sets are fixed for the server session. The block-definition loader is not a datapack reload listener. A restart is required to apply definition changes.

External pack directories are also offered to the normal server-data and client-resource pack repositories. This is separate from block registration: assets and ordinary pack resources can reload, but cannot mutate an already registered block. Environment substitution does not run on vanilla-handled resources.

## CRRC metadata

`.crrcmeta` is a root-level JSON file with required `format_version` and `namespace` fields and an optional `environment` object. The Java implementation currently accepts exactly metadata format version `1`.

Environment variables are string-to-string entries. CRRC substitutes `${NAME}` in JSON string values in block definitions and behaviour definitions. Substitution recurses through objects and arrays, but does not modify object keys or non-string JSON values. Undefined variables fail loading.

See [CRRC metadata](crrcmeta.md) for the full schema and examples.

## Generic block entities and rendering

Every registered block uses the shared `BehaviourBlockEntity` type and generic renderer. Per-instance behaviour IDs, state-machine state, state-entry times, timers, and primitive variables are persisted in NBT.

Block entity type registration occurs after the dynamic block registration event and includes every discovered `BehaviourBlock`. The client renderer and tint handlers also operate on the registered block set rather than generated Java constants.

The generic colour handler reads `dual_light_status` and `triple_light_status` block-state properties. Red and white lamp components are mapped to OFF, DIM, or ON tint values.

## Behaviour data

A block with ID `<namespace>:<path>` reads its matching behaviour definition from:

`data/<namespace>/crrc_behaviours/<path>.json`

The behaviour repository is loaded when the server starts and publishes an immutable snapshot. The behaviour engine does not apply changes through datapack `/reload`; restart the server to apply behaviour-definition changes.

Inputs and actions are registered by Java. Datapacks can compose conditions, statements, state machines, timers, and registered actions, but cannot provide executable code.

See the [behaviour engine documentation](behaviour-engine.md) for the JSON structure and runtime rules.

## Model and resource expectations

Block packs may provide `assets/<namespace>/blockstates`, `models`, `textures`, and language resources. Item models must be checked independently from in-world rendering. OBJ-based models need an item model that references a compatible block model/model loader; a flat item texture does not reproduce OBJ geometry.

Sound event registry IDs and sound resource names must match `assets/create_realistic_railroad_crossings/sounds.json`. FootLib animation names must match the animation resources exactly.
