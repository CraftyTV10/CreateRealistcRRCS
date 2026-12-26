# Polish railway equipment

## Crossing gates

The mod provides two gate blocks: `polish_gate` and `polish_gate_long`.

Both use the shared `BehaviourBlockEntity`. Their behaviour is defined in
`data/create_realistic_railroad_crossings/crrc_behaviours/polish_gate*.json`, not in a country-specific Java block entity.

- Unpowered: the state machine is in `open`.
- Powered: it transitions to `closed` and starts `zamykanie`.
- When power is removed: it transitions to `open` and starts `otwarcie`.

Both variants share animation names and retain separate FootLib animation resources for their different model geometry.
There is currently no animation cooldown or pending-request queue in the generic engine.

## Warning signals

The mod provides `polish_signal_with_cross_1` and `polish_signal_with_cross_2`. Both use the same data-driven
20-tick red-lamp cycle:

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

The signal stops and returns to BOTH_OFF when redstone power is removed. The crossing sound is played at the start of
each powered cycle. Lamp tint is selected by the generic block-colour handler from the light-status blockstate.

## Rotation

The blocks use FootLib's rotatable base and generic animated block-entity renderer.
