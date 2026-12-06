# Create: Gradus 1.0.0 (Minecraft 1.21.1 NeoForge and 1.20.1 Forge)

First release. The same features on both versions: NeoForge 1.21.1 with Create 6.0.10, and Forge 1.20.1 with Create 6.0.8.

## New: transmission tiers

- Five tiers with a top speed and a stress limit each. Defaults: andesite 64 RPM / 2,048 SU, bronze 96 / 4,096, wrought iron 128 / 8,192, steel 192 / 16,384, black steel 256 / no stress limit.
- Create's shaft, cogwheels, gearbox, encased shafts and cogs, girder shaft, belts, encased chain drive, adjustable chain gearshift, clutch, gearshifts, rotation speed controller and chain conveyor are in the andesite tier. Create Connected's parallel and six-way gearboxes join it when that mod is installed.
- Speed is checked on every part at its own RPM. Stress is the network's load (or its capacity, by config) checked against every part's tier.
- A network over a limit stalls: every member is marked overstressed, the same way Create shows an overloaded network. When several parts are over, the weakest tier is blamed first, speed before stress.
- The stall reason (part, position, kind, value and limit) is synced to clients and shown on Engineer's Goggles. Goggles also show every part's tier with its speed and the network stress against the limits; item tooltips show the tier and limits.
- Networks are re-checked whenever Create recalculates their stress or capacity, and every `checkIntervalTicks` as a safety net.

## New: metal parts

- For bronze, wrought iron, steel and black steel: shaft, cogwheel, large cogwheel, gearbox and vertical gearbox. They use Create's own block entity classes, so they behave exactly like Create's parts on networks and in contraptions.
- Recipes: shaft from 2 ingots (makes 4), cogwheel from shaft + ingot, large cogwheel from shaft + 2 ingots or cogwheel + ingot, gearbox from 4 cogwheels around an Andesite Casing, vertical gearbox converts both ways.
- Ingots are the item tags `creategradus:ingredients/<metal>` (defaults `#c:ingots/<metal>` on 1.21.1, `#forge:ingots/<metal>` on 1.20.1, plus `tfc:metal/ingot/<metal>`). When a tag is empty, the `creategradus:fallback/...` recipes load instead, using copper ingots, iron ingots, iron blocks and netherite scrap.
- Andesite and brass casings encase metal shafts, cogwheels and large cogwheels through Create's encasing registry. The encased blocks (`<casing>_encased_<metal>_<part>`) keep their tier, drop the metal part, connect their casing textures, and a sneak-wrench gives the metal part back.
- Metal gearboxes render their shaft ends in their own metal.
- Create's metal girder is refused on metal shafts, since the girder shaft would turn them into an andesite part.

## New: guide book, advancements and Ponder

- The Wright's Gradus (Patchouli): getting started, the tiers, every part with its recipes, stalls and planning, pack-maker notes, and two tasks gated by advancements. Crafted with the recipe type `creategradus:crafting_shapeless_keep_catalyst` from a Book and any item in `creategradus:guide_catalysts`; the catalyst stays in the grid.
- Recipe pages only look up the recipe that actually loaded (main or fallback), so Patchouli logs no missing-recipe warnings.
- Advancements: Metalwork (have a metal part), Too Much for It (see a network stall), Back in Motion (get it running again).
- Ponder scenes for speed limits, stress limits, cogwheel speed-ups past a tier and encasing. They are attached to every metal part and to Create's andesite-tier items, and grouped under a Tiered Kinetic Parts tag that also adds the metal parts to Create's kinetic relays tag.

## For modpack makers

### Data

- Tier files: `data/<namespace>/gradus/tiers/<name>.json` with `order`, `max_rpm`, `max_stress` (0 or missing means no limit), optional `name`, `color` and `blocks` (ids and `#tags`, default `#creategradus:tiers/<name>`). New files add new tiers; a file with a default id replaces that tier.
- Block tags `creategradus:tiers/<tier>`: which blocks are in a tier. Any kinetic block can be added. When a block is in several tiers, the highest `order` wins.
- Item tags: `creategradus:ingredients/<metal>`, `creategradus:guide_catalysts`, `creategradus:metal_parts`.
- All recipes are plain JSON (`data/creategradus/recipe/` on 1.21.1, `recipes/` on 1.20.1).

### Server config (`creategradus-server.toml`)

- `limits.limitSpeed` (true), `limits.limitStress` (true), `limits.stressBasis` (LOAD or CAPACITY), `limits.checkIntervalTicks` (20, 1 to 1200).
- `tiers.speedLimitMultiplier` and `tiers.stressLimitMultiplier` (1.0, 0.01 to 100) scale every tier.
- `tiers.tierOverrides`: entries like `"creategradus:bronze=128,6000"` set one tier's limits after the multipliers; 0 means no limit, -1 keeps the file's value.
- `overload.overloadAction`: STALL (default) or BREAK. With BREAK, a network still stalled after `overload.breakAfterTicks` (100) has the offending part broken, dropping it if `overload.breakDropsItem` (true).
- The server applies the config to the tier files and sends the result to all clients on join, on /reload and whenever the config file changes, so tooltips and goggles always match the server.

### Client config (`creategradus-client.toml`)

- `itemTooltips` (true) and `goggleTierInfo` (true).

### KubeJS (optional: 2101.7+ on 1.21.1, 2001.6+ on 1.20.1)

- Recipe type `event.recipes.creategradus.crafting_shapeless_keep_catalyst(book, ingredients, catalyst)`. On 1.21.1 the schema is a data file (`data/creategradus/kubejs/recipe_schema/`), on 1.20.1 it is registered by the plugin.
- Server events `GradusEvents.stall` (cancellable: the network keeps running and is not asked again while the cause is unchanged), `GradusEvents.stallCleared`, and `GradusEvents.partBreaking` (cancellable, with `setDropItem`). Fields: `kind`, `tier`, `block`, `pos`, `value`, `limit`, `level`.
- Binding `Gradus`: `tiers`, `getTierOf(blockId)`, `getMaxRpm(tier)`, `getMaxStress(tier)`, `getStallReason(level, pos)`, `isStalled(level, pos)`.
- New tiers are data files plus tags, so scripts add them with the data and tag events; example scripts are in the repository under `examples/kubejs`.

### Java API

- `dev.travelboy.creategradus.api`: `NetworkStallEvent` (cancellable), `NetworkStallClearedEvent`, `PartOverloadBreakEvent` (cancellable) on the loader's event bus, and `GradusAPI`.

## Technical notes

- Mixins: `KineticNetworkMixin` checks the network after Create's `updateNetwork`, `updateStress` and `updateCapacity`, posts the events and runs the BREAK action as a server task (never inside a network update). `KineticBlockEntityMixin` marks members overstressed through `updateFromNetwork`, syncs the stall reason in the block entity's client packet, and adds the goggle lines.
- The metal parts reuse Create's renderers and Flywheel visuals with per-tier partial models; their textures are recoloured from Create's (MIT).
- Dev-only GameTests (24) cover the limits, cogwheel step-ups, gearboxes, casings, clearing stalls, a datapack tier override, the config multiplier and override (including a config change clearing an existing stall), a cancelled stall event and the BREAK action. They pass with and without KubeJS on both versions.
