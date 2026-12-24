# Models and resources

Models, textures and translations go in a resource pack. On a server, each player needs the pack installed.

## Part models

`config.model` is the full path of a model descriptor, including `models/misc/` and `.json`. The ion engine uses `galacticraft:models/misc/rocket_engine_tier_2.json`. Galacticraft only loads descriptors from `assets/<namespace>/models/misc/`.

If a mod registers a renderer for the part, that renderer is used and `model` is ignored.

A part with no renderer and no `model` is invisible, and the log says `No rocket part renderer registered for ...`. A `model` path that does not exist also makes the part invisible, but nothing is logged.

## Model descriptor

[rocket_engine_tier_2.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/resources/assets/galacticraft/models/misc/rocket_engine_tier_2.json) loads an OBJ model:

```json
{
  "galacticraft:type": "galacticraft:obj",
  "model": "galacticraft:models/misc/rocket_engine_tier_2.obj",
  "mtl": "galacticraft:models/misc/rocket_engine_tier_2.mtl",
  "paint_texture": "galacticraft:obj/rocket_engines_paint"
}
```

Textures are named in the `.mtl` file. For a part that can be painted, end the name of the painted material with `_paint` and put its paint texture in `paint_texture`.

The descriptor sets how a part looks. Its size and the position of the parts above it come from [`layout`](Rocket-Parts#layout).

## Names

A part's translation key is `rocket_<slot>.<namespace>.<entry>`. For the ion engine, in `assets/examplepack/lang/en_us.json`:

[en_us.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/assets/examplepack/lang/en_us.json)

```json
{
  "rocket_engine.examplepack.ion": "Ion Engine"
}
```

Galaxies and celestial bodies set their `name` and `description` in the datapack, as text components. Use `{"translate": "your.key"}` there if you want to translate them.

Press F3+T to reload the resource pack after a change.
