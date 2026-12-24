# Galacticraft Nova

An unofficial fork of [Galacticraft](https://github.com/TeamGalacticraft/Galacticraft) for Minecraft 1.21.1, on Fabric and NeoForge. Build a rocket, fuel it and fly to the Moon, Mars, Venus, Mercury, the Asteroids and Jupiter.

![Two Tier 2 rockets flying past Jupiter](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/hero-jupiter-flyby.jpg)

> **Updating from Galacticraft - Boobcat Edition?** This is the same mod with a new name. Back up your worlds, delete the old jar and install this one. The mod ID is still `galacticraft`, so worlds, servers, configs and addons keep working.

***

## What this fork adds

Galacticraft Nova is built on Team Galacticraft's 1.21.1 branch. This table compares the two as of December 2026.

|                     | Upstream 1.21.1 branch     | Galacticraft Nova                                                     |
| ------------------- | -------------------------- | --------------------------------------------------------------------- |
| Mod loaders         | Fabric                     | Fabric and NeoForge                                                   |
| Places to land      | Moon, Venus, Asteroids     | Moon, Venus, Asteroids, **Mars, Mercury, Jupiter**                    |
| Space travel        | Planet selection screen    | Planet selection screen, or fly there yourself (optional)             |
| Weather and events  | Falling meteors            | Meteor showers, dust storms, volcanic eruptions, solar flares         |
| Vehicles            | Rocket, Buggy              | Also the Cloud Diver, Astro Miner and Cargo Rocket                    |
| Mod integrations    | Recipe viewers, tooltips   | Also AE2, Refined Storage, Create, Mekanism, CC: Tweaked and others  |

### How far each rocket goes

| Rocket | Reaches                        |
| ------ | ------------------------------ |
| Tier 1 | The Moon                       |
| Tier 2 | Mars and Venus                 |
| Tier 3 | Mercury, the Asteroids, Jupiter |

Jupiter also needs an Atmospheric Entry Shield in your inventory.

***

## Fly through space

Turn on **Experimental physical spaceflight** in the config and your rocket no longer opens a menu when it leaves the atmosphere. You steer it between the planets with your crew on board, then fly into the one you want to land on. It is a server setting and is off by default. Space stations and planets from addons still use the selection screen.

![Approaching Earth with the flight display showing speed, fuel and distance](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/spaceflight-hud.jpg)

***

## Planets

### Jupiter

There is no ground here, only cloud banks you can walk on and a long way down. Pressure and temperature become dangerous as you descend.

*   Cloud regions include Amber Belts, Crystal Fronts, Calm Eyes and Red Vortexes.
*   The Cloud Diver carries you between the clouds. It has its own power, oxygen, hull and cargo hold.
*   Look for weather stations, research facilities and wrecks to salvage.
*   Cloud Rays, Static Jellies and Salvage Drones live here.

![A Cloud Diver above Jupiter's clouds, with a Static Jelly and a Cloud Ray](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/jupiter.jpg)

The Stormheart Leviathan is the boss of Jupiter. You face it at a Stormheart Citadel.

![The Stormheart Leviathan over a Stormheart Citadel](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/jupiter-leviathan.jpg)

### Mercury

Open ground at noon reaches over 400 °C, while cold-trap craters near the poles never thaw. Shade makes a real difference, and hot ground needs isothermal padding with a Reflective Coating.

*   Solar panels make five times the power here, but overheat at noon unless you cool them.
*   Solar flares hit anyone caught in the open.
*   Dusk Skitters ambush at dusk, and Magma Eels lunge out of lava.

![A Tier 3 rocket on Mercury under a large Sun](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/mercury.jpg)

The Caloris Sentinel guards a vault under the Caloris basin.

![The Caloris Sentinel and a Dusk Skitter on Mercury](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/mercury-sentinel.jpg)

### Mars

Mars has highlands, canyons, dunes, volcanic regions and icy poles.

*   Slimelings hatch from eggs found on Mars. Tame, feed and breed them, and give one an Inventory Bag to carry your things.
*   Curiosity Rovers drill for samples and leave you alone unless you attack them.
*   Bacterial Sludge pools in the caves, and the dungeon boss is a giant Creeper.

![Slimelings, a Curiosity Rover and a Tier 2 rocket below a Martian volcano](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/mars.jpg)

Dust storms roll in from time to time. They cut solar power and bury panels in dust, and the worst of them hurt anyone outside.

![The same spot on Mars during a dust storm](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/mars-dust-storm.jpg)

### Venus

Volcanoes are part of the landscape: wide shield volcanoes, steep stratovolcanoes and small cinder cones. They rumble before they erupt, then throw out ash, lava fountains and Lava Bombs.

*   New regions include Sulfur Flats, Lava Channels and Lava Seas.
*   Lava tubes hide loot chests, and some calderas hold an abandoned outpost.
*   Fumaroles power geothermal generators.
*   The dungeon boss is the Spider Queen.

![A stratovolcano erupting on Venus](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/venus-volcano.jpg)

### The Moon

*   Two new biomes: Ray Crater Fields and the rare Cheese Grove, where cheese trees grow.
*   Large caves are home to Lunar Burrowers. Tame one with moon cheese, saddle it and dig.

![A saddled Lunar Burrower and its young in a Cheese Grove](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/moon.jpg)

### The Asteroids

The belt now has carbonaceous, frozen and metallic regions, and a dungeon to raid.

***

## Rockets and vehicles

![A Buggy and Astro Miner in front of a Cargo Rocket and the Tier 3, 2 and 1 rockets](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/vehicles.jpg)

*   **Tier 2 and Tier 3 rockets** have their own parts, models and schematics.
*   **The Astro Miner** digs tunnels by itself, then returns to its base to unload and recharge.
*   **The Cargo Rocket** carries items between launch pads. A Launch Controller can schedule its flights.
*   **The Cloud Diver** flies on Jupiter.

Choose a cone, body, fins and engine at the Rocket Workbench, mix tiers if you like, then paint the result. A finished rocket can go back in for a refit.

![A mixed-tier rocket in the Rocket Workbench](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/rocket-workbench.jpg)

***

## Machines

![New machines on display on the Moon](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/machines.jpg)

*   **Water and gas:** Water Pump, Moisture Condenser, Water Electrolyzer, Gas Liquefier, Methane Synthesizer and Fluid Tank.
*   **Power:** Geothermal Generator, Energy Storage Cluster, Heat Sink and Surge Arrestor, plus colored aluminum wires.
*   **Cargo and travel:** Cargo Loader, Cargo Unloader, Launch Controller and Short Range Telepad.
*   **Meteor defense:** a Radar tracks incoming meteors, and a Cannon shoots them down.
*   **Building:** Terraformer, Painter and Deconstructor.
*   **Jupiter:** machines for collecting gas, storing lightning and keeping a base safe.

### Telescope

Look at the planets from any world, including the Overworld, at up to 300x zoom. Servers can require players to observe a planet before they are allowed to fly there.

![The Moon seen through the telescope from the Overworld](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/telescope.jpg)

***

## Space stations

Stations show the planet they orbit below you. When you arrive, your rocket, launch pad and cargo land in a parachest.

![A new space station above Earth](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/space-station.jpg)

Server owners can turn station building off, choose which planets allow it, or put every station around a planet in one shared dimension so that players can visit or raid each other.

### Team flags

Draw your team's flag with layers, shapes, patterns and undo, then craft it as a Team Flag and plant it wherever you land.

![The team flag editor](https://raw.githubusercontent.com/ColinVaughn/Galacticraft-1.21.1/main/docs/images/curseforge/flag-editor.jpg)

***

## Works with other mods

These are all optional. Nothing extra loads unless the other mod is installed.

| Mod                                       | What you get                                                               |
| ----------------------------------------- | -------------------------------------------------------------------------- |
| Applied Energistics 2 (NeoForge), Refined Storage | Storage networks connect to machines, parachests and the Astro Miner base |
| Create (NeoForge)                         | Crushing and compacting recipes, and a Kinetic Generator                   |
| Mekanism (NeoForge)                       | Galacticraft gases in Mekanism pipes and tanks                             |
| CC: Tweaked                               | Read and control machines from computers                                   |
| Simple Voice Chat                         | Voices fade in thin air, and frequency modules work as radios              |
| Cold Sweat (NeoForge), Thermoo            | Planet temperatures affect body temperature                                |
| JourneyMap, Xaero's maps                  | Rocket landing sites as waypoints                                          |
| Sable                                     | Ships hold air and feel each planet's gravity                              |
| Jade                                      | Machine, sealer and rocket details in the tooltip                          |
| Lootr                                     | Each player gets their own dungeon loot                                    |
| Farmer's Delight                          | Moon cheese and burger recipes                                             |
| LambDynamicLights                         | Meteors light up their surroundings                                        |

JEI, REI and EMI show Galacticraft recipes. Hostile mobs from other mods also evolve to breathe in space, which can be turned off.

***

## Settings

Every option is in the in-game config screen. It needs Cloth Config, plus Mod Menu on Fabric. You can change how often storms, flares, meteors and eruptions happen, stop them from breaking blocks or hurting players, or turn them off. If Jupiter runs slowly, turn off its 3D clouds.

***

## Requirements

|               |                                                                       |
| ------------- | --------------------------------------------------------------------- |
| Minecraft     | 1.21.1                                                                |
| Java          | 21                                                                    |
| Fabric        | Fabric Loader 0.15.3 or newer and Fabric API 0.116.18+1.21.1 or newer |
| NeoForge      | 21.1.173 or newer                                                     |
| Both loaders  | Architectury API 13.0.6 or newer, and Bad Packets 0.8.2 or newer      |

Use the file that matches your loader, and install the same version on the client and the server. Addons made for Galacticraft 4 (Minecraft 1.12.2 and older) do not work.

***

## Credits and license

Galacticraft is made by [Team Galacticraft](https://github.com/TeamGalacticraft/Galacticraft) and released under the MIT License. They do not run, endorse or support this fork. Please report problems with it to us, not to them.

Galacticraft Nova is made by Boobcat and is also under the MIT License.

## Links

*   [Report a bug](https://github.com/ColinVaughn/Galacticraft-1.21.1/issues)
*   [Discord](https://discord.gg/dPY6zmHtr5)
*   [Changelog](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/CHANGELOG.md)
*   [Source code](https://github.com/ColinVaughn/Galacticraft-1.21.1)
*   [Guide for datapacks and addons](https://github.com/ColinVaughn/Galacticraft-1.21.1/wiki)
