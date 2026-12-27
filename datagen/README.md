# CRRC resource datagen

This directory contains the Python-authored source definitions and generator for
resources supported by [MCDatagenPyCRRC](https://github.com/Footdablit2310/MCDatagenPyCRRC).

## Running

The Gradle resource-processing tasks run the generator automatically:

```sh
./gradlew processResources
```

If the project virtual environment is at `.venv`, Gradle uses
`.venv/bin/python`. Override the interpreter with either
`-PdatagenPython=/path/to/python` or `DATAGEN_PYTHON=/path/to/python`.

The generator writes to `build/generated/resources/crrc`; Gradle includes that
directory in the main resource set. It also emits the root `.crrcmeta` required
by the CRRC runtime.

## Generated resources

- CRRC block definitions
- CRRC behaviours (using the module's raw-node API to preserve the existing CODEC data)
- Vanilla blockstates
- Vanilla item models

## Intentionally static resources

The module does not currently provide generators for these resource formats,
so they remain in `src/main/resources` and are not rewritten:

- OBJ loader block models
- Animation definitions
- Language and sound definitions
- FootLib rotation definitions
- OBJ, MTL, PNG, OGG and other binary resources

The generator uses only APIs already provided by MCDatagenPyCRRC. It does not
extend that module or change the Java-side resource format.
