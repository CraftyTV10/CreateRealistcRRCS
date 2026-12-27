# Developer Documentation

## Dependencies

The project relies on the following dependencies:

- **NeoForge** – The mod loader used by the project.
- **Create** – The core mod that this project extends.
- **JEI (Just Enough Items)** – Provides an improved recipe browsing and item lookup experience.
- **FootLib** – A utility library used throughout the project to provide shared functionality and simplify development.

  [FootLib source code](https://github.com/Footdablit2310/FootLib)

### Development Tools

The following tools are required to build and develop the project:

- **Java 21** – Required for compiling and running the mod.
- **Gradle 9.2.1 or newer** – Used for project configuration, dependency management, and building.
- **Python 3.13** – Used for resource generation.
- **MCDatagenPyCRRC** – Python datagen library used to generate supported JSON resources.
- **A Linux based system** - All developer scripts are strictly configured against Linux including Gradle.

  [MCDatagenPyCRRC on PyPI](https://pypi.org/project/mc-datagen-py-crrc/)

## Python Datagen

The project uses [MCDatagenPyCRRC](https://github.com/Footdablit2310/MCDatagenPyCRRC) to generate supported resources from Python definitions instead of maintaining those JSON files manually.

The datagen implementation is located in:

```text
datagen/
├── generate.py
├── assets.py
├── crrc_data.py
└── README.md
```

- `generate.py` – Main resource generation script.
- `assets.py` – Definitions for supported asset resources, including blockstates and item models.
- `crrc_data.py` – Definitions for block registrations and CRRC behaviours.
- `README.md` – Documentation for the datagen implementation.

### Setting Up the Python Environment

It is recommended to use a Python virtual environment to keep development dependencies isolated.

Create the environment:

```bash
python3.13 -m venv .venv
```

Activate it:

```bash
source .venv/bin/activate
```

Install MCDatagenPyCRRC from PyPI:

```bash
pip install mc-datagen-py-crrc
```

### Running Datagen Manually

From the project root, run:

```bash
python datagen/generate.py
```

By default, generated resources are written to:

```text
build/generated/resources/crrc/
```

When the output directory is not explicitly specified, the generator prints a warning and uses this default location.

You can override the output directory with:

```bash
python datagen/generate.py --output path/to/output
```

### Gradle Integration

Datagen is integrated into the Gradle build process through the `generateCrrcResources` task.

To run generation separately:

```bash
./gradlew generateCrrcResources
```

The generated resources are automatically included in the main resource source set. The `processResources` task depends on resource generation, meaning that running a normal build automatically executes datagen first.

You do not need to run the Python generator manually when building the project.

## Building from Source

To build the project from source, you need Java 21, Gradle 9.2.1 or newer, and Python 3.13.

### Build Instructions

1. Install Java 21, Gradle 9.2.1 or newer, and Python 3.13.
2. Open a terminal in the project's root directory.
3. Generate the Gradle wrapper if it does not already exist:

   ```bash
   gradle wrapper
   ```

4. Make the Gradle wrapper executable:

   ```bash
   chmod +x gradlew
   ```

5. Set up the Python environment and install MCDatagenPyCRRC as described in the Python Datagen section.

6. Build the project:

   ```bash
   ./gradlew build
   ```

Gradle automatically invokes the Python generator before processing resources.

### Build Artifacts

After a successful build, the compiled JAR files can be found in:

```text
build/libs/
```

The corresponding checksums are generated in:

```text
build/libs/checksums/
```
