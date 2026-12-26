# Polish railway equipment

## Crossing gates

The mod provides `polish_gate` and `polish_gate_long`. Both use the shared behaviour block entity and a four-state
machine:

- `open` waits for redstone and starts `zamykanie`.
- `closing` holds for 100 game ticks.
- `closed` waits for redstone removal and starts `otwarcie`.
- `opening` holds for 100 game ticks before accepting the next request.

This preserves the minimum animation interval while keeping timing and transitions in JSON. Both variants use the same
animation names but separate FootLib animation resources for their different model geometry.

## Warning signals

The two crossbuck variants use the same data-driven 20-tick red-lamp cycle:

| Cycle tick | Left lamp | Right lamp |
|---|---|---|
| 1 | DIM | OFF |
| 2–8 | ON | OFF |
| 9 | DIM | OFF |
| 10 | OFF | OFF |
| 11 | OFF | DIM |
| 12–18 | OFF | ON |
| 19 | OFF | DIM |
| 20 | OFF | OFF |

The signal returns to BOTH_OFF when redstone is removed. The crossing sound plays at the start of each powered cycle.
Lamp tint is selected by the generic block-colour handler from the light-status blockstate.

## Rotation

The blocks use FootLib's rotatable base and generic animated block-entity renderer.
