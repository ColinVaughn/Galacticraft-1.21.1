# Add an ion engine

This pack adds an engine that holds two buckets of fuel and burns six droplets per tick. It can go anywhere a tier 2 engine can, and uses the tier 2 model.

## 1. Create the folders

```text
ion-addon-data/
  pack.mcmeta
  data/examplepack/
    galacticraft/rocket_engine/ion.json
    galacticraft/research_source/ion.json
    recipe/ion_engine_module.json
    recipe/ion_schematic.json

ion-addon-resources/
  pack.mcmeta
  assets/examplepack/lang/en_us.json
```

Datapack `pack.mcmeta`:

```json
{
  "pack": {
    "pack_format": 48,
    "description": "Galacticraft ion engine example"
  }
}
```

Resource pack `pack.mcmeta`:

```json
{
  "pack": {
    "pack_format": 34,
    "description": "Galacticraft ion engine names"
  }
}
```

## 2. Define the engine

`data/examplepack/galacticraft/rocket_engine/ion.json`

[ion.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/examplepack/galacticraft/rocket_engine/ion.json)

```json
{
  "type": "galacticraft:basic",
  "config": {
    "fuel_capacity": 162000,
    "fuel_usage": 6,
    "model": "galacticraft:models/misc/rocket_engine_tier_2.json",
    "predicate": {
      "type": "galacticraft:access_weight",
      "config": {
        "weight": 2
      }
    }
  }
}
```

`fuel_capacity` and `fuel_usage` are in droplets; one bucket is 81000. They only apply in [GC4 fuel mode](Rocket-Parts#fuel), which is on by default.

The predicate allows planets with an access weight of 2 or less: the Moon, Mars and Venus.

## 3. Add the module recipe

`data/examplepack/recipe/ion_engine_module.json`

[ion_engine_module.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/examplepack/recipe/ion_engine_module.json)

```json
{
  "type": "minecraft:crafting_shaped",
  "category": "misc",
  "key": {
    "E": {
      "item": "galacticraft:rocket_engine"
    },
    "R": {
      "item": "minecraft:redstone_block"
    }
  },
  "pattern": [
    "R",
    "E"
  ],
  "result": {
    "id": "galacticraft:rocket_module",
    "count": 1,
    "components": {
      "galacticraft:rocket_data": {
        "engine": "examplepack:ion"
      }
    }
  }
}
```

A redstone block above a Rocket Engine (the plain item, not the Tier 1 Rocket Engine) makes the module. Datapacks cannot add items, so every custom part uses the item `galacticraft:rocket_module` and says which part it is in the `galacticraft:rocket_data` component.

In survival, the player also has to research the engine before fitting it. The schematic does that.

## 4. Add the schematic recipe

`data/examplepack/recipe/ion_schematic.json`

[ion_schematic.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/examplepack/recipe/ion_schematic.json)

```json
{
  "type": "minecraft:crafting_shapeless",
  "ingredients": [
    {
      "item": "minecraft:paper"
    },
    {
      "item": "minecraft:redstone_block"
    }
  ],
  "result": {
    "id": "galacticraft:rocket_schematic",
    "components": {
      "galacticraft:rocket_part_unlocks": [
        "examplepack:rocket_engine/ion"
      ],
      "minecraft:item_name": "{\"text\":\"Ion Engine Schematic\"}"
    }
  }
}
```

The unlock ID has the slot name in it: `rocket_engine/ion`, not `ion`. The quotes in `minecraft:item_name` are escaped because Minecraft 1.21.1 stores that component as JSON inside a string.

To put the schematic in loot, copy the [example loot table](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/examplepack/loot_table/ion_schematic.json) to `data/examplepack/loot_table/ion_schematic.json`. `/loot give @s loot examplepack:ion_schematic` tests it.

## 5. Add the workbench hint

`data/examplepack/galacticraft/research_source/ion.json`

[ion.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/examplepack/galacticraft/research_source/ion.json)

```json
{
  "research": [
    "examplepack:rocket_engine/ion"
  ],
  "description": {
    "text": "Craft an Ion Engine Schematic with paper and a redstone block."
  }
}
```

The workbench shows this text to players who have not researched the engine.

## 6. Name the engine

`assets/examplepack/lang/en_us.json`

[en_us.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/assets/examplepack/lang/en_us.json)

```json
{
  "rocket_engine.examplepack.ion": "Ion Engine"
}
```

This file goes in the resource pack.

## 7. Install and try it

1. Put the datapack in the world's `datapacks/` folder, turn on the resource pack, and reopen the world.
2. Craft the schematic from paper and a redstone block.
3. Unlock it on the workbench's Add New Schematic page.
4. Craft the module and put it in the engine well of the rocket page, with a cone, body and fins.

With tier 1 parts in the other wells, the rocket still only reaches the Moon, because [every part has to allow the trip](Travel-Predicates).

To use your own namespace, replace `examplepack` in the folder names and in every file.
