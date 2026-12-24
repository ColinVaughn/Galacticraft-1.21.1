# Recipes and the rocket workbench

Recipe files go in `data/<namespace>/recipe/` and load with `/reload`. The workbench page for a rocket part is in the part's own file.

## Modules in the crafting table

A normal crafting recipe can make a [module](Rocket-Parts#modules). The [ion engine tutorial](Datapack-Quickstart) has a complete one.

## Compressor

`data/galacticraft/recipe/compressing/compressed_bronze.json`

[compressed_bronze.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/recipe/compressing/compressed_bronze.json)

```json
{
  "type": "galacticraft:compressing_shapeless",
  "ingredients": [
    {
      "item": "galacticraft:compressed_copper"
    },
    {
      "item": "galacticraft:compressed_tin"
    }
  ],
  "result": {
    "count": 1,
    "id": "galacticraft:compressed_bronze"
  }
}
```

| Type | Ingredients |
| --- | --- |
| `galacticraft:compressing_shapeless` | `ingredients`, with one to nine entries. |
| `galacticraft:compressing_shaped` | `pattern` and `key`, as in a crafting table recipe. |

`time` is optional and defaults to 200 ticks. An ingredient can be a tag, as in the stock [steel recipe](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/recipe/compressing/compressed_steel_from_ingots.json).

## Circuit fabricator

`data/galacticraft/recipe/fabrication/advanced_wafer.json`

[advanced_wafer.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/recipe/fabrication/advanced_wafer.json)

```json
{
  "type": "galacticraft:fabrication",
  "ingredient": {
    "item": "minecraft:repeater"
  },
  "result": {
    "count": 1,
    "id": "galacticraft:advanced_wafer"
  }
}
```

`ingredient` is the last of the five inputs. The other four are always a diamond, two silicon and redstone. `time` is optional and defaults to 300 ticks.

## Rocket page

The page where players build rockets from modules is one recipe:

`data/galacticraft/recipe/rocket/modular.json`

[modular.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/recipe/rocket/modular.json)

```json
{
  "type": "galacticraft:modular_rocket"
}
```

It accepts any cone, body, fin and engine module, so new parts do not need another rocket recipe.

## Module pages

`config.recipe` in a part file adds a workbench page that makes the part's module. The [tier 4 engine](Rocket-Parts#tier-4-engine) has one.

| Pattern type | Configuration |
| --- | --- |
| `galacticraft:centered_patterned` | `height` and `slots` |
| `galacticraft:wrap_patterned` | `height`, `left` and `right` |

`slots`, `left` and `right` are lists of wells, each with an `ingredient` and its `x` and `y` in pixels. In a centered pattern, `x` 0 is the middle, so a single 18-pixel well sits at `x` -9.

Players see the page once they have researched the part. Upgrade pages are always there.

The page's recipe ID is `<namespace>:rocket_module/rocket_<slot>/<entry>`. A recipe file with that ID replaces the page:

| Field | Value |
| --- | --- |
| `type` | `galacticraft:rocket_module` |
| `part` | Part ID with its slot, such as `galacticraft-test:rocket_engine/tier_4`. |
| `recipe` | Pattern, in the same format as in a part file. |

## Vehicle pages

The buggy, cargo rocket and astro miner pages use `galacticraft:schematic_crafting`. The astro miner:

`data/galacticraft/recipe/astro_miner.json`

[astro_miner.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/recipe/astro_miner.json)

```json
{
  "type": "galacticraft:schematic_crafting",
  "ingredients": [
    {
      "item": "galacticraft:heavy_plating"
    },
    {
      "item": "galacticraft:orion_drive"
    },
    {
      "item": "galacticraft:heavy_plating"
    },
    {
      "item": "galacticraft:orion_drive"
    },
    {
      "item": "galacticraft:heavy_plating"
    },
    {
      "item": "galacticraft:advanced_wafer"
    },
    {
      "item": "minecraft:chest"
    },
    {
      "item": "minecraft:chest"
    },
    {
      "item": "galacticraft:orion_drive"
    },
    {
      "item": "galacticraft:orion_drive"
    },
    {
      "item": "galacticraft:heavy_plating"
    },
    {
      "item": "galacticraft:orion_drive"
    },
    {
      "item": "galacticraft:beam_core"
    },
    {
      "tag": "galacticraft:flags"
    }
  ],
  "layout": "astro_miner",
  "result": {
    "count": 1,
    "id": "galacticraft:astro_miner"
  },
  "schematic": "galacticraft:astro_miner_schematic",
  "sort_order": 50
}
```

| Field | Required/default |
| --- | --- |
| `result` | Required. |
| `layout` | Required. `buggy` (16 ingredients), `cargo_rocket` (13) or `astro_miner` (14). |
| `ingredients` | Required. One per well, in the layout's order. Chest wells are not included. |
| `schematic` | Optional. The schematic item that unlocks the page. |
| `sort_order` | `0`. Lower pages come first; equal ones sort by recipe ID. |
| `group` | Empty. |

[WorkbenchLayout.java](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/java/dev/galacticraft/mod/machine/workbench/WorkbenchLayout.java) has the order and position of the wells. A new layout needs a mod.

## Fixed rocket pages

`galacticraft:rocket` makes a page with a fixed recipe for one rocket. It requires `result`, `body_height`, `body`, `cone`, `engine` and `fins`, and accepts `boosters`, `storage`, `schematic`, `sort_order` and `group`. The format is in [RocketRecipe.java](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/java/dev/galacticraft/mod/recipe/RocketRecipe.java).
