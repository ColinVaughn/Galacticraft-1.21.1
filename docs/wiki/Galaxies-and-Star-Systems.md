# Galaxies and star systems

A star names its galaxy, and a planet names its star. There is no separate file for a star system.

## 1. Add the galaxy

`data/galacticraft-test/galacticraft/galaxy/andromeda.json`

[andromeda.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/galaxy/andromeda.json)

```json
{
  "name": {
    "text": "Andromeda"
  },
  "description": {
    "text": "An example galaxy from the Galacticraft example addon."
  },
  "position": {
    "type": "galacticraft:static",
    "config": {
      "x": 600.0,
      "y": -450.0
    }
  },
  "display": {
    "type": "galacticraft:icon",
    "config": {
      "texture": "galacticraft-test:icon.png",
      "u": 0,
      "v": 0,
      "width": 460,
      "height": 460,
      "scale": 1.0
    }
  }
}
```

The four fields are all required. The icon is `assets/galacticraft-test/icon.png`, which is not part of the mod. Add it to your resource pack or point `texture` at another image.

## 2. Add the star

`data/galacticraft-test/galacticraft/celestial_body/alpheratz.json`

[alpheratz.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/celestial_body/alpheratz.json)

```json
{
  "type": "galacticraft:star",
  "config": {
    "description": {
      "text": "Home star of the example Andromeda system."
    },
    "display": {
      "type": "galacticraft:icon",
      "config": {
        "height": 8,
        "scale": 1.5,
        "texture": "galacticraft:textures/gui/celestialbodies/sol.png",
        "u": 0,
        "v": 0,
        "width": 8
      }
    },
    "galaxy": "galacticraft-test:andromeda",
    "gravity": 28.0,
    "luminance": 1.0,
    "name": {
      "text": "Alpheratz"
    },
    "photospheric_composition": {
      "composition": {
        "galacticraft:helium": 248500.0,
        "galacticraft:hydrogen": 734600.0,
        "galacticraft:neon": 1200.0,
        "galacticraft:nitrogen": 900.0,
        "galacticraft:oxygen": 7700.0
      },
      "pressure": 28.0,
      "temperature": 15.0
    },
    "position": {
      "type": "galacticraft:static",
      "config": {
        "x": 0.0,
        "y": 0.0
      }
    },
    "ring": {
      "type": "galacticraft:default",
      "config": {}
    },
    "surface_temperature": 5772
  }
}
```

Every field here is required except `galaxy`. Without a `galaxy`, the star is left out of the map's Systems list. Alpheratz borrows the Sun's map icon.

## 3. Add planets

Set the planet's `parent` to `galacticraft-test:alpheratz`. [Planets and dimensions](Planets-and-Dimensions) shows all the files for Andromeda Prime.

`position` only affects the map. `galacticraft:orbital` takes `orbit_time`, `distance`, `phase_shift` and an optional `planet` (default `true`). `galacticraft:static` takes `x` and `y`. The position in space comes from the [flight entry](Physical-Spaceflight).

## On the map

The Systems list groups stars by galaxy. It only appears when there is more than one star system, and it leaves out galaxies that have no star.

A rocket does not need anything special to travel to another galaxy. Only the planet's `access_weight` counts, through the parts' [travel predicates](Travel-Predicates).
