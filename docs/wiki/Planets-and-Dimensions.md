# Planets and dimensions

A planet that players can land on needs a celestial body file and a Minecraft dimension. The body's `world` field names the dimension.

The example, Andromeda Prime, is a flat world orbiting the star Alpheratz.

## Files

```text
data/galacticraft-test/
  galacticraft/galaxy/andromeda.json
  galacticraft/celestial_body/alpheratz.json
  galacticraft/celestial_body/andromeda_prime.json
  galacticraft/spaceflight/alpheratz.json
  galacticraft/spaceflight/andromeda_prime.json
  dimension_type/andromeda_prime.json
  dimension/andromeda_prime.json
```

[Galaxies and star systems](Galaxies-and-Star-Systems) covers the galaxy and star files, and [physical spaceflight](Physical-Spaceflight) covers the `spaceflight` files.

## 1. Define the planet

`data/galacticraft-test/galacticraft/celestial_body/andromeda_prime.json`

[andromeda_prime.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/celestial_body/andromeda_prime.json)

```json
{
  "type": "galacticraft:planet",
  "config": {
    "parent": "galacticraft-test:alpheratz",
    "access_weight": 4,
    "atmosphere": {
      "composition": {
        "galacticraft:argon": 19000.0,
        "galacticraft:carbon_dioxide": 949000.0,
        "galacticraft:carbon_monoxide": 800.0,
        "galacticraft:nitrogen": 26000.0,
        "galacticraft:oxygen": 1400.0
      },
      "pressure": 0.006,
      "temperature": -63.0
    },
    "celestial_handler": "galacticraft:default",
    "day_length": 24600,
    "day_temperature": 20,
    "description": {
      "text": "Example tier 4 planet; only a rocket with tier 4 parts gets here."
    },
    "display": {
      "type": "galacticraft:icon",
      "config": {
        "height": 16,
        "scale": 1.0,
        "texture": "galacticraft:textures/gui/celestialbodies/neptune.png",
        "u": 0,
        "v": 0,
        "width": 16
      }
    },
    "gravity": 0.38,
    "name": {
      "text": "Andromeda Prime"
    },
    "night_temperature": -73,
    "position": {
      "type": "galacticraft:orbital",
      "config": {
        "distance": 1.0,
        "orbit_time": 1.8811609745025635,
        "phase_shift": 0.16670000553131104,
        "planet": true
      }
    },
    "ring": {
      "type": "galacticraft:default",
      "config": {}
    },
    "sky": {
      "sky_color": 2754629,
      "fog_color": 1706540,
      "sun_size": 3.0,
      "star_brightness": 0.8
    },
    "teleporter": "galacticraft:lander",
    "world": "galacticraft-test:andromeda_prime"
  }
}
```

## Planet fields

| Field | Required/default | Meaning |
| --- | --- | --- |
| `name`, `description` | Required | Text components used by the map and UI. |
| `parent` | Optional | The star or planet it orbits. |
| `position` | Required | Map position; usually an orbital position for a planet. |
| `display` | Required | Map display settings. |
| `ring` | Required | Ring display settings. |
| `world` | Required | Minecraft dimension ID. |
| `teleporter` | Required | [How players arrive](#arrival). |
| `atmosphere` | Required | Gas `composition`, `temperature`, and `pressure`. |
| `gravity` | Required | Gravity compared with Earth, which is 1. |
| `celestial_handler` | Required | `galacticraft:default` or `galacticraft:overworld`. |
| `access_weight` | Required | Weight checked by rocket travel predicates. |
| `day_temperature`, `night_temperature` | Required | Temperature players feel by day and by night, in °C. |
| `day_length` | Required | Day length in game ticks. |
| `satellite_recipe` | Optional | [Station-building recipe](#allow-space-stations). Without one, the planet cannot have stations. |
| `sky` | Optional | [Sky colors, sun size, and effects](Skies-and-Hazards). |

Gases are in parts per million and pressure is in atmospheres. Players can breathe when `oxygen / 1000000 * pressure` is above 0.195 and below 0.235. For Prime that is 1400 / 1000000 * 0.006, so they need oxygen gear.

### Allow space stations

Add a `satellite_recipe` to the planet's `config`:

```json
"satellite_recipe": {
  "ingredients": [
    { "count": 16, "ingredient": { "tag": "c:ingots/aluminum" } },
    { "count": 1, "ingredient": { "item": "galacticraft:advanced_wafer" } }
  ]
}
```

To allow stations at a stock planet, copy its [body file](https://github.com/ColinVaughn/Galacticraft-1.21.1/tree/main/fabric/src/main/generated/data/galacticraft/galacticraft/celestial_body) to the same path in your datapack (`data/galacticraft/galacticraft/celestial_body/mars.json` for Mars) and add the recipe. Reopen the world afterwards. On a server, only the server needs the datapack.

The planet below the station is drawn with the texture from its [flight entry](Physical-Spaceflight). Without one, nothing is drawn there.

The `space_station_allowed_bodies` config option can only take planets away. If the list is empty, every planet with a recipe is allowed.

## 2. Define the dimension type

`data/galacticraft-test/dimension_type/andromeda_prime.json`

[andromeda_prime.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/dimension_type/andromeda_prime.json)

```json
{
  "ambient_light": 0.1,
  "bed_works": true,
  "coordinate_scale": 1.0,
  "effects": "galacticraft:space",
  "has_ceiling": false,
  "has_raids": false,
  "has_skylight": true,
  "height": 384,
  "infiniburn": "#minecraft:infiniburn_overworld",
  "logical_height": 384,
  "min_y": -32,
  "monster_spawn_block_light_limit": 0,
  "monster_spawn_light_level": {
    "type": "minecraft:uniform",
    "max_inclusive": 7,
    "min_inclusive": 0
  },
  "natural": false,
  "piglin_safe": false,
  "respawn_anchor_works": false,
  "ultrawarm": false
}
```

`"effects": "galacticraft:space"` makes the game use the planet's `sky` settings.

## 3. Define the terrain

`data/galacticraft-test/dimension/andromeda_prime.json`

[andromeda_prime.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/dimension/andromeda_prime.json)

```json
{
  "type": "galacticraft-test:andromeda_prime",
  "generator": {
    "type": "minecraft:flat",
    "settings": {
      "biome": "minecraft:plains",
      "lakes": false,
      "features": false,
      "structure_overrides": [],
      "layers": [
        {
          "block": "minecraft:bedrock",
          "height": 1
        },
        {
          "block": "minecraft:end_stone",
          "height": 4
        }
      ]
    }
  }
}
```

`type` is the dimension type from step 2. For generated terrain instead of a flat world, start from the stock [Mars dimension](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/resources/data/galacticraft/dimension/mars.json). It also needs the noise settings and biomes that it names.

## Arrival

Prime's `teleporter` is `galacticraft:lander`, so players arrive in a lander as they do on the Moon. The others are `galacticraft:direct`, `galacticraft:overworld` and `galacticraft:jupiter`. The Jupiter one turns away players who do not carry an Atmospheric Entry Shield.

`celestial_handler` decides where the parachest appears and whether the player gets a parachute.
