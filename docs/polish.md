# Polish railway equipment

## Crossing gates

The mod provides two gate blocks:

- `polish_gate`
- `polish_gate_long`

Both are rotatable, animated blocks and respond to redstone power.

### Redstone behavior

The gate reads neighboring redstone power:

- Unpowered (`powered=false`): open/default state.
- Powered (`powered=true`): closed state.

The gate block entity plays the corresponding FootLib animation when its requested state changes. Both variants use the
same animation names but have separate animation resources because their model geometry differs.

| Requested state | Animation resource name |
|-----------------|-------------------------|
| Close           | `zamykanie`             |
| Open            | `otwarcie`              |

After successfully starting an animation, the block entity waits at least 100 game ticks before starting another
animation. Changes received during that cooldown are retained as the pending requested state.

Animation resources must be supplied in the format expected by FootLib. If an animation cannot be started, the gate's
redstone state still updates, but the animation will not play.

## Warning signals

The mod provides two variants:

- `polish_signal_with_cross_1`: single crossbuck.
- `polish_signal_with_cross_2`: dual crossbucks.

Both variants use the same two-lamp red warning controller.

### Redstone behavior

A signal starts flashing when it receives redstone power from a neighboring block. When power is removed, both red lamps
turn off and the sound loop stops.

### Lamp cycle

The complete cycle is 20 game ticks (1 second at 20 ticks per second).

| Cycle tick | Left lamp | Right lamp |
|------------|-----------|------------|
| 1          | DIM       | OFF        |
| 2–8        | ON        | OFF        |
| 9          | DIM       | OFF        |
| 10         | OFF       | OFF        |
| 11         | OFF       | DIM        |
| 12–18      | OFF       | ON         |
| 19         | OFF       | DIM        |
| 20         | OFF       | OFF        |

The signal plays its Polish crossing sound at the beginning of each powered cycle.

### Rotation

The Polish gates and warning signals inherit FootLib's rotatable-block behavior. Their orientation is stored by the
block entity and used by their custom renderer.
