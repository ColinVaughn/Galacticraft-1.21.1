# Research and schematics

In survival, players cannot fit a cone, body, fin, booster or engine until they have researched it. A schematic or an advancement gives them the research. Upgrades need none.

## Research IDs

A research ID is the part ID with the slot in front of the name:

| Part ID and slot | Research ID |
| --- | --- |
| `examplepack:ion` engine | `examplepack:rocket_engine/ion` |
| `galacticraft-test:tier_4` cone | `galacticraft-test:rocket_cone/tier_4` |
| `galacticraft-test:tier_4` body | `galacticraft-test:rocket_body/tier_4` |
| `galacticraft-test:tier_4` fin | `galacticraft-test:rocket_fin/tier_4` |
| `galacticraft-test:tier_4` engine | `galacticraft-test:rocket_engine/tier_4` |

## Craft a schematic

Make a `galacticraft:rocket_schematic` with a `galacticraft:rocket_part_unlocks` component. For the ion engine:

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

The list can have several IDs, so one schematic can unlock a whole tier. The component does nothing on items that are not schematics.

To put a schematic in loot, see the [ion schematic loot table](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/examplepack/loot_table/ion_schematic.json). It adds the component with `minecraft:set_components`.

## Use the schematic

Players put it on the workbench's Add New Schematic page and press Unlock. This uses up the schematic and opens the rocket page. If they already know every part on it, the schematic is not used up.

Creative mode ignores research, so test in survival.

## Advancement rewards

An advancement can also give research, through `rocket_parts` in its `rewards`. From the stock [tier 3 schematic advancement](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/minecraft/advancement/galacticraft/tier_3_rocket_schematic.json):

```json
{
  "rewards": {
    "rocket_parts": [
      "galacticraft:rocket_cone/tier_3",
      "galacticraft:rocket_body/tier_3",
      "galacticraft:rocket_fin/tier_3",
      "galacticraft:rocket_engine/tier_3",
      "galacticraft:rocket_booster/tier_3"
    ]
  }
}
```

## Workbench hints

When a player is missing research, the workbench says how to get it. It knows about the stock tier schematics and about advancements that have a display. For anything else, or to change the text, add a file in `data/<namespace>/galacticraft/research_source/`:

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

`description` is a text component. If two files cover the same research ID, the one whose file ID comes last alphabetically is used.
