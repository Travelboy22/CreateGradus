# Create: Gradus (Forge 1.20.1)

A [Create](https://github.com/Creators-of-Create/Create) add-on that puts kinetic transmission into tiers, in the
spirit of Greate. Requires Create 6.0.8 and [Patchouli](https://modrinth.com/mod/patchouli).

Every shaft, cogwheel and gearbox has a **tier**, and each tier has a **top speed** and a **stress limit**. When any
part of a network turns faster than its tier allows, or the network's stress is more than a part's tier can take,
the **whole network stalls**, exactly like an overstressed network. Nothing breaks: upgrade the weak part (or slow
down, or take load off) and the network starts again by itself.

This branch is the **Minecraft 1.20.1 / Forge** version, built against **Create 6.0.8**. The 1.21.1 / NeoForge
version is on the `1.21.1` branch.

## Tiers (defaults)

| Tier | Parts | Top speed | Stress limit |
|---|---|---|---|
| Andesite | Create's own shaft, cogwheels, gearbox, encased shafts and cogs, girder shafts, belts, chain drives, clutch, gearshifts, speed controller, chain conveyor | 64 RPM | 2,048 SU |
| Bronze | Bronze Shaft, Cogwheel, Large Cogwheel, Gearbox | 96 RPM | 4,096 SU |
| Wrought Iron | Wrought Iron parts | 128 RPM | 8,192 SU |
| Steel | Steel parts | 192 RPM | 16,384 SU |
| Black Steel | Black Steel parts | 256 RPM | no limit |

- **Speed** is checked on every part at its own speed, so the fast side of a cogwheel step-up needs the stronger cog.
- **Stress** is the network's stress (what its machines use); the server config can switch it to the network's
  capacity instead. A network is as strong as its weakest part.
- Generators and machines have no tier unless a pack gives them one.
- **Engineer's Goggles** show a part's tier, its speed against the top speed and the network stress against the
  limit; on a stalled network they name the part, its position and the limit it broke. Item tooltips show the
  tier and limits.
- Metal shafts, cogwheels and large cogwheels can be encased with andesite or brass casing, like Create's, and keep
  their tier (`<casing>_encased_<tier>_<part>`, for example `brass_encased_steel_shaft`). A wrench (sneaking) takes the
  casing off again. Metal gearboxes show shaft ends in their own metal.
- Create's metal girder can't be put on a metal shaft (Create's girder shaft is an andesite part). A metal shaft
  placed in front of a steam engine stays a metal shaft (Create's powered shaft has no tier).

## For modpacks (datapacks and KubeJS)

- **Tier files:** `data/<namespace>/gradus/tiers/<name>.json`
  ```json
  { "order": 2, "max_rpm": 96, "max_stress": 4096, "color": "#D08A45",
    "name": "Bronze", "blocks": ["#creategradus:tiers/bronze", "some:block"] }
  ```
  `order`: strength (when a block is in several tiers the highest wins). `max_rpm` / `max_stress`: 0 or missing
  means no limit. `name`: optional, otherwise the lang key `creategradus.tier.<namespace>.<name>`. `blocks`:
  optional, block ids and `#tags`, default `#creategradus:tiers/<name>`. Add as many tiers as you like.
- **Block tags** `creategradus:tiers/<tier>` decide which blocks are in a tier. Any kinetic block can be added, for
  example a generator or another mod's gearbox.
- **Recipes** use the item tags `creategradus:ingredients/<tier>` (by default `forge:ingots/<metal>` and
  `tfc:metal/ingot/<metal>`). If a tag is empty, fallback recipes (`creategradus:fallback/...`) use copper ingots,
  iron ingots, iron blocks and netherite scrap.
- **Server config** (`creategradus-server.toml`): `limitSpeed`, `limitStress`, `stressBasis` (LOAD or CAPACITY),
  `checkIntervalTicks`.
- KubeJS examples: [`examples/kubejs`](examples/kubejs).

## Guide book

**The Wright's Gradus**, a Patchouli book. Craft it from a book and any metal part; the part stays in the grid. Tasks
are gated by advancements (craft a metal part, see a network stall, get it running again).

## Ponder

Hold W over any metal part, or over Create's shafts, cogwheels, gearboxes, belts and chain drives, for scenes on
speed limits, stress limits, speeding up past a tier with cogwheels, and encasing metal parts. The metal parts are
grouped under the Tiered Kinetic Parts tag in the ponder index and also join Create's kinetic relays tag.

## Building and testing

`gradlew build` makes the jar; `gradlew runGameTestServer` runs 15 GameTests (speed and stress limits, cog
step-ups, gearboxes, clearing a stall by slowing down, upgrading or removing load, and a datapack tier override).
`python tools/gen_assets.py 1.20.1` and `python tools/gen_book.py 1.20.1` regenerate the assets, data and book;
`python tools/gen_ponder.py` writes the ponder structures and copies the scene text into the lang file.

## Credits

By Travelboy22. MIT licensed. The metal textures are recoloured from Create's own (MIT). Inspired by Greate.
