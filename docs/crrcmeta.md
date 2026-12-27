# CRRC metadata: `.crrcmeta`

CRRC-handled data packs use a JSON metadata file named `.crrcmeta` at the **root of the pack**. The extension is custom, but the file contents are ordinary JSON.

The file declares a namespace string and optional environment variables that can be substituted into CRRC-handled JSON resources. The current reader validates the namespace field, but resource namespaces and registry IDs are still taken from their actual resource paths; the metadata value does not rewrite or override them.

## Format

The required fields are:

| Field | Type | Description |
|---|---|---|
| `format_version` | integer | Metadata schema version. The current Java reader accepts exactly `1`. |
| `namespace` | string | Pack namespace. Must be a valid Minecraft resource namespace. |

The optional field is:

| Field | Type | Description |
|---|---|---|
| `environment` | object | Map of variable names to string values. Defaults to an empty environment when omitted. |

Example:

```json
{
  "format_version": 1,
  "namespace": "my_railway",
  "environment": {
    "MOD_ID": "my_railway",
    "SIGNAL_PATH": "warning_signal"
  }
}
```

A pack with no variables can omit `environment` entirely:

```json
{
  "format_version": 1,
  "namespace": "my_railway"
}
```

Variable names must match `[A-Za-z_][A-Za-z0-9_]*`. Values must be strings. Unknown metadata fields and unsupported format versions are rejected.

## Variable substitution

Use `${NAME}` in JSON **string values**:

```json
{
  "id": "${SIGNAL_PATH}",
  "properties": {
    "powered": "false"
  }
}
```

Given the example environment above, the string becomes `warning_signal`.

Substitution is recursive through JSON objects and arrays, but it affects string values only:

- Object keys are unchanged.
- Numbers, booleans, and null values are unchanged.
- Every referenced variable must exist. An undefined variable causes the CRRC resource to fail to load.
- Replacement values are inserted as string content; they are not parsed again as a second template.

### Scope

The current CRRC-handled resource folders are:

- `data/<namespace>/block_definitions/`
- `data/<namespace>/crrc_behaviours/`

Vanilla-handled resources such as recipes, loot tables, tags, models, blockstates, textures, and language files are not processed for variables. Their contents remain under Minecraft's normal resource/data handling.

## Where the file is required

- **External block packs:** place `.crrcmeta` directly inside each directory under `config/create_realistic_railroad_crossings/blockpacks/<pack_name>/`. The loader reads its environment before parsing that pack's block definitions.
- **Behaviour datapacks:** place `.crrcmeta` at the datapack root whenever the pack supplies files under `data/<namespace>/crrc_behaviours/`. The server associates each behaviour resource with the pack that supplied it.
- **Built-in mod resources:** the mod's root resources include `.crrcmeta` when built-in block definitions are present.

A selected datapack that contains no CRRC behaviour resources does not need `.crrcmeta`.

## Python generation

MCDatagenPy creates the root file automatically when it writes CRRC-handled data. Supply variables through `DatagenProject`:

```python
from mc_datagen_py_crrc import DatagenProject, Behaviour

project = DatagenProject(
    "src/main/resources",
    "my_railway",
    environment={
        "MOD_ID": "my_railway",
        "SIGNAL_PATH": "warning_signal",
    },
)

# Writing a behaviour or block definition also ensures root .crrcmeta exists.
```

See the [MCDatagenPy README](https://github.com/Footdablit2310/MCDatagenPyCRRC#crrc-datapack-metadata) for the Python API and validation command.
