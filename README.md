# Create: Realistic Railroad Crossings

A Create addon focused on railway-crossing equipment and signalling. The project provides Polish and Czech/Slovak railway-crossing blocks, signal logic, animations, and a data-driven behaviour runtime.

## Architecture

Blocks are registered from immutable startup block definitions. Definitions use datapack-style resource paths:

`data/<namespace>/block_definitions/<path>.json`

Unlike ordinary world datapacks, these definitions are discovered before NeoForge's block registry events. External packs are loaded from:

`config/create_realistic_railroad_crossings/blockpacks/<pack_name>/`

This allows a pack to introduce new block registry IDs in its own namespace. Block definitions are read once during startup; adding, changing, or removing them requires a full restart. A normal datapack `/reload` does not change registered blocks or their properties.

The same external pack can also provide normal data resources and client assets. Those resources are offered to the regular server-data and client-resource pack systems and follow their normal reload lifecycle. Reloading assets does not alter registered block definitions.

CRRC-handled JSON is associated with a root-level `.crrcmeta` file. It declares metadata format version 1, the pack namespace, and optional string environment variables. Variables use `${NAME}` syntax in JSON string values of CRRC-handled files only. Vanilla-handled resources are not interpolated.

All blocks use a shared generic block implementation and block entity. Their behaviour is described separately in JSON and interpreted by a server-side runtime. Java registers the available inputs and actions; JSON composes them without supplying executable code.

## Documentation

- [Documentation index](docs/README.md)
- [CRRC metadata and environment variables](docs/crrcmeta.md)
- [Blocks and block-definition packs](docs/blocks.md)
- [Behaviour engine](docs/behaviour-engine.md)
- [Polish railway equipment](docs/polish.md)
- [Czech/Slovak railway equipment](docs/czech_slovak.md)
- [Technical notes](docs/technical.md)
- [Developer guide](docs/DEV_README.md)

## Development status

This is an experimental feature branch. APIs, data formats, and block behaviour may change as the implementation develops.
