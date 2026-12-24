# Physical spaceflight

A flight entry gives a celestial body a place in space, where rockets can fly to it. The skies of other planets in the system use the same entry. The files go in `data/<namespace>/galacticraft/spaceflight/`.

The map does not use these files. It uses each body's `position` field.

## Star entry

`data/galacticraft-test/galacticraft/spaceflight/alpheratz.json`

[alpheratz.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/spaceflight/alpheratz.json)

```json
{
  "body": "galacticraft-test:alpheratz",
  "center": [
    60000,
    1024,
    0
  ],
  "radius": 1200,
  "sky_radius": 50,
  "texture": "galacticraft:textures/environment/solar_system/sun.png",
  "rotation_period": 25
}
```

## Planet entry

`data/galacticraft-test/galacticraft/spaceflight/andromeda_prime.json`

[andromeda_prime.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/spaceflight/andromeda_prime.json)

```json
{
  "body": "galacticraft-test:andromeda_prime",
  "center": [
    68000,
    1024,
    2000
  ],
  "radius": 60,
  "texture": "galacticraft:textures/environment/solar_system/mars.png",
  "rotation_period": 1.025,
  "axial_tilt": 20
}
```

## Fields

| Field | Required/default | Meaning |
| --- | --- | --- |
| `body` | Required | Celestial-body ID. |
| `center` | Required | `[x, y, z]` in the space dimension. Each number must be between -29000000 and 29000000. |
| `radius` | Required, 1-1000000 | Half the width of the planet, which is drawn as a cube. Also sets how close a rocket gets before it enters the atmosphere. |
| `texture` | Required | Texture path, including `.png`. |
| `rotation_period` | `0`, range 0-1000000000 | Length of one turn, in days of 24000 ticks. 0 stops it turning. |
| `axial_tilt` | `0`, range -360 to 360 | Spin-axis tilt in degrees. |
| `phase` | `0`, range -360 to 360 | Starting rotation in degrees. |
| `sky_radius` | `42`, range 0.01-1000000 | For stars: size in planet skies, multiplied by half of that planet's `sun_size`. |

## Place a system

Every system shares one space dimension, so keep yours clear of the [stock bodies](https://github.com/ColinVaughn/Galacticraft-1.21.1/tree/main/fabric/src/main/generated/data/galacticraft/galacticraft/spaceflight). The Sun is at -8000, 1024, 0.

A body whose type cannot be landed on, such as a star, is drawn but cannot be entered. If `body` names something that does not exist, the entry is skipped.

## In the sky

A planet's sky shows its star and the other planets that lead to the same star through `parent`, as long as they have flight entries. If the planet has an entry but its star does not, the sky shows the Sun. If the planet itself has no entry, the sky shows the ordinary Minecraft sun.
