# Rocket upgrades

A rocket can have one upgrade. Galacticraft has two types, storage and explosive. The files go in `data/<namespace>/galacticraft/rocket_upgrade/`.

## Storage

To change the stock upgrade, replace `data/galacticraft/galacticraft/rocket_upgrade/storage.json`:

[storage.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/galacticraft/rocket_upgrade/storage.json)

```json
{
  "type": "galacticraft:storage",
  "config": {
    "chests": 3,
    "recipe": {
      "type": "galacticraft:centered_patterned",
      "config": {
        "height": 18,
        "slots": [
          {
            "ingredient": {
              "item": "minecraft:chest"
            },
            "x": -9,
            "y": 0
          }
        ]
      }
    }
  }
}
```

`chests` is the most chests that count. Each one adds 18 cargo slots. `recipe` is the workbench page that makes the upgrade as a module.

Players can also put chests straight into the upgrade wells of the rocket page. The item tag `galacticraft:rocket_storage_upgrade_items` lists what fits:

[rocket_storage_upgrade_items.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/tags/item/rocket_storage_upgrade_items.json)

```json
{
  "values": [
    "#c:chests/wooden",
    "#c:barrels/wooden"
  ]
}
```

To allow other items, add them in `data/galacticraft/tags/item/rocket_storage_upgrade_items.json`. They count the same as a chest, whatever their own size.

## Explosives

To change the stock upgrade, replace `data/galacticraft/galacticraft/rocket_upgrade/explosive.json`:

[explosive.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/galacticraft/rocket_upgrade/explosive.json)

```json
{
  "type": "galacticraft:explosive",
  "config": {
    "recipe": {
      "type": "galacticraft:centered_patterned",
      "config": {
        "height": 18,
        "slots": [
          {
            "ingredient": {
              "item": "minecraft:tnt"
            },
            "x": -9,
            "y": 0
          }
        ]
      }
    }
  }
}
```

| Setting | Default | Meaning |
| --- | --- | --- |
| `blast_radius_multiplier` | `1.0` | Multiplies the size of the blast. |
| `fuse_ticks` | `80` | Fuse length in ticks. |
| `recipe` | Required | Workbench page that makes the module. |

TNT goes in the first upgrade well, and the other wells must be empty. TNT from other mods also works if its block extends Minecraft's `TntBlock`.

## Upgrade modules

An upgrade can also be a [module](Rocket-Parts#modules), with the upgrade's ID in the `upgrade` field. It goes in any upgrade well while the others are empty. Upgrade modules need no research.

When a finished rocket is put back in the workbench to refit it, the first upgrade well holds its upgrade and the second holds its booster. A rocket built from modules starts without a booster, so this is how players add one.

If two upgrades accept the same item, the one whose ID comes first alphabetically is used.

A new kind of upgrade needs a mod. [FuelPodUpgradeType.java](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/java/dev/galacticraft/test/addon/FuelPodUpgradeType.java) is an example that adds fuel capacity.
