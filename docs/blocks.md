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

Supported state properties are currently `powered`, `has_barrier`, `crossbuck_count`, `dual_light_status`, and `triple_light_status`. Property defaults are strings matching the property's serialized value. `crossbuck_count` is an integer property limited to `1` or `2`. Adding a new Minecraft state-property type requires registering its Java `Property` instance and default parser in `BlockPropertyRegistry`; JSON does not instantiate arbitrary Java property types.

The Polish signal with crossbucks is registered once as `polish_signal_with_cross`. Its default `crossbuck_count=1` selects the single-crossbuck model; `crossbuck_count=2` selects the double-crossbuck model. Use the dedicated Crossbuck Wrench on the block to toggle between the two states. The wrench does not alter `dual_light_status`.

Optional `signal_source` enables a generic redstone output adapter. `signal_above` accepts a comma-separated list of block IDs which may be directly above the source to receive its output. IDs without a namespace use this mod's namespace. The source emits toward the block above only while its `powered` property is true. The Czech/Slovak barrier targets both `azd71` and `azd71_white_light`; either AŽD71 variant therefore receives the barrier's transmitted signal when placed directly on its top face. AŽD71 blocks also continue to read ordinary neighbour redstone power from any side through the `redstone_power` input.

Run `./gradlew generateBlockDefinitions` to validate and generate registrations, or simply run a normal Gradle build (generation is wired into `compileJava`). New blocks remain statically registered with NeoForge; the JSON files are build inputs, not datapacks, and cannot register blocks after registry freeze.

## Current content

| Registry ID | Equipment |
|---|---|
| `polish_gate` | Polish railway crossing gate |
| `polish_gate_long` | Long Polish railway crossing gate |
| `polish_signal_with_cross` | Polish two-lamp signal; crossbuck count selectable with the Crossbuck Wrench |
| `azd71` | AŽD71 signal |
| `azd71_white_light` | AŽD71 signal with white light |
| `cz_sk_barrier` | Czech/Slovak barrier |

Models and textures for both crossbuck configurations remain separate assets and are selected by the combined blockstate JSON. Animations, rotation definitions, and behaviour definitions remain separate resources.
