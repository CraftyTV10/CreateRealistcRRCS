# Create: Realistic Railroad Crossings documentation

This documentation describes the current blocks and the implemented declarative behaviour runtime.

## Contents

- [Blocks and features](blocks.md) — available Polish and Czech/Slovak equipment.
- [Polish railway equipment](polish.md) — gates, warning signals, redstone behaviour, and animations.
- [Czech/Slovak railway equipment](czech_slovak.md) — AŽD71 signals, barriers, warning cycles, and sound.
- [Technical notes](technical.md) — blockstate behaviour, model expectations, and development details.
- [Behaviour engine](behaviour-engine.md) — typed conditions, statements, registered actions and inputs, state machines, timers, persistence, startup loading, and generic block integration.

## Behaviour data

Definitions are stored under `data/<namespace>/crrc_behaviours/`. The server loads an immutable snapshot at startup;
changing behaviour JSON requires restarting the server. The engine does not support datapack `/reload`.
