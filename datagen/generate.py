"""Generate the CRRC resources supported by MCDatagenPyCRRC.

Unsupported resources (OBJ loader models, animation definitions, language,
sounds and FootLib rotation data) intentionally remain static source resources.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path

from mc_datagen_py_crrc import (
    DatagenProject,
    Behaviour,
    State,
    StateMachine,
    Transition,
    blockstate,
    item_model,
    register_block,
)
from mc_datagen_py_crrc.advanced import RawCondition, RawStatement

from assets import BLOCKSTATES, ITEM_MODELS
from crrc_data import BLOCKS, BEHAVIOURS

NAMESPACE = "create_realistic_railroad_crossings"


def write_checked(path: Path, expected: dict) -> None:
    actual = json.loads(path.read_text(encoding="utf-8"))
    if actual != expected:
        raise RuntimeError(f"Generated JSON does not match the declared source data: {path}")


def generate(output: Path) -> None:
    project = DatagenProject(output, NAMESPACE)

    for block_id, definition in BLOCKS.items():
        signal_above = tuple(
            entry.strip()
            for entry in definition.get("signal_above", "").split(",")
            if entry.strip()
        )
        block = register_block(
            project,
            block_id,
            properties=definition["properties"],
            destroy_time=definition["destroy_time"],
            explosion_resistance=definition["explosion_resistance"],
            no_occlusion=definition["no_occlusion"],
            signal_source=definition.get("signal_source", False),
            signal_above=signal_above,
        )
        write_checked(
            output / "data" / NAMESPACE / "block_definitions" / f"{block_id}.json",
            block.to_json(),
        )

    for block_id, source in BLOCKSTATES.items():
        blockstate(project, block_id, source["variants"])
        write_checked(
            output / "assets" / NAMESPACE / "blockstates" / f"{block_id}.json",
            source,
        )

    for item_id, source in ITEM_MODELS.items():
        generated = item_model(
            project,
            item_id,
            parent=source["parent"],
            textures=source.get("textures"),
        )
        write_checked(
            output / "assets" / NAMESPACE / "models" / "item" / f"{item_id}.json",
            {"parent": source["parent"], **({"textures": source["textures"]} if source.get("textures") else {})},
        )

    for behaviour_id, source in BEHAVIOURS.items():
        machines = []
        for machine in source.get("state_machines", []):
            states = []
            for state in machine["states"]:
                transitions = [
                    Transition(
                        transition["target"],
                        RawCondition(transition["condition"]),
                        [RawStatement(action) for action in transition.get("actions", [])],
                        transition.get("timeout_ticks"),
                    )
                    for transition in state.get("transitions", [])
                ]
                states.append(State(state["id"], transitions))
            machines.append(StateMachine(machine["id"], machine["initial_state"], states))

        behaviour = Behaviour(
            source["id"],
            on_tick=[RawStatement(statement) for statement in source.get("on_tick", [])],
            on_neighbour_changed=[
                RawStatement(statement)
                for statement in source.get("on_neighbour_changed", [])
            ],
            state_machines=machines,
        )
        behaviour.write(project)
        write_checked(
            output / "data" / NAMESPACE / "crrc_behaviours" / f"{source['id'].split(':', 1)[1]}.json",
            behaviour.to_json(),
        )

    metadata = output / ".crrcmeta"
    if not metadata.is_file():
        raise RuntimeError("MCDatagenPyCRRC did not emit .crrcmeta")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    generate(args.output.resolve())


if __name__ == "__main__":
    main()
