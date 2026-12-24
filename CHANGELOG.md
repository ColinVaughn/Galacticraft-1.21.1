# Changelog

## 5.4.30 - 2026-12-23

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Additions

- The oxygen display can be moved. Bind Move Oxygen Display in Controls and drag the tanks where you want them, or set the position in the config.
- A message on the title screen says when an old Galacticraft - Boobcat Edition jar is still in the mods folder.
- Every option in the config file is now in the config screen, including meteor showers, dust storms, solar flares, volcanoes, the Moon and Jupiter effects, the Astro Miner limit and the telescope travel rule.

### Changes

- Renamed to Galacticraft Nova. The mod ID is unchanged, so existing worlds, servers, configs and addons keep working. Delete the old Galacticraft jar when updating.

### Fixes

- Space stations show the planet they orbit instead of always showing Earth and the Moon. Stations added to other planets by datapacks need no extra setup.
- Jupiter's pressure readout no longer overlaps the oxygen tanks.
- The Space Station Allowed Bodies tooltip now says that a planet also needs a station recipe.
- The Reset buttons for the wire transfer limits and Energy Storage Module storage in the config screen now restore the real defaults.

## 5.4.29 - 2026-12-21

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Fixes

- Slimelings no longer take cold or heat damage on other planets.
- Slimelings jump at their 1.12.2 height on every planet.
- Newly hatched Slimelings have a full-size hitbox, so they are easier to click.
- Space stations have zero gravity again: float with the movement keys, jump and sneak, or hold and release jump to leap off the ground.
- New space stations no longer have breathable air until the world is reloaded.

## 5.4.28 - 2026-12-18

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Additions

- Slimelings, ported from 1.12.2. Their eggs are found on Mars; crack one by hand to hatch a pet, or tame wild ones with slime balls. Feed them to grow, breed, strengthen or heal them, and give them an Inventory Bag for extra storage.
- Sticky Desh Pickaxe, made by mining a Slimeling egg with a Silk Touch Desh Pickaxe.
- Bacterial Sludge pools in Mars caves. It slows you down and spawns Sludgelings.
- Creeper Eggs in the Mars boss room. They can only be mined with a Sticky Desh Pickaxe, and blowing one up hatches a baby Evolved Creeper.

### Fixes

