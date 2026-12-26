# Czech/Slovak railway equipment

## AŽD71 signal variants

The mod provides `azd71` and `azd71_white_light`. Both use the same generic behaviour block entity and renderer.
Their warning logic is defined in the corresponding JSON files under
`data/create_realistic_railroad_crossings/crrc_behaviours/`.

### Red warning lamps

When powered, the red lamps alternate in a 20-tick state-machine cycle. Removing power returns the red components to
OFF. The Czech/Slovak crossing sound plays at the beginning of each powered cycle.

### White positive lamp

The white-light variant has an independent 36-tick white-lamp state machine. Its light component is combined with the
red components by the registered `set_light_component` action. If red lamps are active while the white component is
ON, the renderer-compatible combined status is represented as DIM because the existing blockstate enum has no combined
red+white ON variants.

### Barrier detection

The AŽD71 behaviour checks the block directly below it and updates its `has_barrier` blockstate property when that
block is a `cz_sk_barrier`.

## Czech/Slovak barrier

The `cz_sk_barrier` block reads redstone through the shared `redstone_power` input and updates its `powered`
property through a state machine. It remains an upward-only redstone transmitter: it emits strength 15 toward the block
above only when powered and an AŽD71 block is directly above it.

Barrier animation and the former adjacent-barrier wait logic are not part of the current generic definitions.
