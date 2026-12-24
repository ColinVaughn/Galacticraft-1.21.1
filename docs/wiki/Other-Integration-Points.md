# Oxygen blocks

`data/<namespace>/oxygen/blocks.json` sets how much oxygen each block state gives to an oxygen collector. The file is an array.

This is the first entry of the stock [blocks.json](https://github.com/ColinVaughn/Galacticraft-1.21.1/blob/main/fabric/src/main/generated/data/galacticraft/oxygen/blocks.json):

```json
[
  {
    "amount": 1.0,
    "blockState": {
      "Name": "minecraft:oak_leaves",
      "Properties": {
        "distance": "1",
        "persistent": "false",
        "waterlogged": "true"
      }
    }
  }
]
```

| Field | Default | Meaning |
| --- | --- | --- |
| `blockState` | Required | Block ID and state properties. |
| `amount` | Required | Oxygen the block gives. |
| `replace` | `false` | Set to `true` to change a state that another file already lists. |

An entry matches one exact state. The one above covers oak leaves only at distance 1, not placed by a player, and waterlogged. Every other combination needs its own entry.

## Default amounts

The stock file gives 1.0 to leaves that grew naturally and 0.75 to crops. Leaves and crops that no file lists give 0.75, and all other blocks give 0. A mod's block can also compute its own amount in code, and the file does not affect it.

## Changing an amount

Without `"replace": true`, the first amount loaded is kept and the log says `Duplicate oxygen data for block ...`. Files in the same namespace load in datapack order. The order of different namespaces is not fixed, so put overrides of the stock amounts in `data/galacticraft/oxygen/blocks.json`.

If any entry in a file has a missing field or an unknown block, the whole file is ignored and nothing is logged. Only broken JSON is reported, as `Skipped oxygen data file`.

Run `/reload` after a change.
