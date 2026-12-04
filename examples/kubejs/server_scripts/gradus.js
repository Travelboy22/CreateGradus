// Create: Gradus - KubeJS 7 (Minecraft 1.21.1) examples. Copy into kubejs/server_scripts and run /reload.

// 1. Tier limits. A tier file is replaced as a whole: give every field (a missing max_rpm or max_stress means
//    "no limit"). Default files: andesite, bronze, wrought_iron, steel, black_steel.
ServerEvents.generateData('after_mods', event => {
  // bronze takes more stress
  event.json('creategradus:gradus/tiers/bronze', {
    order: 2, max_rpm: 96, max_stress: 6000, color: '#D08A45'
  })
  // a new top tier for a modded metal, with its own tag
  event.json('creategradus:gradus/tiers/red_steel', {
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

// 3. Recipe ingredients are the item tags creategradus:ingredients/<tier> (by default c:ingots/<metal> and
//    tfc:metal/ingot/<metal>). Recipe ids: creategradus:<tier>_<part>; when that tag is empty the
//    creategradus:fallback/<tier>_<part> recipes load instead (copper, iron, iron block, netherite scrap).
ServerEvents.tags('item', event => {
  event.removeAll('creategradus:ingredients/wrought_iron')
  event.add('creategradus:ingredients/wrought_iron', 'tfc:metal/double_ingot/wrought_iron')
})
