// Create: Gradus, KubeJS 6 (Minecraft 1.20.1) examples. Copy into kubejs/server_scripts and run /reload.

// 1. Tier limits. A tier file is replaced as a whole: give every field (a missing max_rpm or max_stress means
//    "no limit"). Default files: andesite, bronze, wrought_iron, steel, black_steel.
ServerEvents.highPriorityData(event => {
  // bronze takes more stress
  event.addJson('creategradus:gradus/tiers/bronze.json', {
    order: 2, max_rpm: 96, max_stress: 6000, color: '#D08A45'
  })
  // a new top tier for a modded metal, with its own tag
  event.addJson('creategradus:gradus/tiers/red_steel.json', {
    order: 6, max_rpm: 256, name: 'Red Steel', color: '#B03A2E',
    blocks: ['#creategradus:tiers/red_steel']
  })
})

// 2. Which blocks are in which tier: block tags creategradus:tiers/<tier>. The highest order wins.
ServerEvents.tags('block', event => {
  // the Millrace bearing becomes a steel-tier part: its own speed and its network stress are limited
  event.add('creategradus:tiers/steel', 'createmillrace:water_wheel_bearing')
  // belts are no longer limited at all
  event.remove('creategradus:tiers/andesite', 'create:belt')
})

// 3. Recipe ingredients are the item tags creategradus:ingredients/<tier> (by default forge:ingots/<metal> and
//    tfc:metal/ingot/<metal>). Recipe ids: creategradus:<tier>_<part>; when that tag is empty the
//    creategradus:fallback/<tier>_<part> recipes load instead (copper, iron, iron block, netherite scrap).
ServerEvents.tags('item', event => {
  event.removeAll('creategradus:ingredients/wrought_iron')
  event.add('creategradus:ingredients/wrought_iron', 'tfc:metal/double_ingot/wrought_iron')
})

// 4. The guide book recipe has its own type: result book, ingredients, and the catalyst that stays in the grid.
ServerEvents.recipes(event => {
  event.remove({ id: 'creategradus:wrights_gradus' })
  event.recipes.creategradus.crafting_shapeless_keep_catalyst('creategradus:wrights_gradus',
    ['minecraft:book', 'create:andesite_alloy'], 'create:andesite_alloy')
})

// 5. Events. stall: a network is about to stall (event.cancel() lets it run). stallCleared: it runs again.
//    partBreaking: with overloadAction = BREAK in the server config, a part is about to break.
GradusEvents.stall(event => {
  console.info(`${event.block} at ${event.pos} is over its ${event.kind} limit: ${event.value} > ${event.limit}`)
})
GradusEvents.stallCleared(event => {
  console.info(`network at ${event.pos} runs again`)
})
GradusEvents.partBreaking(event => {
  event.setDropItem(false) // overloaded parts are destroyed, not dropped
})

// 6. The Gradus binding reads tiers and stalls.
ServerEvents.loaded(event => {
  console.info(`Gradus tiers: ${Gradus.tiers}; create:shaft is ${Gradus.getTierOf('create:shaft')}, ` +
    `bronze allows ${Gradus.getMaxRpm('creategradus:bronze')} RPM and ${Gradus.getMaxStress('creategradus:bronze')} SU`)
})
