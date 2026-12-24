# Datapack structure

Put new entries in your own namespace. The examples use `examplepack` and `galacticraft-test`.

## Pack layout

```text
my-pack/
  pack.mcmeta
  data/
    examplepack/
      galacticraft/
        rocket_engine/
          ion.json
      recipe/
        ion_engine_module.json
```

In a ZIP, `pack.mcmeta` and `data/` go at the top level. Minecraft 1.21.1 uses singular folder names: `recipe`, `loot_table`, `advancement`. The [ion engine tutorial](Datapack-Quickstart) has both `pack.mcmeta` files.

## Galacticraft directories

| Content | Path |
| --- | --- |
| Celestial bodies, including planets and stars | `data/<namespace>/galacticraft/celestial_body/<name>.json` |
| Galaxies | `data/<namespace>/galacticraft/galaxy/<name>.json` |
| Position in space and in the sky | `data/<namespace>/galacticraft/spaceflight/<name>.json` |
| Arrival behavior | `data/<namespace>/galacticraft/celestial_teleporter/<name>.json` |
| Rocket cones | `data/<namespace>/galacticraft/rocket_cone/<name>.json` |
| Rocket bodies | `data/<namespace>/galacticraft/rocket_body/<name>.json` |
| Rocket fins | `data/<namespace>/galacticraft/rocket_fin/<name>.json` |
| Rocket boosters | `data/<namespace>/galacticraft/rocket_booster/<name>.json` |
| Rocket engines | `data/<namespace>/galacticraft/rocket_engine/<name>.json` |
| Rocket upgrades | `data/<namespace>/galacticraft/rocket_upgrade/<name>.json` |
| Hints for finding a schematic | `data/<namespace>/galacticraft/research_source/<name>.json` |
| Oxygen-producing block states | `data/<namespace>/oxygen/blocks.json` |

The `galacticraft` folder comes after your namespace: `data/examplepack/galacticraft/rocket_engine/ion.json` defines the engine `examplepack:ion`.

## Types and entries

Part and celestial body files have a `type`, which picks behavior registered by a mod, and a `config` with its settings. The ion engine has the type `galacticraft:basic`. Each rocket slot has its own `galacticraft:basic` with [different settings](Rocket-Parts).

Galaxy and flight files have no `type` or `config` at the top level.

## IDs used by a part

| Use | Ion engine value |
| --- | --- |
| Part ID in module data | `examplepack:ion` |
| Research ID in a schematic | `examplepack:rocket_engine/ion` |
| Translation key | `rocket_engine.examplepack.ion` |
| Part file | `data/examplepack/galacticraft/rocket_engine/ion.json` |
| Model resource | `galacticraft:models/misc/rocket_engine_tier_2.json` |

The research ID has the slot name in it; the part ID does not. Rockets and unlocked research are saved by ID, so renaming a file breaks them in existing worlds.

## Updating a pack

| Change | Apply it with |
| --- | --- |
| Parts, bodies, galaxies, flight entries, teleporters, dimensions, or dimension types | Reopen the world or restart the server |
| Recipes, loot, advancements, tags, oxygen data, or research hints | `/reload` |
| Models, textures, or translations | F3+T on the client |

The files are the same on Fabric and NeoForge.

To replace a stock entry, put a file at the same path under `data/galacticraft/`. To add to a stock tag, do the same with `"replace": false`, as in the [dust storm example](Skies-and-Hazards#hazard-tags).
