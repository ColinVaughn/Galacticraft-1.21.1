# Troubleshooting

First check that the pack is on (`/datapack list enabled`) and that `pack.mcmeta` and `data/` are at the top of the ZIP.

## The world does not load

One invalid part, planet, galaxy, flight or teleporter file stops the whole world from loading. Search `logs/latest.log` for `Registry loading errors`, which names each file and what is wrong with it. The usual causes are a missing required field, a `type` that no installed mod registers, and a `teleporter` that does not exist.

## What needs a restart

| Changed files | How to load them |
| --- | --- |
| Rocket parts, celestial bodies, galaxies, flight entries, teleporters, dimensions, dimension types | Reopen the world or restart the server |
| Recipes, loot tables, advancements, tags, oxygen blocks, research hints | `/reload` |
| Models, textures, translations | F3+T on the client |

## Rocket parts

Test in survival mode. Creative mode skips the research check.

| Problem | Cause |
| --- | --- |
| The part does not exist | The file is not in `data/<namespace>/galacticraft/rocket_<slot>/`. |
| The part is invisible | `model` is missing or wrong, or the player does not have the resource pack. A wrong path is [not logged](Rendering-and-Resources). |
| A crafted module is blank | The `galacticraft:rocket_data` component must be under `result.components`. |
| A module goes in the wrong well | Its component has more than one part field. |
| An upgrade module is rejected | The other upgrade wells must be empty, and the stack size must be 1. |
| A booster does not fit when building a rocket | Boosters are fitted by [refitting](Rocket-Upgrades#upgrade-modules) a finished rocket. |
| The schematic does nothing | It must be a `galacticraft:rocket_schematic` whose `galacticraft:rocket_part_unlocks` list has IDs with the slot name, such as `examplepack:rocket_engine/ion`. |
| The tank size or burn rate is wrong | Fuel settings in part files only apply in [GC4 fuel mode](Rocket-Parts#fuel). |

## Travel

| Problem | Cause |
| --- | --- |
| A tier 4 engine cannot reach a tier 4 planet | Another fitted part [blocks it](Travel-Predicates). Boosters and upgrades count too. |
| A rocket cannot go anywhere | Every part returns `pass`. At least one has to return `allow`. |
| The map asks for a telescope observation | `telescope_required_for_travel` is on in the config. It only affects stock bodies. |
| The planet cannot be entered | `world` names a dimension that does not exist. |
| The planet is missing in space | It has no [flight entry](Physical-Spaceflight), or `body` in that entry is wrong. |

## Planets

| Problem | Cause |
| --- | --- |
| The planet is not on the map | The file is in the wrong folder, or its `parent` chain does not end at a star. |
| The star is not under Systems | The star needs a `galaxy` that exists, and no `parent`. |
| Sky settings have no effect | The dimension type must have `"effects": "galacticraft:space"`. |
| The sky shows the ordinary sun | The planet has no flight entry. |
| The sky shows the Sun instead of your star | The star has no flight entry. |
| There is no sun | `sun_size` is 0. |
| A hazard does not start | The tag file must be under `data/galacticraft/tags/`, and list the celestial body's ID. Dust storms and solar flares can also be turned off in the config. |
| An oxygen amount has no effect | One bad entry makes the game [ignore the whole file](Other-Integration-Points). |

Report bugs on the [issue tracker](https://github.com/ColinVaughn/Galacticraft-1.21.1/issues). Include the JSON files, the mod version, the loader and `logs/latest.log`.
