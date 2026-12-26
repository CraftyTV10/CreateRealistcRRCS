# Documentation

This documentation describes the current implementation of Create: Realistic Railroad Crossings.

## Player and pack-author documentation

- [Blocks and block-definition packs](blocks.md) — installing external packs, directory layout, startup registration, definition format, and built-in blocks.
- [Polish railway equipment](polish.md) — crossing gates, warning signals, redstone behaviour, and animations.
- [Czech/Slovak railway equipment](czech_slovak.md) — AŽD71 signals, barriers, warning cycles, and sound.

## Technical documentation

- [Behaviour engine](behaviour-engine.md) — behaviour JSON, typed conditions, statements, state machines, timers, persistence, and Java extension points.
- [Technical notes](technical.md) — registry lifecycle, generic block entities, resources, and implementation details.
- [Developer guide](DEV_README.md) — dependencies and building from source.

## Important lifecycle distinction

Block definitions under `data/<namespace>/block_definitions/` are loaded before block registration and are immutable for the running session. They are not datapack reload data.

Behaviour definitions and ordinary data/assets have their own loading paths. Consult the relevant document before assuming that a resource reload will update a particular part of the mod.
