# Create: Realistic Railroad Crossings

A Create addon focused on railway-crossing equipment and signaling.

Block registrations are authored in `src/main/block_definitions/*.json` and converted into static NeoForge registrations by the Gradle `generateBlockDefinitions` task. All six blocks share one generic block class and one generic block entity. The Polish signal uses one registry ID with an integer `crossbuck_count` state (1 or 2), toggled by the Crossbuck Wrench. The Polish and Czech/Slovak blocks use a shared, data-driven behaviour engine. See
[the behaviour engine documentation](docs/behaviour-engine.md) for the JSON format, registered Java inputs/actions,
state machines, timers, and server-startup loading rules.

## Documentation

- [Documentation index](docs/README.md)
- [Behaviour engine](docs/behaviour-engine.md)
- [Blocks and features](docs/blocks.md)
- [Polish railway equipment](docs/polish.md)
- [Czech/Slovak railway equipment](docs/czech_slovak.md)
- [Technical notes](docs/technical.md)
- [Dev README](docs/DEV_README.md)
