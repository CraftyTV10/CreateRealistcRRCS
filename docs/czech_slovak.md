# Czech/Slovak railway equipment

## AŽD71 signal variants

The mod provides two AŽD71 blocks:

- `azd71`: alternating red warning lamps.
- `azd71_white_light`: alternating red warning lamps plus a white positive signal lamp.

Both variants use the same signal controller. The white-light cycle is only used by the white-light variant.

### Redstone input

The AŽD71 signal checks for neighboring redstone power. Receiving power starts the warning cycle. Removing power does
not immediately return the signal to idle if adjacent Czech/Slovak barriers are still lowering or raising: the signal
waits until every adjacent barrier reports that it is fully raised.

### Red warning lamps

The red cycle lasts 20 ticks (1,000 ms).

| Cycle tick      | Left red | Right red |
|-----------------|----------|-----------|
| 0, first cycle  | DIM      | OFF       |
| 0, later cycles | DIM      | DIM       |
| 1–7             | ON       | OFF       |
| 8–9             | DIM      | OFF       |
| 10              | OFF      | DIM       |
| 11–17           | OFF      | ON        |
| 18–19           | OFF      | DIM       |

The red warning sound is played at the start of each 20-tick cycle while the warning is active.

### White positive lamp

The white cycle lasts 36 ticks (1,800 ms) and runs while the signal is idle.

| Cycle ticks | White lamp |
|-------------|------------|
| 0–1         | DIM        |
| 2–15        | ON         |
| 16–17       | DIM        |
| 18–35       | OFF        |

The white lamp remains off on the AŽD71 variant without a white lamp.

### Mode transitions

When redstone power starts the warning, the white lamp (if present) fades to DIM during the first two transition ticks
while the red warning begins.

When redstone power is removed, the signal waits for all adjacent barriers to finish raising. It then fades the active
red lamp(s) and white lamp through a short DIM transition before returning to the idle white cycle.

## Czech/Slovak barrier

The `cz_sk_barrier` block is a rotatable, animated block controlled by redstone.

### Redstone input and output

The barrier reads neighboring redstone power and stores it in its `powered` blockstate property.

It also acts as a conditional, upward-only redstone transmitter:

- It only emits a signal when powered.
- It only emits toward the block above it.
- It only emits when an AŽD71 block is directly above it.
- It emits strength 15 under those conditions.

This lets a barrier pass its received redstone signal upward to the AŽD71 signal mounted directly above it without
acting as a general-purpose redstone source.

### Barrier animations

The barrier uses these FootLib animation resource names:

| Powered state | Animation |
|---------------|-----------|
| Powered       | `close`   |
| Unpowered     | `open`    |

After a successful animation start, the controller enforces a 125-tick minimum interval before starting another
animation. If the animation resource is missing, redstone control continues but the animation cannot play.

The AŽD71 signal checks adjacent barriers in all six directions. If any adjacent barrier has not finished raising, the
signal remains in its warning state.
