# Technical notes

## Runtime requirements

The project targets Minecraft 1.21.1 on NeoForge. FootLib provides the rotatable block and animated block-entity base
classes used by the implemented equipment.

The mod also declares Create and JEI as dependencies. The current JEI plugin is a registration stub; it does not yet add
custom categories or displays.

## Block entities and rendering

The Polish gates, Polish warning signals, AŽD71 signals, and Czech/Slovak barrier use block entities and custom
block-entity renderers.

Their model rendering is not equivalent to a simple vanilla cube model. Item models for these blocks must be checked
independently from their in-world renderer. In particular, an OBJ-based AŽD71 model needs an item model that references
a compatible block model/model loader; a generated flat item texture does not reproduce the OBJ geometry.

## AŽD71 material tint indices

The AŽD71 renderer expects these material tint indices:

| Tint index | Material       |
|------------|----------------|
| 0          | Left red lamp  |
| 1          | Right red lamp |
| 2          | White lamp     |

The active blockstate selects the light level, and the renderer applies the matching tint.

## Polish signal tint indices

The Polish warning signal renderer expects tint indices 0 and 1 for the left and right red lamps.

## Resource naming

Sound event registry IDs and sound resource names must match the keys in
`assets/create_realistic_railroad_crossings/sounds.json`. The corresponding OGG files belong under
`assets/create_realistic_railroad_crossings/sounds/`.

FootLib animation names are referenced by the block entities and must match the animation names in their animation
resources exactly.
