# Create: Gradus (Forge 1.20.1)

A [Create](https://github.com/Creators-of-Create/Create) add-on that puts kinetic transmission into tiers, in the
spirit of Greate.

Every shaft, cogwheel and gearbox has a **tier**, and each tier has a **top speed** and a **stress limit**. When any
part of a network turns faster than its tier allows, or the network asks more stress of it than its tier can take,
the **whole network stalls**, exactly like an overstressed network. By default nothing breaks: upgrade the weak part
(or slow down, or take load off) and the network starts again by itself. Create's own parts are the first tier, so
the mod changes how every Create base is planned: heavy power travels on metal, light branches can stay andesite.

This branch is the **Minecraft 1.20.1 / Forge** version. The 1.21.1 / NeoForge version is on the `1.21.1` branch.

## Requirements

| | |
|---|---|
| Minecraft | 1.20.1 |
| Loader | Forge 47 |
| [Create](https://www.curseforge.com/minecraft/mc-mods/create) | 6.0.8 or newer 6.0.x |
| [Patchouli](https://www.curseforge.com/minecraft/mc-mods/patchouli) | 1.20.1-85 or newer (required, for the guide book) |
| [KubeJS](https://www.curseforge.com/minecraft/mc-mods/kubejs) | optional, 2001.6 or newer (with Rhino and Architectury) |

Install on both client and server.

## Tiers (defaults)

| Tier | Parts | Top speed | Stress limit |
|---|---|---|---|
| Andesite | Create's own shaft, cogwheels, gearbox, encased shafts and cogs, girder shafts, belts, chain drives, clutch, gearshifts, speed controller, chain conveyor | 64 RPM | 2,048 SU |
| Bronze | Bronze Shaft, Cogwheel, Large Cogwheel, Gearbox, Vertical Gearbox | 96 RPM | 4,096 SU |
| Wrought Iron | Wrought Iron parts | 128 RPM | 8,192 SU |
| Steel | Steel parts | 192 RPM | 16,384 SU |
| Black Steel | Black Steel parts | 256 RPM | no limit |

- **Speed** is checked on every part at its own speed, so the fast side of a cogwheel step-up needs the stronger cog.
- **Stress** is the network's stress (what its machines use); the server config can switch it to the network's
  capacity instead. A network is only as strong as its weakest part.
- Generators and machines have no tier unless a pack gives them one.
- When a network stalls, the part that caused it is the weakest one that is over a limit (speed before stress), so
  the goggles always point at the part to upgrade first.

## Blocks and items

For each metal (bronze, wrought iron, steel, black steel):

| Item | Recipe |
|---|---|
| `<metal>_shaft` | 2 ingots stacked vertically, makes 4 |
| `<metal>_cogwheel` | shapeless: shaft + 1 ingot |
| `<metal>_large_cogwheel` | shapeless: shaft + 2 ingots, or cogwheel + 1 ingot |
| `<metal>_gearbox` | 4 cogwheels around an Andesite Casing |
| `<metal>_vertical_gearbox` | shapeless from the gearbox, and back |

"Ingot" is the item tag `creategradus:ingredients/<metal>` (by default `#forge:ingots/<metal>` and
`tfc:metal/ingot/<metal>`). When no installed mod fills that tag, fallback recipes load instead and use copper
ingots (bronze), iron ingots (wrought iron), iron blocks (steel) and netherite scrap (black steel).

- **Encasing:** andesite and brass casings go on metal shafts, cogwheels and large cogwheels just as on Create's,
  and the encased block keeps its tier (`<casing>_encased_<metal>_<part>`, for example `brass_encased_steel_shaft`).
  Sneak with a wrench to take the casing off; you get the metal part back. Casings next to each other connect.
- **Gearboxes** show shaft ends in their own metal.
- Create's **metal girder** can't be put on a metal shaft (Create's girder shaft is an andesite part). A metal shaft
  placed in front of a steam engine stays a metal shaft (Create's powered shaft has no tier).
- **Engineer's Goggles** show a part's tier, its speed against the top speed and the network stress against the
  limit; on a stalled network they name the part, its position and the limit it broke. Item tooltips show the
  tier and limits.

## Guide book and Ponder

**The Wright's Gradus** is a Patchouli book. Craft it from a book and any metal part (item tag
`creategradus:guide_catalysts`); the part stays in the crafting grid. It explains the tiers, every part, why
networks stall and how to plan a line, with tasks gated by advancements (craft a metal part, see a network stall,
get it running again).

Hold **W** over any metal part, or over Create's shafts, cogwheels, gearboxes, belts and chain drives, for Ponder
scenes on speed limits, stress limits, speeding up past a tier with cogwheels, and encasing metal parts. The metal
parts are grouped under the Tiered Kinetic Parts tag in the Ponder index and also join Create's kinetic relays tag.

## For modpack makers

Everything below can be changed without touching the jar. Example scripts: [`examples/kubejs`](examples/kubejs).

### Tier files

`data/<namespace>/gradus/tiers/<name>.json`. The defaults are `creategradus:andesite`, `bronze`, `wrought_iron`,
`steel` and `black_steel`; add as many tiers as you like, or replace a default with a datapack file of the same id.

```json
{ "order": 2, "max_rpm": 96, "max_stress": 4096, "color": "#D08A45",
  "name": "Bronze", "blocks": ["#creategradus:tiers/bronze", "some:block"] }
```

| Field | Meaning |
|---|---|
| `order` | Strength. When a block is in several tiers, the highest order wins. Weaker tiers are blamed first in a stall. |
| `max_rpm` | Top speed in RPM. 0 or missing: no speed limit. |
| `max_stress` | Stress limit in SU. 0 or missing: no stress limit. |
| `name` | Optional display name; otherwise the lang key `creategradus.tier.<namespace>.<name>`. |
| `color` | Optional `#RRGGBB` for tooltips and goggles. |
| `blocks` | Optional list of block ids and `#tags`. Default: `#creategradus:tiers/<name>`. |

### Tags

| Tag | Purpose |
|---|---|
| block `creategradus:tiers/<tier>` | Which blocks are in a tier. Any kinetic block works, including other mods' shafts, cogs, gearboxes or generators. |
| item `creategradus:ingredients/<metal>` | The metal used in that tier's recipes. When empty, the fallback recipes load. |
| item `creategradus:guide_catalysts` | Items that craft the guide book together with a book (and stay in the grid). |
| item `creategradus:metal_parts` | The metal parts; used by the "Metalwork" advancement. |

### Recipes

All recipes are normal JSON in `data/creategradus/recipes/` and can be removed or replaced with a datapack or KubeJS.
Ids: `creategradus:<metal>_<part>`, `creategradus:<metal>_large_cogwheel_from_little`,
`creategradus:<metal>_gearbox_from_conversion`, `creategradus:<metal>_vertical_gearbox_from_conversion`, the
fallbacks under `creategradus:fallback/...`, and the book `creategradus:wrights_gradus`.

The book recipe has its own type, `creategradus:crafting_shapeless_keep_catalyst`: a shapeless recipe whose result is
a Patchouli book and which leaves one `catalyst` in the grid.

```json
{ "type": "creategradus:crafting_shapeless_keep_catalyst", "book": "creategradus:wrights_gradus",
  "ingredients": [{"item": "minecraft:book"}, {"tag": "creategradus:guide_catalysts"}],
  "catalyst": {"tag": "creategradus:guide_catalysts"} }
```

### Server config

`<world>/serverconfig/creategradus-server.toml` (put a copy in `defaultconfigs/` for new worlds). Changes apply
while the game runs.

| Option | Default | Range | Meaning |
|---|---|---|---|
| `limits.limitSpeed` | true | | Stall a network when a part turns faster than its tier's `max_rpm`. |
| `limits.limitStress` | true | | Stall a network when its stress is over any part's `max_stress`. |
| `limits.stressBasis` | LOAD | LOAD, CAPACITY | Compare `max_stress` with the stress the machines use, or with all generator capacity on the network. |
| `limits.checkIntervalTicks` | 20 | 1 to 1200 | Safety-net re-check interval (networks are also checked whenever their stress or capacity changes). |
| `tiers.speedLimitMultiplier` | 1.0 | 0.01 to 100 | Multiplies every tier's `max_rpm`. |
| `tiers.stressLimitMultiplier` | 1.0 | 0.01 to 100 | Multiplies every tier's `max_stress`. |
| `tiers.tierOverrides` | [] | | Entries `"<tier id>=<max_rpm>,<max_stress>"` applied after the multipliers; 0 = no limit, -1 = keep the file's value. Example: `["creategradus:bronze=128,6000"]`. |
| `overload.overloadAction` | STALL | STALL, BREAK | STALL: the network stops until fixed. BREAK: if it is still stalled after `breakAfterTicks`, the part that caused it breaks and the rest runs again. |
| `overload.breakAfterTicks` | 100 | 0 to 72000 | With BREAK, how long a network stays stalled before the part breaks. |
| `overload.breakDropsItem` | true | | With BREAK, the broken part drops as an item. |

Tooltips and goggles always show the limits in force (tier file plus config); the server sends them to every client.

### Client config

`config/creategradus-client.toml`

| Option | Default | Meaning |
|---|---|---|
| `itemTooltips` | true | Show a part's tier and limits in its item tooltip. |
| `goggleTierInfo` | true | Show tier, speed and stress against the limits on the goggles (the stall reason is always shown). |

### KubeJS (optional)

Nothing here needs KubeJS; when it is installed, Create: Gradus adds:

- **Recipe type** `event.recipes.creategradus.crafting_shapeless_keep_catalyst(book, ingredients, catalyst)`.
- **Server events** in `GradusEvents`:
  - `stall`: a network is about to stall. `event.kind` (`"speed"` or `"stress"`), `event.tier`, `event.block`,
    `event.pos`, `event.value`, `event.limit`, `event.level`. `event.cancel()` lets the network keep running (it is
    not asked again while the cause stays the same).
  - `stallCleared`: a stalled network runs again; same fields, describing the old cause.
  - `partBreaking`: with `overloadAction = BREAK`, a part is about to break. Same fields plus
    `event.dropItem` / `event.setDropItem(false)`; `event.cancel()` keeps the part.
- **Binding** `Gradus`: `Gradus.tiers` (ids, weakest first), `Gradus.getTierOf('create:shaft')`,
  `Gradus.getMaxRpm('creategradus:bronze')`, `Gradus.getMaxStress(...)`, `Gradus.getStallReason(level, pos)`,
  `Gradus.isStalled(level, pos)`.
- **New tiers** need no registry hook: a tier is a data file plus a block tag, so a script can add one with
  `ServerEvents.highPriorityData` and `ServerEvents.tags`. New tiers can hold any existing block (another mod's shaft,
  a modded gearbox); Create: Gradus does not create new part blocks for them, since each metal part needs its own
  models and textures.

```js
// kubejs/server_scripts/gradus.js
ServerEvents.highPriorityData(event => {
  event.addJson('creategradus:gradus/tiers/red_steel.json', {
    order: 6, max_rpm: 256, name: 'Red Steel', color: '#B03A2E', blocks: ['#creategradus:tiers/red_steel']
  })
})
ServerEvents.tags('block', event => {
  event.add('creategradus:tiers/red_steel', 'somemod:red_steel_shaft')
})
ServerEvents.recipes(event => {
  event.recipes.creategradus.crafting_shapeless_keep_catalyst('creategradus:wrights_gradus',
    ['minecraft:book', 'create:andesite_alloy'], 'create:andesite_alloy')
})
GradusEvents.stall(event => {
  console.info(`${event.block} at ${event.pos}: ${event.value} > ${event.limit} (${event.kind})`)
  if (event.block == 'somemod:creative_shaft') event.cancel() // this part never stalls
})
GradusEvents.partBreaking(event => event.setDropItem(false))
```

### Java API

Other mods can use the same hooks: `dev.travelboy.creategradus.api.NetworkStallEvent` (cancellable),
`NetworkStallClearedEvent` and `PartOverloadBreakEvent` (cancellable) on `MinecraftForge.EVENT_BUS`, and the static helpers
in `GradusAPI`.

## Compatibility

- Works with any mod whose kinetic blocks use Create's networks. To give another mod's part a tier, add it to a
  `creategradus:tiers/<tier>` tag. Create Connected's parallel and six-way gearboxes are in the andesite tier by
  default when that mod is installed.
- Contraptions are not affected (they don't run kinetic networks while moving).
- TerraFirmaCraft metals are used automatically through `tfc:metal/ingot/<metal>`.

## Building from source

```
gradlew build              # the jar, in build/libs
gradlew runGameTestServer  # 24 GameTests: limits, step-ups, gearboxes, casings, clearing stalls, datapack and
                           # config overrides (also live), a cancelled stall event, the BREAK overload action
gradlew runClient -PwithKubeJS   # dev client with KubeJS, Rhino and Architectury, to try scripts
```

`python tools/gen_assets.py 1.20.1` and `python tools/gen_book.py 1.20.1` regenerate the assets, data and book;
`python tools/gen_ponder.py` writes the Ponder structures and copies the scene text into the lang file.

Branches: `1.21.1` (NeoForge) and `1.20.1` (Forge, this one, checked out as a worktree in the sibling `1.20.1`
folder of the `1.21.1` checkout).

## License and credits

MIT, see [LICENSE](LICENSE). By Travelboy22. The metal textures are recoloured from Create's own (MIT). Inspired by
Greate.
