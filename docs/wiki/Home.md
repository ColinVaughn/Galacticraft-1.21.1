# Galacticraft Nova datapacks

Datapacks can add rocket parts, recipes, research, planets and star systems to Galacticraft Nova for Minecraft 1.21.1. The [ion engine tutorial](Datapack-Quickstart) builds a working pack from start to finish.

| Task | Page |
| --- | --- |
| Lay out a pack and pick IDs | [Datapack structure](Architecture-and-Registries) |
| Add a rocket part or a whole tier | [Rocket parts](Rocket-Parts) |
| Set which planets a part can reach | [Travel predicates](Travel-Predicates) |
| Change storage or explosives | [Rocket upgrades](Rocket-Upgrades) |
| Unlock parts and say where schematics are found | [Research and schematics](Research-and-Schematics) |
| Add crafting, machine and workbench recipes | [Recipes and workbench](Recipes-and-Workbench) |
| Add a planet or allow space stations | [Planets and dimensions](Planets-and-Dimensions) |
| Add a galaxy and star | [Galaxies and star systems](Galaxies-and-Star-Systems) |
| Place bodies in space and in the sky | [Physical spaceflight](Physical-Spaceflight) |
| Set sky colors and hazards | [Skies and hazards](Skies-and-Hazards) |
| Add models and names | [Models and resources](Rendering-and-Resources) |
| Set how much oxygen a block gives | [Oxygen blocks](Other-Integration-Points) |
| Find out why something does not work | [Troubleshooting](Testing-and-Troubleshooting) |

A datapack can only use types that Galacticraft or an installed addon registers. New behavior needs a mod. Names, textures and models go in a resource pack, which every player has to install.

The example files are in this repository, under `fabric/src/test/resources/data/examplepack` (ion engine) and `fabric/src/test/resources/data/galacticraft-test` (tier 4 parts and the Andromeda system). They do not ship with the mod.
