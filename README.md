# Galacticraft Nova

[![](https://img.shields.io/github/actions/workflow/status/ColinVaughn/Galacticraft-1.21.1/build.yml?style=flat-square&logo=github)](https://github.com/ColinVaughn/Galacticraft-1.21.1/actions/workflows/build.yml)
[![](https://img.shields.io/github/issues/ColinVaughn/Galacticraft-1.21.1?style=flat-square&logo=github)](https://github.com/ColinVaughn/Galacticraft-1.21.1/issues)

An unofficial fork of [Team Galacticraft's](https://github.com/TeamGalacticraft/Galacticraft) Minecraft 1.21.1 branch, for Fabric and NeoForge. It was called Galacticraft - Boobcat Edition up to version 5.4.29.

Players build a rocket at a workbench, fuel it and fly to other worlds. What a rocket can reach depends on the tier of its parts:

| Rocket | Reaches |
| --- | --- |
| Tier 1 | The Moon |
| Tier 2 | Mars and Venus |
| Tier 3 | Mercury, the Asteroids and Jupiter |

Jupiter also needs an Atmospheric Entry Shield in your inventory.

The fork adds Mercury, new Moon biomes, Mars dust storms, separate models for tier 2 and tier 3 rockets, cargo rockets and the astro miner. [CHANGELOG.md](CHANGELOG.md) lists what changed in each release.

Galacticraft itself is Team Galacticraft's work. They do not run, endorse or support this fork, so report its bugs [here](https://github.com/ColinVaughn/Galacticraft-1.21.1/issues).

## Install

Download the Fabric or NeoForge jar from the [releases page](https://github.com/ColinVaughn/Galacticraft-1.21.1/releases). You also need Java 21, [Architectury API](https://modrinth.com/mod/architectury-api) and [Bad Packets](https://modrinth.com/mod/badpackets), plus Fabric API on Fabric.

When updating from Boobcat Edition, back up your worlds and delete the old jar. The mod ID is still `galacticraft`, so worlds, configs, datapacks and addons carry over. If the old jar is still in the mods folder, the game loads the newer of the two and shows a message on the title screen.

Addons made for Galacticraft 4 (Minecraft 1.12.2 and earlier) do not work with this version.

## Datapacks and addons

Datapacks can add rocket parts, recipes, planets and star systems. Start with the [datapack guide](docs/addon-guide.md).

## Build from source

You need JDK 21. On Linux and macOS, use `./gradlew`.

```powershell
.\gradlew.bat :fabric:remapJar :neoforge:remapJar
.\gradlew.bat :fabric:test
.\gradlew.bat :fabric:runClient
```

The jars are written to `fabric/build/libs` and `neoforge/build/libs`.

After changing a data provider, run `:fabric:runDatagen`. Run `:fabric:runGametest` as a separate command afterwards, or it loads the old resources.

The Moon and Jupiter shader tests need a GPU and are skipped by default. To run the Moon test with frame timings:

```powershell
$env:GC_SHADER_GL_TEST='1'
$env:GC_SHADER_BENCHMARK='1'
.\gradlew.bat :fabric:test --tests '*MoonSurfaceShaderTest'
```

The timings cover the Moon lighting pass only. Players can turn that effect down or off with Moon Surface Lighting Strength in the config screen (needs Cloth Config, plus Mod Menu on Fabric).

## Contributing

Open pull requests against `main`. Run `spotlessCheck`, `pmdMain` and `:fabric:test` first; the build workflow runs the same checks after a merge.

Translations are JSON files in [fabric/src/main/resources/assets/galacticraft/lang](fabric/src/main/resources/assets/galacticraft/lang). `en_us.json` is generated from `GCTranslationProvider.java`.

## License

[MIT](LICENSE)
