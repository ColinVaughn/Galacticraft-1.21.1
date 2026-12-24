# Rocket parts

A rocket needs a cone, body, fins and an engine. Boosters and [upgrades](Rocket-Upgrades) are optional. Each part has its own file in `data/<namespace>/galacticraft/`.

| Part | Directory | Required settings for `galacticraft:basic` |
| --- | --- | --- |
| Cone | `rocket_cone/` | `predicate` |
| Body | `rocket_body/` | `predicate`, `max_passengers` |
| Fin | `rocket_fin/` | `predicate`, `can_maneuver` |
| Engine | `rocket_engine/` | `predicate`, `fuel_capacity` |
| Booster | `rocket_booster/` | `predicate`, `max_velocity`, `acceleration`, `fuel_usage` |

## Configuration fields

| Field | Applies to | Required/default | Meaning |
| --- | --- | --- | --- |
| `predicate` | All basic parts | Required | [Travel rule](Travel-Predicates). |
| `layout` | All basic parts | Stock size | [`height` and `width`](#layout) in model units. |
| `paintable` | All basic parts | `false` | Lets players paint the part, if its [model](Rendering-and-Resources) supports it. |
| `recipe` | All basic parts | None | [Workbench page](Recipes-and-Workbench) that makes the module. |
| `model` | All basic parts | None | Model path. |
| `max_passengers` | Body | Required | Total seats, including the pilot. |
| `can_maneuver` | Fin | Required | Whether the rocket can be steered in flight. |
| `fuel_capacity` | Engine | Required | Tank capacity in droplets. |
| `fuel_usage` | Engine | `20` | Droplets burned per powered-flight tick. |
| `max_velocity` | Booster | Required | Top climbing speed, in blocks per tick. |
| `acceleration` | Booster | Required | Upward speed added each tick at full thrust. |
| `fuel_usage` | Booster | Required | Fuel burn added to the engine's burn. |

Most of these numbers are not checked when the file loads, so a negative capacity or seat count is accepted and misbehaves later.

## Tier 4 engine

`data/galacticraft-test/galacticraft/rocket_engine/tier_4.json`

[tier_4.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/rocket_engine/tier_4.json)

```json
{
  "type": "galacticraft:basic",
  "config": {
    "fuel_capacity": 243000,
    "fuel_usage": 9,
    "paintable": true,
    "predicate": {
      "type": "galacticraft:access_weight",
      "config": {
        "weight": 4
      }
    },
    "model": "galacticraft:models/misc/rocket_engine_tier_3.json",
    "recipe": {
      "type": "galacticraft:centered_patterned",
      "config": {
        "height": 36,
        "slots": [
          {
            "ingredient": {
              "item": "minecraft:diamond"
            },
            "x": -9,
            "y": 0
          },
          {
            "ingredient": {
              "item": "galacticraft:heavy_plating_t3"
            },
            "x": -9,
            "y": 18
          }
        ]
      }
    }
  }
}
```

This engine uses the tier 3 model. Its `recipe` adds a workbench page with two wells, a diamond above tier 3 plating, which players see once they have researched the engine.

## The rest of the tier

A tier is not a thing of its own. It is four parts that each allow the same access weight:

| Part file | Settings |
| --- | --- |
| [Cone](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/rocket_cone/tier_4.json) | Height 40 model units, paintable, weight 4. |
| [Body](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/rocket_body/tier_4.json) | Three seats, weight 4. |
| [Fin](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/rocket_fin/tier_4.json) | Steering enabled, width 48 model units, weight 4. |
| [Engine](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/rocket_engine/tier_4.json) | Three-bucket tank, burn 9 per tick, weight 4. |

Each part also needs a [recipe](Recipes-and-Workbench) for its module and a [schematic](Research-and-Schematics) that unlocks it.

## Layout

A block is 16 model units. The rocket is stacked from the bottom: engine, fins, body, cone. A taller part pushes up everything above it. Boosters sit at the height of the fins and do not make the rocket taller. The widest part sets the rocket's width.

| Part | Stock height | Stock width |
| --- | --- | --- |
| Engine | 8 | 0 |
| Fin | 16 | 40 |
| Body | 28 | 0 |
| Cone | 25 | 0 |
| Booster | 0 | 0 |

A width of 0 means the part does not affect the rocket's width. The hitbox comes from these numbers and not from the model, so set them when your model is larger or smaller than the stock one.

## Fuel

One bucket is 81000 droplets. The fuel fields apply when the GC4 Rocket Fuel Mode config option is on, which is the default. When it is off, every rocket uses `rocket_fuel_tank_capacity` and `rocket_burn_ticks_per_bucket` from the server's config.

| Stock engine | Tank | Burn per tick |
| --- | --- | --- |
| Tier 1 | 81000 | 20 |
| Tier 2 | 121500 | 14 |
| Tier 3 | 121500 | 11 |

A rocket keeps the fuel mode and tank size it was built with.

## Modules

Players build rockets from modules. A module for a datapack part is a `galacticraft:rocket_module` whose `galacticraft:rocket_data` component names the part: `{ "engine": "examplepack:ion" }` for the ion engine. The other field names are `cone`, `body`, `fin`, `booster` and `upgrade`. Use one per module. The [ion engine tutorial](Datapack-Quickstart) has a full recipe.
