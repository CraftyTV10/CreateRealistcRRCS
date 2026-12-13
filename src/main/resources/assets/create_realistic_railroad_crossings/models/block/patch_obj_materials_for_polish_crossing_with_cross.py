#!/usr/bin/env python3
"""
Patch a Blockbench-exported OBJ so objects reference clean material names.

Material names are used for NeoForge tinting and texture lookup through
the existing MTL file.

The MTL is never read or modified. FootLib animation metadata remains
untouched.
"""

from pathlib import Path
import sys

# Resolve paths relative to this script's folder (models/block/)
BASE_DIR = Path(__file__).resolve().parent

# ----------------------------- CONFIG -----------------------------

INPUT_OBJ = BASE_DIR / "azd71_withoutwhitelight_withbarrier_old.obj"
OUTPUT_OBJ = BASE_DIR / "azd71_withoutwhitelight_withbarrier.obj"

# Lowercase OBJ object name -> material name for 'usemtl'
MATERIAL_FOR_OBJECT = {
    "light_left": "light_left",    # Index 0
    "light_right": "light_right",  # Index 1
}

# Fallback material for all other objects
DEFAULT_MATERIAL = "housing"

# -------------------------------------------------------------------


def main():
    if not INPUT_OBJ.is_file():
        raise FileNotFoundError(f"Input OBJ not found: {INPUT_OBJ}")

    with INPUT_OBJ.open("r", encoding="utf-8", errors="replace") as file:
        lines = file.read().splitlines()

    output_lines = []
    current_object = None
    replaced_lights = 0
    replaced_defaults = 0

    for line in lines:
        stripped = line.strip()

        if stripped.startswith("o "):
            current_object = stripped[2:].strip().lower()
            output_lines.append(line)
            continue

        if stripped.startswith("usemtl "):
            original_material = stripped[7:].strip()

            if current_object in MATERIAL_FOR_OBJECT:
                new_material = MATERIAL_FOR_OBJECT[current_object]
                replaced_lights += 1
            else:
                new_material = DEFAULT_MATERIAL
                replaced_defaults += 1

            print(
                f"  [{current_object or '<unnamed>'}] "
                f"{original_material} -> {new_material}"
            )

            output_lines.append(f"usemtl {new_material}")
            continue

        # Preserve every other OBJ line, including mtllib.
        output_lines.append(line)

    missing_objects = (
        set(MATERIAL_FOR_OBJECT)
        - {
            line[2:].strip().lower()
            for line in lines
            if line.strip().startswith("o ")
        }
    )

    if missing_objects:
        print(
            "WARNING: These configured objects were not found: "
            + ", ".join(sorted(missing_objects)),
            file=sys.stderr,
        )

    if replaced_lights != len(MATERIAL_FOR_OBJECT):
        print(
            f"WARNING: Replaced {replaced_lights} light material "
            f"references; expected {len(MATERIAL_FOR_OBJECT)}.",
            file=sys.stderr,
        )

    # Write using Unix LF line endings.
    with OUTPUT_OBJ.open("w", encoding="utf-8", newline="\n") as file:
        file.write("\n".join(output_lines) + "\n")

    print(
        f"\nDone: wrote {OUTPUT_OBJ.name}\n"
        f"Light material references: {replaced_lights}\n"
        f"Default material references: {replaced_defaults}\n"
        f"MTL files modified: 0"
    )


if __name__ == "__main__":
    main()