- NeoForge: opening a parachest that landed with rocket cargo no longer disconnects you, and parachests keep their cargo across a world reload (#29).
- Canned food no longer crashes when eaten by a mob or used by automation.
- The "Oxygen Setup is Invalid!" warning no longer flashes while you breathe with your head in a glass pane or wall of a sealed room.

## 5.4.27 - 2026-12-13

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Fixes

- With your head in a glass pane or wall, you breathe on the sealed room's side and not on the outside.
- A gap under a full-height wall now unseals the room.
- Opening a pet's inventory on a LAN world no longer kicks everyone (#27). Another player's sneak-click opened the pet's menu on the host's game instead, and the host was disconnected when it could not see the pet. In singleplayer the menu also opened twice per click.
- The server only opens a pet inventory for the pet's owner, within reach.

## 5.4.26 - 2026-12-11

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Fixes

- Full-height walls now seal rooms.
- Glass panes keep sealing when another mod breaks the `c:glass_panes` tag.

## 5.4.25 - 2026-12-09

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Changes

- The NeoForge build now runs on NeoForge 21.1.173 or newer. 5.4.24 required 21.1.268.

### Fixes

- Fixed a server crash (`ConcurrentModificationException` in `SealerManager`) when an oxygen sealer near the edge of the loaded area checked its room.
- Sealed rooms keep their air and their torches stay lit when players leave and the chunk unloads. Before, unloading took the room's air out and put its torches out for good.
- A sealer in a chunk that is loaded but not ticking keeps holding its room, including after a restart.
- Oxygen sealers no longer load chunks while checking their rooms.
- A sealer whose block entity is replaced in place, for example by a world editor, keeps sealing.
- Placing or breaking blocks no longer rechecks every room in the dimension while no sealer is running.
- Sensor glasses get a leak trace only when it changes, instead of on every room check.
- The sealer's recheck countdown only shows while the sealer has no room to hold, and it can now be translated.
- The oxygen gas release sound has a subtitle.
- Sealers no longer log a line each time one is added or removed.

## 5.4.24 - 2026-12-09

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Fixes

- The Chinese translation is complete again. Jupiter, Helium-3, the Moon caves and burrowers, the telescope, launch controller, radar, cannon, colored wires, the flag editor and other recent additions were showing in English.
- The Russian translation now covers the telescope, the water machines, the newer Mercury and Venus content and the Jade tooltips.
- Liquid Oxygen shows its name instead of `block.galacticraft.oxygen`.
- Jupiter's clouds no longer sparkle where crystal clusters sit inside them, and no longer show box outlines when seen from below.

## 5.4.23 - 2026-12-05

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Fixes

- Machines open again on servers that also run Item Blacklist, or another mod that looks up a block's item on the server. Before, clicking a machine did nothing.

## 5.4.22 - 2026-12-05

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Additions

#### Venus

- Volcanoes are now part of the Venus terrain: wide shield volcanoes, steep stratovolcanoes and small cinder cones, with calderas, lava lakes and lava channels.
- Volcanoes erupt in phases, from rumbling unrest to full eruption and back. Eruptions send up ash plumes and lava fountains, throw Lava Bombs, darken the sky downwind and shake the ground. Stratovolcanoes erupt in violent blasts with volcanic lightning.
- Volcanoes are worth the trip: Fresh Volcanic Rock and Volcanic Glass form where lava cools, lava tubes hide loot chests, Fumaroles power geothermal generators, and some calderas hold an abandoned outpost.
- Operators can use `/volcano` to locate volcanoes, check their status and start or stop eruptions.

#### Mercury

- The Sun follows Mercury's real day: at dawn it rises, dips back below the horizon and rises again.
- Temperature depends on where you stand. Open ground at noon reaches over 400 °C, shade is far cooler, and polar cold-trap craters stay below freezing. Isothermal padding protects up to 380 °C; beyond that every piece needs a Reflective Coating.
- The Sun boils water, melts exposed ice and sets flammable blocks alight. Solar flares spare anyone under cover or inside a cold trap.
- Solar panels make five times the power on Mercury but overheat at noon. Heat Sinks and Polar Ice keep them cool, and a Surge Arrestor protects them from solar flares.
- New landforms: cold-trap craters lined with Polar Ice, the Caloris basin, chaotic terrain and Hollow Deposits that yield Hollow Salts. Mercury crystal clusters now drop Mercury Crystal Shards.
- The Caloris Vault lies beneath the Caloris basin, guarded by the Caloris Sentinel boss.
- New creatures: Dusk Skitters burrow by day and ambush at dusk, and Magma Eels lunge out of lava.

#### Telescope

- The Telescope shows the planets from any world, including the Overworld, with up to 300x zoom, target lock and tracking. Observing a body adds it to your log and grants an advancement.
- New `telescopeRequiredForTravel` config option, off by default: rockets only fly to bodies you have observed through a telescope.

#### Machines and blocks

- Water Pump: pumps water from directly beneath it. Pools that refill themselves are never drained.
- Moisture Condenser: condenses water from humid air. Works best in rain and wet biomes, and only inside sealed habitats on airless worlds.
- Water Electrolyzer: splits water into oxygen and hydrogen.
- Planet ices replace vanilla packed and blue ice: Martian Water Ice, Polar Layered Ice, CO₂ Frost and Frozen Brine on Mars, and Icy Lunar Regolith on the Moon.

#### Mod integrations

All integrations are optional and only load when the other mod is installed.

- Applied Energistics 2 (NeoForge) and Refined Storage: storage buses, external storage, importers and exporters work with Galacticraft machines, parachests and the astro miner base. With AE2 installed, its meteorites also land on the Moon, Mars and Mercury.
- Create (NeoForge): compacting and crushing recipes, and a Kinetic Generator that turns rotation into power.
- Mekanism (NeoForge): Galacticraft gases work with Mekanism's chemical pipes and tanks.
- CC: Tweaked: computers can read and control Galacticraft machines as peripherals.
- Jade: shows machine status, sealer state, bubble size, rocket fuel and oxygen tank contents.
- Simple Voice Chat: voices fade in thin air and don't carry through a vacuum unless players touch, and frequency modules work as radios.
- Cold Sweat (NeoForge) and Thermoo: planet temperatures affect body temperature.
- JourneyMap and Xaero's maps: rocket landing sites are shared as waypoints.
- Sable: ships carry their own air, and Galacticraft planets give ships their gravity and air pressure.
- Lootr: Galacticraft loot chests become per-player chests.
- Farmer's Delight: cutting and cooking recipes for moon cheese and burger ingredients.
- LambDynamicLights: falling meteors, hot meteor chunks and luminous blocks light up their surroundings.

### Changes

- Planet ground blocks are randomly rotated, so their surfaces no longer tile into a visible grid (#17).
- The craftable Jupiter machines use the classic Galacticraft machine look.
- Arriving at a space station drops your rocket, launch pad and cargo in a parachest over the landing bay, as in Galacticraft 4 (#25).

### Fixes

- Ice spikes now generate on Mars. They never appeared before.
- Pipes can connect to the Gas Liquefier and Methane Synthesizer.
- Locked dungeon treasure chests can no longer be emptied by hoppers, item pipes or storage buses, or broken by block breakers such as Refined Storage's destructor or AE2's annihilation plane.
- On NeoForge, other mods' pipes and storage buses could not reach parachest cargo or the astro miner base's hold.
- AE2 spatial IO and other block movers leave multiblocks, boss spawners and treasure chests in place instead of breaking their links.
- The Mars landing balloons and the Venus and asteroid entry pods no longer kill their rider with fall damage on touchdown (#26).
- The Rename button for space stations no longer deselects the station (#25).
- Only a space station's owner can rename it.

### Updating

- Update Galacticraft on both clients and servers; new network packets were added.
- Venus and Mercury terrain generation changed. Chunks that were already generated stay as they are, so volcanoes and the new Mercury landforms only appear in new chunks, and there may be visible seams at the border.

## 5.4.21 - 2026-11-28

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Additions

- Colored aluminum wires. Existing wires become gray wires.
- Status display on the oxygen bubble distributor and fill gauges on storage modules.
- The oxygen compressor shows the tank inside it.
- A creative tab per world; machines are grouped in the Machines tab.
- Sculk sensors hear further in thick atmospheres and only through contact in a vacuum.
- Russian translation.

### Fixes

- Rockets keep their leftover fuel when packed into an item.
- Arriving at a space station returns your rocket, launch pad and cargo, without fall damage.
- The bubble distributor stops its bubble when it loses power.
- Fixed garbled characters in some English text.

### Changes

- Removed the alpha warning screen.

## 5.4.20-prealpha - 2026-11-11

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Fixes

- Fixed a rocket launch crash in dimensions without a registered Galacticraft celestial body, including dimensions added by Custom Dimensions.
- Fixed slow pickaxe mining and missing drops for decorative stairs, slabs, and walls.
- Fixed double decorative slabs dropping only one slab instead of two.
- Enabled default machine item automation: hoppers insert from above and extract from below. Custom port configurations are preserved.
- Allowed hoppers to supply fuel to coal-powered compressors.

### Updating

- Update Galacticraft on both clients and servers; the celestial-screen packet format changed.

## 5.4.19-prealpha - 2026-11-08

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Fixes

- Fixed a startup crash in packs with ModernFix (`MixinTargetAlreadyLoadedException` for `ExtraCodecs$TagOrElementLocation`). 5.4.18 shipped an older Dynamic Dimensions build whose Sable compatibility code loaded Minecraft classes too early.
- Restored the Dynamic Dimensions build from 5.4.17. This also brings back NeoForge level load and unload events for dynamic dimensions such as space stations.

## 5.4.18-prealpha - 2026-11-07

Minecraft 1.21.1. Separate builds are provided for Fabric and NeoForge. Java 21 is required.

### Jupiter

- Added an explorable Jupiter dimension with cloud banks, Amber Belts, Crystal Fronts, Calm Eyes, and Red Vortex regions.
- Added layered atmospheric exploration, pressure and temperature hazards, storms, and protected habitats.
- Added weather stations, research facilities, wrecks, and Stormheart citadels.
- Added the Cloud Diver vehicle with energy, oxygen, hull damage, cargo, resource collection, docking, and emergency behavior.
- Added atmospheric collectors, condensate separators, pressure stabilizers, lightning grounders, storm capacitors, survey beacons, and vehicle docks.
- Added Cloud Rays, Static Jellies, Salvage Drones, and the Stormheart Leviathan encounter.
- Added Jupiter materials, components, building blocks, recipes, loot, models, textures, sounds, and machine interfaces.

### Spaceflight and rockets

- Added physical flight between celestial bodies, with departure and atmospheric-entry transitions, rotating planet surfaces, approach rendering, and destination HUD information.
- Added configured flight entries for body positions, sizes, textures, rotation, and local star-system skies. Datapack planets can participate in physical travel.
- Updated planet lighting, high-altitude surface rendering, and space visuals.
- Expanded rocket refitting, module exchange, paint handling, research checks, and workbench navigation.
- Added workbench crafting pages for patterns embedded in configured rocket parts. Existing crafting-table recipes remain usable.
- Added generic upgrade modules and preserved their saved payloads through assembly and refitting.
- Improved rocket, launch-pad, storage-upgrade, and cargo persistence across saves, reloads, and docking.
- Added automatic-lander support and updated lander behavior and models.

### Gameplay and client changes

- Added the Curiosity Rover entity on Mars.
- Reworked the flag editor with layers, visibility controls, patterns, drawing tools, and undo/redo. Saved flags retain their layers when reopened.
- Updated team-flag synchronization and rendering.
- Improved fitted space-gear rendering and optional GeckoLib compatibility.
- Fixed Mars dust-storm shelter and breathable-air protection checks.
- Updated oxygen bubbles, sealing, airlocks, and vacuum-related behavior.
- Updated boss, dungeon, Moon-villager, and chunk-lifecycle handling.

### Addons and datapacks

- Added reloadable research-source descriptions for component-based schematics, including workbench acquisition hints.
- Added a fuel-capacity hook for rocket upgrades; the example fuel pods now add capacity and preserve their data across saves.
- Fixed recipe-builder namespaces and prefixed recipe advancement rewards.
- Fixed block-wide oxygen data replacement so every generated state receives the replacement flag.
- Fixed wrapped workbench patterns to match their left and right ingredient lists correctly.
- Fixed prefilled module pages so results appear immediately after the ingredient layout changes.
- Changed `or` travel predicates so any child allowance satisfies that composite. Travel across fitted parts still requires at least one allowance and no blocking part.
- Made atmospheric breathability account for oxygen partial pressure.
- Fixed stale celestial-body bindings and added explicit cache invalidation for addon registry changes.
- Made shared recipe-generation helpers available on both loaders and added a native NeoForge addon example.
- Completed the development examples with tier-4 models, module and schematic recipes, ion-engine research hints, and flight data for Andromeda Prime.
- Added datapack guides for parts, recipes, research, upgrades, planets, galaxies, flight, skies, models, and oxygen data.

### Updating

- Install the jar for your loader and Minecraft 1.21.1. Do not install both loader builds together.
- Back up existing worlds before updating this pre-alpha build.
- Restart the world or server after changing configured parts, celestial bodies, galaxies, flight entries, or dimensions. Recipes, loot, tags, oxygen data, and research hints support `/reload`.
- Example addon content under the test namespaces is development material; it is not included as normal release content.