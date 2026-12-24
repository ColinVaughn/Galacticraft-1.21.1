# Galacticraft Nova datapack guide

For Minecraft 1.21.1. The [ion engine tutorial](wiki/Datapack-Quickstart.md) builds a working pack: one engine, its recipes, a schematic, a workbench hint and a name.

| Task | Page |
| --- | --- |
| Lay out a pack and pick IDs | [Datapack structure](wiki/Architecture-and-Registries.md) |
| Add rocket parts | [Rocket parts](wiki/Rocket-Parts.md) and [travel predicates](wiki/Travel-Predicates.md) |
| Change storage or explosives | [Rocket upgrades](wiki/Rocket-Upgrades.md) |
| Unlock parts | [Research and schematics](wiki/Research-and-Schematics.md) |
| Add recipes | [Recipes and workbench](wiki/Recipes-and-Workbench.md) |
| Add a planet or allow space stations | [Planets and dimensions](wiki/Planets-and-Dimensions.md) |
| Add a star system | [Galaxies and star systems](wiki/Galaxies-and-Star-Systems.md) and [physical spaceflight](wiki/Physical-Spaceflight.md) |
| Set sky colors and hazards | [Skies and hazards](wiki/Skies-and-Hazards.md) |
| Set how much oxygen a block gives | [Oxygen blocks](wiki/Other-Integration-Points.md) |
| Add models and names | [Models and resources](wiki/Rendering-and-Resources.md) |
| Find out why something does not work | [Troubleshooting](wiki/Testing-and-Troubleshooting.md) |

The example files are in this repository. The ion engine is in `fabric/src/test/resources/data/examplepack/`. The tier 4 parts and the Andromeda system are in `fabric/src/test/resources/data/galacticraft-test/`. They are test files and do not ship with the mod, so copy what you need and change the namespace.
