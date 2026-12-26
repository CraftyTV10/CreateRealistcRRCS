# Blocks and block-definition packs

Blocks are registered from immutable startup block definitions. Definitions use the same namespace and directory layout as datapack resources:

`data/<namespace>/block_definitions/<block_path>.json`

The namespace is the block registry namespace. For example, a file at
`data/polish_railways/block_definitions/railway_signal.json` registers
`polish_railways:railway_signal`.

## Installing an external block pack

Place a pack directory in:

`config/create_realistic_railroad_crossings/blockpacks/<pack_name>/`

Example:

```text
config/create_realistic_railroad_crossings/blockpacks/polish_railways/
├── pack.mcmeta
├── data/
│   └── polish_railways/
│       └── block_definitions/
│           └── railway_signal.json
└── assets/
    └── polish_railways/
        ├── blockstates/
        ├── models/
        └── textures/
```

The pack name is only an installation label; the namespace comes from the directory directly below `data/`.
A pack can provide multiple namespaces. Packs are also offered to the normal server-data and client-resource
pack repositories so their other data resources and visual assets can be loaded normally.

## Startup and reload lifecycle

NeoForge's block registry is populated before world datapacks are loaded. Therefore, a normal world datapack
cannot introduce new block registry entries. CRRC discovers block-definition pack directories during mod
startup, before registry events, and registers their blocks and block items through `RegisterEvent`.

Block definitions are not registered as a datapack reload listener and are never re-read after startup.

- Server startup: discover, parse, validate, and register all definitions.
- Registry freeze: the block registry becomes fixed for the session.
- `/reload`: does not apply block-definition changes. New, changed, or removed definition files are ignored.
- Restart: required to apply block-definition additions, changes, or removals.
- Removing a pack while the server is running does not unregister its blocks or invalidate existing block entities.

A resource reload may update assets supplied by an installed pack, but cannot change a registered block's
properties, state-property set, redstone wiring, or registry ID.

Duplicate IDs across built-in and external packs are fatal startup errors. Definitions are validated strictly;
unknown fields, unknown state properties, invalid defaults, and mismatched resource paths are rejected.

## Definition format

```json
{
  "id": "railway_signal",
  "destroy_time": 3,
  "explosion_resistance": 5,
  "no_occlusion": true,
  "properties": {
    "powered": "false"
  }
}
```

Supported state properties are currently `powered`, `has_barrier`, `crossbuck_count`,
`dual_light_status`, and `triple_light_status`. Adding a new property type requires a Java
`Property` instance and default parser in `BlockPropertyRegistry`; JSON cannot instantiate arbitrary
Java property types.

Optional `signal_source` enables the generic redstone output adapter. When enabled, `signal_above`
is a comma-separated list of target block IDs. Unqualified IDs use the definition's namespace.

## Current built-in blocks

| Registry ID | Equipment |
|---|---|
| `create_realistic_railroad_crossings:polish_gate` | Polish railway crossing gate |
| `create_realistic_railroad_crossings:polish_gate_long` | Long Polish railway crossing gate |
| `create_realistic_railroad_crossings:polish_signal_with_cross` | Polish two-lamp signal |
| `create_realistic_railroad_crossings:azd71` | AŽD71 signal |
| `create_realistic_railroad_crossings:azd71_white_light` | AŽD71 signal with white light |
| `create_realistic_railroad_crossings:cz_sk_barrier` | Czech/Slovak barrier |

All registered blocks share `BehaviourBlock`, the generic `BehaviourBlockEntity`, and the generic
animated renderer. Behaviour definitions remain separate startup-loaded data resources.
