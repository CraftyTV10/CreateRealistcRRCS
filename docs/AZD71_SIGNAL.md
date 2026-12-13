# AŽD71 signal light control

The AŽD71 block entity controls the two alternating red warning lamps and, on
the `azd71_white_light` block variant, the white positive signal lamp.

## Blockstate

`triple_light_status` describes the complete visible state of all three lamps.
The same enum is used by both AŽD71 block variants. The variant without a white
lamp never selects a white-on or white-dim state.

The status values are:

- `LEFT_LIGHT_ON`, `LEFT_LIGHT_DIM`
- `RIGHT_LIGHT_ON`, `RIGHT_LIGHT_DIM`
- `BOTH_ON`, `BOTH_DIM`
- `WHITE_LIGHT_ON`, `WHITE_LIGHT_DIM`
- `LEFT_WHITE_DIM`, `RIGHT_WHITE_DIM`
- `LEFT_ON_WHITE_DIM`, `RIGHT_ON_WHITE_DIM`
- `BOTH_WHITE_DIM`
- `ALL_OFF`

`ALL_OFF` is the one state in which all three lamps are off. There is no
separate white-off or red-off duplicate state.

## Red warning cycle

The red cycle is 20 ticks (1,000 ms). Its first cycle starts with the left lamp
rising while the right lamp remains off. On later cycle boundaries, both lamps
are DIM for the cross-cycle handover.

| Cycle tick | Left red | Right red |
| --- | --- | --- |
| 0, first cycle | DIM | OFF |
| 0, later cycles | DIM | DIM |
| 1–7 | ON | OFF |
| 8–9 | DIM | OFF |
| 10 | OFF | DIM |
| 11–17 | OFF | ON |
| 18–19 | OFF | DIM |

## White positive cycle

The white cycle is 36 ticks (1,800 ms):

| Cycle ticks | White |
| --- | --- |
| 0–1 | DIM |
| 2–15 | ON |
| 16–17 | DIM |
| 18–35 | OFF |

The white cycle runs only while the crossing is idle and the white-light block
variant is installed.

## Mode transitions

### White to red

A redstone signal at the AŽD71 block starts the warning cycle immediately.
If the white lamp was lit, it is held at DIM for ticks 0 and 1 while the red
cycle advances from tick 0 to tick 1. The states are:

| Transition tick | White | Left red | Right red |
| --- | --- | --- | --- |
| 0 | DIM | DIM | OFF |
| 1 | DIM | ON | OFF |
| 2 | OFF | ON | OFF |

If the white lamp was already OFF, it stays OFF and the red cycle still starts
at tick 0.

### Red to white

When the redstone signal clears, the red warning remains active until every
adjacent Czech/Slovak barrier reports that its opening animation has finished.
Then the white cycle starts at tick 0. For the currently active red lamp, the
two transition ticks are DIM; the white lamp is DIM at the same time:

| Transition tick | Active red | Other red | White |
| --- | --- | --- | --- |
| 0 | DIM | OFF | DIM |
| 1 | DIM | OFF | DIM |
| 2 | OFF | OFF | ON |

If no barrier is adjacent, the white transition begins as soon as the redstone
signal clears.

## Rendering

The AŽD71 renderer expects tint indices 0, 1, and 2 to identify the left red,
right red, and white lamp materials respectively. The blockstate supplies the
brightness level; the renderer applies the corresponding tint.
