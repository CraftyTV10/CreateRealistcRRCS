# Documentation

This documentation describes the current implementation of Create: Realistic Railroad Crossings.

## Player and pack-author documentation

- [CRRC metadata](crrcmeta.md) — root `.crrcmeta` schema, format version, environment variables, and substitution scope.
- [Blocks and block-definition packs](blocks.md) — installing external packs, directory layout, startup registration, definition format, and built-in blocks.
- [Polish railway equipment](polish.md) — crossing gates, warning signals, redstone behaviour, and animations.
- [Czech/Slovak railway equipment](czech_slovak.md) — AŽD71 signals, barriers, warning cycles, and sound.

## Technical documentation

- [Behaviour engine](behaviour-engine.md) — behaviour JSON, typed conditions, statements, state machines, timers, persistence, and Java extension points.
- [Technical notes](technical.md) — registry lifecycle, generic block entities, resources, and implementation details.
- [Developer guide](DEV_README.md) — dependencies and building from source.

## Important lifecycle distinction

Block definitions under `data/<namespace>/block_definitions/` are loaded before block registration and are immutable for the running session. They are not datapack reload data.

Behaviour definitions are loaded into a server-lifetime snapshot when the server starts; changing them requires restarting the server. Ordinary vanilla data and client assets continue to use Minecraft's normal pack/reload lifecycle.

See [CRRC metadata](crrcmeta.md) for the required metadata and variable-substitution rules.
