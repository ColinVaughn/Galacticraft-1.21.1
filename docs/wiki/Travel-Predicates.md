# Travel predicates

Every part on a rocket has a travel rule that answers `allow`, `block` or `pass` for each planet. The rocket can go there if at least one part says `allow` and none says `block`. Boosters and upgrades count too.

A rocket with a missing cone, body, fins or engine cannot travel. The same goes for one with a part from a datapack that was removed.

## Rule types

The rule goes in the part's `config.predicate`.

| Type | `config` | Behavior |
| --- | --- | --- |
| `galacticraft:access_weight` | `{ "weight": 4, "default": "pass" }` | Allows bodies up to that weight and blocks heavier ones. Answers `default` for bodies that have no weight; if left out, that is `pass`. |
| `galacticraft:constant` | `"pass"`, `"block"`, or `"allow"` | Always returns that value. |
| `galacticraft:default` | `{}` | Always returns `pass`. |
| `galacticraft:and` | Array of rules | Returns `block` if any child blocks, otherwise `allow` if any child allows, otherwise `pass`. |
| `galacticraft:or` | Array of rules | Returns `allow` if any child allows, otherwise `block` if any child blocks, otherwise `pass`. |

## Ion engine rule

From [ion.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/test/resources/data/examplepack/galacticraft/rocket_engine/ion.json), inside `config.predicate`:

```json
{
  "type": "galacticraft:access_weight",
  "config": {
    "weight": 2
  }
}
```

The stock parts work the same way: tier 1 parts have weight 1, tier 2 parts 2, and tier 3 parts 3. The lowest weight on the rocket is the limit.

## Destination weights

A planet's weight is the `access_weight` in its [body file](Planets-and-Dimensions).

| Weight | Stock bodies |
| --- | --- |
| 0 | Earth |
| 1 | Moon |
| 2 | Mars, Venus |
| 3 | Mercury, Asteroids, Jupiter |
| 4 | Andromeda Prime, from the example files |

## Other limits

Two checks are separate from the parts' rules. Bodies in the [gas giant tag](Skies-and-Hazards#hazard-tags) need an Atmospheric Entry Shield. If a server turns on `telescope_required_for_travel` (off by default), players must first observe a stock planet through a telescope. That option does not affect planets from datapacks.
