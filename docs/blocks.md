# Blocks and block-definition packs

CRRC can register blocks from definitions supplied by the mod itself or by external block packs. Definitions use datapack-style paths and resource namespaces, but they are loaded at mod startup rather than by the world's datapack reload system.

## External pack location

Place each external pack in its own directory:

`config/create_realistic_railroad_crossings/blockpacks/<pack_name>/`

Example:

```text
config/
└── create_realistic_railroad_crossings/
    └── blockpacks/
        └── polish_railways/
            ├── .crrcmeta
            ├── pack.mcmeta
            ├── data/
            │   └── polish_railways/
            │       └── block_definitions/
            │           └── railway_signal.json
            └── assets/
                └── polish_railways/
                    ├── blockstates/
                    ├── models/
                    ├── textures/
                    └── lang/
```

The folder name (`polish_railways` in this example) is an installation label. It does not determine the block namespace. The namespace is the directory immediately below `data/`.

The example definition registers:

`polish_railways:railway_signal`

A pack may contain more than one namespace, and each namespace may contain multiple block definitions. Definition files may be nested below `block_definitions/`; their relative path, without `.json`, becomes the block path.

A pack directory must contain a `data/` directory to be discovered by the current loader. If `pack.mcmeta` is missing, CRRC creates basic Minecraft pack metadata. A root-level `.crrcmeta` is also required for an external block pack with a `data/` directory. It supplies the CRRC metadata format version, namespace, and optional environment variables. See [CRRC metadata](crrcmeta.md).

## Block definition format

A definition is a JSON object. The following is a minimal example:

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

| Field | Required | Meaning |
|---|---:|---|
| `id` | Yes | Block path only. It must match the JSON file's relative path. The namespace comes from the containing `data/<namespace>/` directory. |
| `destroy_time` | No | Block destroy time. Defaults to `3`. Must be non-negative. |
| `explosion_resistance` | No | Explosion resistance. Defaults to `5`. Must be non-negative. |
| `no_occlusion` | No | Whether the block uses `noOcclusion`. Defaults to `true`. |
| `properties` | Yes | Object mapping registered block-state property names to their default values. Values must be strings. |
| `signal_source` | No | Enables the generic redstone output adapter. Defaults to `false`. |
| `signal_above` | When signal source is enabled | Comma-separated block IDs that may receive the block's upward redstone output. |

For example, the following definition configures a barrier as an upward signal source for two signal variants:

```json
{
  "id": "cz_sk_barrier",
  "destroy_time": 3,
  "explosion_resistance": 5,
  "no_occlusion": true,
  "properties": {
    "powered": "false"
  },
  "signal_source": true,
  "signal_above": "azd71,azd71_white_light"
}
```

Unqualified IDs in `signal_above` are resolved against the namespace of the block definition. Fully qualified IDs can be used when the target belongs to another namespace.

### Block-state properties

The current property registry supports:

- `facing`
- `horizontal_facing`
- `powered`
- `has_barrier`
- `dual_light_status`
- `triple_light_status`

The property name and default value must be valid for the registered Java property. JSON cannot define arbitrary new Java property types. Adding a new property type requires implementing and registering it in `BlockPropertyRegistry`.

## Validation and errors

Definitions are checked during startup. The loader rejects:

- Invalid namespaces or resource IDs.
- A definition whose `id` does not match its resource path.
- Duplicate block IDs across built-in and external packs.
- Unknown JSON fields.
- Missing or incorrectly typed required fields.
- Unknown block-state property names or invalid property defaults.
- Negative destroy time or explosion resistance.
- A signal source without a `signal_above` target list.
- Undefined environment variables or invalid `.crrcmeta` metadata.

A validation failure prevents successful block-definition loading. Check the startup log for the offending file and field.

## Startup, registry freeze, and reloads

NeoForge registers blocks before it loads a world's ordinary datapacks. A normal datapack therefore cannot introduce a new block registry entry. CRRC discovers its block-definition directories during mod initialization, before the relevant registry events, and registers blocks and block items through NeoForge's registry event system.

The lifecycle is:

1. Mod initialization discovers built-in and external definition files.
2. Each source's `.crrcmeta` environment is applied to its block-definition JSON.
3. Definitions are parsed and validated.
4. NeoForge registry events register the block and its block item.
5. The registries become fixed for the session.
6. The server starts and loads the behaviour repository.

**Block definitions are not reloadable.** A datapack `/reload` does not add, modify, or remove blocks, properties, or registry IDs. Restart the game/server after changing block definitions.

Removing a pack directory while the server is running does not unregister blocks already registered in that session. Existing block entities continue to refer to their registered block and block-entity types.

## Normal pack resources

External pack directories are also offered to the normal server-data and client-resource pack repositories. This lets one pack carry other data resources and visual assets alongside its block definitions.

For example, assets belong under:

- `assets/<namespace>/blockstates/`
- `assets/<namespace>/models/`
- `assets/<namespace>/textures/`
- `assets/<namespace>/lang/`

These resources use the normal resource/data pack lifecycle. They may reload independently, but a resource reload cannot change the block registry or the state properties declared at startup. Environment substitution is not applied to these vanilla-handled resources.

## Current built-in blocks

| Registry ID | Equipment |
|---|---|
| `create_realistic_railroad_crossings:polish_gate` | Polish railway crossing gate |
| `create_realistic_railroad_crossings:polish_gate_long` | Long Polish railway crossing gate |
| `create_realistic_railroad_crossings:polish_signal_with_cross` | Polish warning signal |
| `create_realistic_railroad_crossings:azd71` | AŽD71 signal |
| `create_realistic_railroad_crossings:azd71_white_light` | AŽD71 signal with white light |
| `create_realistic_railroad_crossings:cz_sk_barrier` | Czech/Slovak crossing barrier |

All registered blocks use the shared `BehaviourBlock` implementation and generic `BehaviourBlockEntity`. Their behaviour is configured separately from their block registration definitions.
