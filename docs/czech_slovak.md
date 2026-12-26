# Czech/Slovak railway equipment

## AŽD71 signal variants

The mod provides `azd71` and `azd71_white_light`. Both use the generic behaviour block entity and renderer. Their
warning logic is defined in JSON under `data/create_realistic_railroad_crossings/crrc_behaviours/`.

### Red warning lamps

When powered, the red lamps alternate in a 20-tick state-machine cycle. The Czech/Slovak crossing sound plays at the
start of each powered cycle. When redstone is removed, the signal continues warning until every adjacent
`cz_sk_barrier` reports its powered state as false.

### White positive lamp

The white-light variant has an independent 36-tick white-lamp state machine. Its light component is combined with the
red components by the registered `set_light_component` action. If red lamps are active while the white component is
ON, the existing combined-status enum represents the white lamp as DIM because it has no combined red+white ON values.

### Barrier detection

The AŽD71 behaviour checks the block directly below it and updates its `has_barrier` blockstate property when that
block is a `cz_sk_barrier`.

## Czech/Slovak barrier

The `cz_sk_barrier` block uses a four-state machine:

- `open` waits for redstone and starts `close`.
- `closing` lasts 125 game ticks.
- `closed` waits for redstone removal and starts `open`.
- `opening` lasts 125 game ticks, then clears `powered`.

Keeping `powered` true throughout the opening animation lets adjacent AŽD71 signals wait until the barrier is fully
raised. The block remains an upward-only redstone transmitter and emits strength 15 only when powered with an AŽD71
block directly above it.
