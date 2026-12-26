# Blocks and features

All registered blocks are declared in `src/main/block_definitions/*.json`. Gradle validates these files and generates the static `CRRCBlocks` registration class before Java compilation. Each definition controls the registry ID, vanilla block properties, state-property set and defaults, and optional redstone output wiring.

The runtime implementation is shared: `BehaviourBlock` provides FootLib rotation, generic block-entity creation, neighbour notifications, and optional signal output. All blocks use the single `BehaviourBlockEntity` type and the generic renderer. Block-specific runtime logic belongs in the corresponding behaviour JSON, not in a country-specific Java subclass.

## Block definition format

Example:

```json
{
  "id": "polish_gate",
  "destroy_time": 3,
  "explosion_resistance": 5,
  "no_occlusion": true,
  "properties": {
    "powered": "false"
  }
}
```

Supported state properties are currently `powered`, `has_barrier`, `dual_light_status`, and `triple_light_status`. Property defaults are strings matching the property's serialized value. Adding a new Minecraft state-property type requires registering its Java `Property` instance and default parser in `BlockPropertyRegistry`; JSON does not instantiate arbitrary Java property types.

Optional `signal_source` enables a generic redstone output adapter. `signal_above` names the block ID which must be directly above the source for it to emit power.

Run `./gradlew generateBlockDefinitions` to validate and generate registrations, or simply run a normal Gradle build (generation is wired into `compileJava`). New blocks remain statically registered with NeoForge; the JSON files are build inputs, not datapacks, and cannot register blocks after registry freeze.

## Current content

| Registry ID | Equipment |
|---|---|
| `polish_gate` | Polish railway crossing gate |
| `polish_gate_long` | Long Polish railway crossing gate |
| `polish_signal_with_cross_1` | Polish two-lamp signal, one crossbuck |
| `polish_signal_with_cross_2` | Polish two-lamp signal, two crossbucks |
| `azd71` | AŽD71 signal |
| `azd71_white_light` | AŽD71 signal with white light |
| `cz_sk_barrier` | Czech/Slovak barrier |

Models, textures, blockstate JSON, animations, rotation definitions, and behaviour definitions remain separate assets/resources. Their names continue to match the generated registry IDs.
