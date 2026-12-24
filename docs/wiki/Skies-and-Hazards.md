# Skies and hazards

## Planet sky

Set `effects` to `galacticraft:space` in the dimension type and add a `sky` object to the planet's `config`. Andromeda Prime has:

```json
{
  "sky_color": 2754629,
  "fog_color": 1706540,
  "sun_size": 3.0,
  "star_brightness": 0.8
}
```

From [andromeda_prime.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft-test/galacticraft/celestial_body/andromeda_prime.json).

| Field | Default | Meaning |
| --- | --- | --- |
| `sky_color` | `0` | RGB color as a decimal number. 0 gives a black sky with stars out all day. |
| `fog_color` | `0` | RGB color as a decimal number. |
| `sun_size` | `2.0` | Size of the sun. 0 hides it. |
| `star_brightness` | `1.0` | Star brightness from 0 to 1. |
| `post_effect` | None | Full-screen shader effect. |

Decimal 2754629 is `#2A0845` in hex. The sky and fog get darker at night.

The stock [Mars body](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/galacticraft/celestial_body/mars.json) uses a `post_effect`, defined in [shaders/post/mars.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/resources/assets/galacticraft/shaders/post/mars.json). Your own shaders go in the resource pack.

## Sun and nearby bodies

The star and other planets in the sky come from their [flight entries](Physical-Spaceflight#in-the-sky).

## Hazard tags

A planet gets a hazard by being in one of these celestial body tags:

| Tag | Stock planet | Effect |
| --- | --- | --- |
| `galacticraft:dust_storms` | Mars | Storms that blind, slow, push and hurt players in the open. A roof keeps them out. |
| `galacticraft:solar_flares` | Mercury | Flares that blind and burn players under open sky. |
| `galacticraft:gas_giant` | Jupiter | Jupiter's pressure, temperature, storms and cloud fog. Travel needs an Atmospheric Entry Shield, and Atmospheric Collectors work. |

To give Prime dust storms, add this file:

`data/galacticraft/tags/galacticraft/celestial_body/dust_storms.json`

[dust_storms.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/galacticraft/tags/galacticraft/celestial_body/dust_storms.json)

```json
{
  "replace": false,
  "values": [
    "galacticraft-test:andromeda_prime"
  ]
}
```

The first folder after `data/` has to be `galacticraft`, because it is Galacticraft's tag. The same file under `data/examplepack/` makes a new tag that nothing reads.

How often storms and flares happen and how strong they are is set in the config, for all planets at once. The gas giant tag uses Jupiter's own heights for pressure and temperature, so it only fits a world built like Jupiter.
