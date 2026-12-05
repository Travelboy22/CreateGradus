"""Generates The Wright's Gradus (a Patchouli book): book.json, categories, entries, the task advancements with their
reward loot tables, the crafting recipe, the book icon and the lang lines.

Run from the repo root:  python tools/gen_book.py 1.21.1     (or 1.20.1)
"""
import json
import os
import sys

from PIL import Image, ImageDraw

MC = sys.argv[1] if len(sys.argv) > 1 else "1.21.1"
OLD = MC == "1.20.1"
NS = "creategradus"
BOOK = "wrights_gradus"
K = f"book.{NS}.{BOOK}"
RES = "src/main/resources/"
BOOK_ASSETS = f"{RES}assets/{NS}/patchouli_books/{BOOK}/en_us/"
ADV_DIR = f"{RES}data/{NS}/" + ("advancements/" if OLD else "advancement/")
LOOT_DIR = f"{RES}data/{NS}/" + ("loot_tables/" if OLD else "loot_table/")
RECIPE_DIR = f"{RES}data/{NS}/" + ("recipes/" if OLD else "recipe/")

lang = {}


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", newline="\n", encoding="utf-8") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def icon(item):
    return {"item": item} if OLD else {"id": item}


# ---------------------------------------------------------------- book.json and icon
w(f"{RES}data/{NS}/patchouli_books/{BOOK}/book.json", {
    "name": f"{K}.name",
    "landing_text": f"{K}.landing",
    "subtitle": f"{K}.subtitle",
    "use_resource_pack": True,
    "i18n": True,
    "dont_generate_book": False,
    "creative_tab": f"{NS}:main",
    "model": f"{NS}:{BOOK}",
    "book_texture": "patchouli:textures/gui/book_gray.png",
    # forge theme: bronze nameplate and progress bar on iron grey, steel-blue links
    "nameplate_color": "D08A45",
    "header_color": "2B2B30",
    "link_color": "3F6E9A",
    "link_hover_color": "7FA9CF",
    "progress_bar_color": "D08A45",
    "progress_bar_background": "4A4A52",
    "macros": {"$(item)": "$(#8A5420)"},
    "advancements_tab": f"{NS}:root",
    "show_progress": True,
    "version": 1,
})
w(f"{RES}assets/{NS}/models/item/{BOOK}.json", {"parent": "minecraft:item/generated",
                                                "textures": {"layer0": f"{NS}:item/{BOOK}"}})
# 16x16 icon: an iron-bound grey book with a bronze cog on the cover
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.rectangle([2, 1, 13, 14], fill=(70, 70, 78, 255))        # cover
d.rectangle([2, 1, 3, 14], fill=(44, 44, 50, 255))         # spine
d.rectangle([13, 2, 14, 14], fill=(226, 220, 200, 255))    # pages
d.line([(13, 14), (14, 14)], fill=(180, 172, 150, 255))
for y in (3, 12):
    d.line([(2, y), (13, y)], fill=(150, 150, 160, 255))     # iron bands
cx, cy = 8, 8
for dx, dy in [(0, -3), (0, 3), (-3, 0), (3, 0), (-2, -2), (2, -2), (-2, 2), (2, 2)]:
    d.point((cx + dx, cy + dy), fill=(208, 138, 69, 255))   # cog teeth
d.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=(208, 138, 69, 255))
d.point((cx, cy), fill=(70, 70, 78, 255))
d.point((cx - 1, cy - 1), fill=(240, 186, 112, 255))
os.makedirs(f"{RES}assets/{NS}/textures/item", exist_ok=True)
img.save(f"{RES}assets/{NS}/textures/item/{BOOK}.png")

lang[f"{K}.name"] = "The Wright's Gradus"
lang[f"{K}.subtitle"] = "Create: Gradus"
lang[f"{K}.landing"] = ("Every shaft, cogwheel and gearbox has a tier. Each tier can take only so much speed and so much "
                        "stress. Push a part past its tier and the whole network stalls."
                        "$(br2)New here? Read $(l)Getting Started$(), then work through the $(l)Tasks$().")

# ---------------------------------------------------------------- categories
CATEGORIES = [
    ("getting_started", "Getting Started", "What this mod does and how to read its limits.", f"{NS}:bronze_cogwheel"),
    ("tasks", "Tasks", "Small goals that walk you through the mod. Each one gives a small reward.", "minecraft:writable_book"),
    ("tiers", "Tiers", "The five tiers of transmission and their limits.", f"{NS}:steel_large_cogwheel"),
    ("parts", "Parts", "Metal shafts, cogwheels and gearboxes.", f"{NS}:wrought_iron_shaft"),
    ("stalls", "Stalls", "Why a network stops, and how to get it going again.", "create:stressometer"),
]
for n, (key, name, desc, ic) in enumerate(CATEGORIES):
    lang[f"{K}.category.{key}"] = name
    lang[f"{K}.category.{key}.desc"] = desc
    w(f"{BOOK_ASSETS}categories/{key}.json", {
        "name": f"{K}.category.{key}", "description": f"{K}.category.{key}.desc", "icon": ic, "sortnum": n})


def entry(cat, key, name, ic, sortnum, texts, crafting=(), advancement=None, spotlight=None):
    base = f"{K}.entry.{cat}.{key}"
    lang[base] = name
    pages = []
    if spotlight:
        lang[f"{base}.spotlight"] = texts[0]
        pages.append({"type": "patchouli:spotlight", "item": spotlight, "text": f"{base}.spotlight"})
        texts = texts[1:]
    for i, t in enumerate(texts, 1):
        lang[f"{base}.p{i}"] = t
        pages.append({"type": "patchouli:text", "text": f"{base}.p{i}"})
    for r in crafting:
        if isinstance(r, tuple):
            # (main recipe, fallback recipe, tier): only one of the two loads, so each gets its own page behind the
            # config flag creategradus:main_<tier>, which the mod sets from the recipes the client has. That way
            # Patchouli never looks up (and warns about) the recipe that didn't load.
            main, fallback, tier = r
            pages.append({"type": "patchouli:crafting", "recipe": main, "flag": f"{NS}:main_{tier}"})
            pages.append({"type": "patchouli:crafting", "recipe": fallback, "flag": f"!{NS}:main_{tier}"})
        else:
            pages.append({"type": "patchouli:crafting", "recipe": r})
    e = {"name": base, "icon": ic, "category": f"{NS}:{cat}", "sortnum": sortnum, "pages": pages}
    if advancement:
        e["advancement"] = advancement
    w(f"{BOOK_ASSETS}entries/{cat}/{key}.json", e)


# ---------------------------------------------------------------- getting started
entry("getting_started", "welcome", "Welcome", f"{NS}:bronze_cogwheel", 0, [
    "Create: Gradus gives every part that carries rotation a $(l)tier$(). Create's own andesite shafts, cogwheels, gearboxes, belts and chain drives are the first tier. Bronze, wrought iron, steel and black steel parts follow.",
    "Each tier has a top $(l)speed$() and a $(l)stress$() limit. When any part on a network turns too fast, or the network asks more stress of it than it can take, the $(l)whole network stalls$(), just like an overstressed one.$(br2)Normally nothing breaks: upgrade the weak part and the network starts again by itself.",
], spotlight=f"{NS}:bronze_cogwheel")
entry("getting_started", "goggles", "Reading the Limits", "create:goggles", 1, [
    "Wear $(item)Engineer's Goggles$() and look at a shaft, cogwheel or gearbox. You see its tier, its speed against the tier's top speed, and the network's stress against the tier's limit. A number in red is over the limit.",
    "Items show their tier and limits in their tooltip too.$(br2)On a stalled network, the goggles name the part that stalled it, where it is, and which limit it broke.",
])
entry("getting_started", "ponder", "Watch It Happen", "create:goggles", 2, [
    "Hold $(l)W$() over any metal part, or over Create's shafts, cogwheels, gearboxes, belts and chain drives, to ponder it. The scenes show a network stalling on a speed or stress limit, the goggles naming the part, and the fix.",
])
entry("getting_started", "this_book", "This Book", "minecraft:book", 3, [
    "Lost this book? Craft a new one from a book and any metal shaft, cogwheel or gearbox. The part stays in the crafting grid.",
], crafting=[f"{NS}:{BOOK}"])

# ---------------------------------------------------------------- tiers
entry("tiers", "table", "The Five Tiers", f"{NS}:steel_large_cogwheel", 0, [
    "$(l)Andesite$(): 64 RPM, 2,048 SU.$(br)Create's own parts.$(br2)$(l)Bronze$(): 96 RPM, 4,096 SU.$(br2)$(l)Wrought Iron$(): 128 RPM, 8,192 SU.$(br2)$(l)Steel$(): 192 RPM, 16,384 SU.$(br2)$(l)Black Steel$(): 256 RPM, no stress limit.",
    "These are the defaults; your modpack may change them. Tooltips and goggles always show the limits in force.$(br2)A network is only as strong as its weakest part: one andesite shaft in a steel line holds the whole line to andesite limits.",
])
entry("tiers", "stress", "Stress and Speed", "create:stressometer", 1, [
    "$(l)Speed$() is checked on each part: a cogwheel that turns twice as fast as the shaft feeding it must be of a tier that allows that speed.",
    "$(l)Stress$() is checked against the whole network: every part on it must be able to take the stress its machines use. Big water wheels, windmills and steam engines are fine on weak parts until real work is put on them.",
])
entry("tiers", "other_parts", "Belts, Chains and Others", "create:belt_connector", 2, [
    "Belts, encased chain drives, clutches, gearshifts, speed controllers, Create's own encased shafts and chain conveyors are all andesite tier. Use them freely on light lines, but carry heavy power on metal shafts and cogwheels.",
    "Generators and machines have no tier of their own unless your modpack gives them one.",
])

# ---------------------------------------------------------------- parts
# Every metal recipe exists in two versions and only one loads: the main one (from the metal's ingot tag) or the
# fallback (vanilla item, when no mod adds the metal). Each crafting page names both; Patchouli shows the one found.
TIERS = ["bronze", "wrought_iron", "steel", "black_steel"]
NAMES = {"bronze": "Bronze", "wrought_iron": "Wrought Iron", "steel": "Steel", "black_steel": "Black Steel"}
entry("parts", "shafts", "Shafts", f"{NS}:bronze_shaft", 0, [
    "Metal shafts work like Create's shaft, with the limits of their tier. Brackets fit them too.$(br2)Andesite and brass casings work on them as on Create's parts, and an encased metal shaft keeps its tier. A metal girder doesn't fit: that would make it an andesite shaft again.",
], crafting=[(f"{NS}:{t}_shaft", f"{NS}:fallback/{t}_shaft", t) for t in TIERS])
entry("parts", "cogwheels", "Cogwheels", f"{NS}:bronze_cogwheel", 1, [
    "Small and large cogwheels mesh with each other and with Create's own, of any tier. Each cog is checked at its own speed, so the fast side of a step-up needs the stronger cog. Casings work on them too, and they keep their tier.",
], crafting=[(f"{NS}:{pre}{t}_{part}", f"{NS}:fallback/{t}_{part}", t) for t in TIERS for part in ["cogwheel", "large_cogwheel"]
              for pre in [""]])
entry("parts", "gearboxes", "Gearboxes", f"{NS}:bronze_gearbox", 2, [
    "A metal gearbox turns rotation around corners like Create's, with the limits of its tier. Craft the vertical one from the gearbox, and back.",
], crafting=[f"{NS}:{t}_gearbox" for t in TIERS])
entry("parts", "metals", "Where the Metal Comes From", "minecraft:iron_ingot", 3, [
    "Parts are made from the ingots of their metal. Without a mod that adds bronze, steel or black steel, they fall back to copper ingots, iron ingots, iron blocks and netherite scrap.$(br2)Your modpack may well have its own recipes.",
])

# ---------------------------------------------------------------- stalls
entry("stalls", "why", "Why It Stopped", "create:stressometer", 0, [
    "A stalled network looks overstressed: everything on it stops, and the goggles say $(l)Transmission overloaded$(). Look at any part of the network to see which part stalled it and why.",
    "$(l)Too fast$(): a part turns faster than its tier allows. Upgrade it, or slow the line down before it, for example with a large cogwheel driving a small one the other way round, or a speed controller.$(br2)$(l)Too much stress$(): the machines ask more than a part can take. Upgrade it, or split the machines onto another line.",
    "Some modpacks are harsher: an overloaded part that stays stalled for a few seconds $(l)breaks$() and drops. The rest of the network then runs again. If parts start to vanish, that is why.",
])
entry("stalls", "planning", "Planning a Line", f"{NS}:wrought_iron_gearbox", 1, [
    "Keep heavy generators on metal parts, then branch off light lines to small machines. A branch is still the same network: if the big line carries 6,000 SU, every andesite part on it stalls the lot.",
    "Split networks when you can. Separate generators on separate lines keep each one inside its own tier's limits.",
])
entry("stalls", "pack_makers", "For Pack Makers", "minecraft:knowledge_book", 2, [
    "Tiers are data files in data/<namespace>/gradus/tiers. Each has an order, max_rpm, max_stress, an optional name and colour, and the blocks it covers: block ids or tags, by default the tag creategradus:tiers/<tier>.",
    "Add any block to a tier through its tag, for example another mod's shaft or gearbox. A new tier is just a new file. Recipes use the item tags creategradus:ingredients/<tier>.",
    "The server config switches either limit off, checks stress against capacity, scales all limits, overrides single tiers, and can make an overloaded part break after a delay.",
    "With KubeJS: a recipe type for this book's recipe, the events GradusEvents.stall, stallCleared and partBreaking, and the binding Gradus to read tiers and stalls. The mod's README lists every option.",
])

# ---------------------------------------------------------------- tasks (gated, with advancement rewards)
ADV = {
    "metal_part": ("Metalwork", "Make a metal shaft, cogwheel or gearbox", f"{NS}:bronze_shaft"),
    "network_stalled": ("Too Much for It", "Watch a network stall on a tier limit", "create:stressometer"),
    "stall_cleared": ("Back in Motion", "Get a stalled network running again", f"{NS}:wrought_iron_cogwheel"),
}
TASKS = [
    ("metalwork", "Metalwork", f"{NS}:bronze_shaft", None, ["metal_part"],
     [("create:andesite_alloy", 8)],
     ["Make your first metal part: a bronze shaft is the easiest.",
      "$(l)Goal$(): have a metal shaft, cogwheel or gearbox.$(br2)$(l)Reward$(): 8 Andesite Alloy."]),
    ("overload", "Overload", "create:stressometer", f"{NS}:tutorials/metalwork/metal_part", ["network_stalled", "stall_cleared"],
     [("create:goggles", 1)],
     ["Find out where your parts give up. Speed an andesite line up past 64 RPM, or load it past 2,048 SU, and watch it stall. Then fix it with a stronger part.",
      "$(l)Goals$(): see a network stall on a tier limit, then get it running again.$(br2)$(l)Reward$(): Engineer's Goggles."]),
]
for n, (key, name, ic, gate, goals, rewards, texts) in enumerate(TASKS):
    entry("tasks", key, name, ic, n, texts, advancement=gate)
    parent = f"{NS}:root"
    for i, g in enumerate(goals):
        title, desc, gic = ADV[g]
        lang[f"advancements.{NS}.{g}.title"] = title
        lang[f"advancements.{NS}.{g}.description"] = desc
        if g == "metal_part":
            items = {"tag": f"{NS}:metal_parts"} if OLD else {"items": f"#{NS}:metal_parts"}
            crit = {"trigger": "minecraft:inventory_changed", "conditions": {"items": [items]}}
        else:
            crit = {"trigger": f"{NS}:gradus", "conditions": {"event": g}}
        adv = {"parent": parent, "display": {"icon": icon(gic),
               "title": {"translate": f"advancements.{NS}.{g}.title"},
               "description": {"translate": f"advancements.{NS}.{g}.description"},
               "frame": "goal" if i == len(goals) - 1 else "task", "show_toast": True, "announce_to_chat": False},
               "criteria": {"event": crit}}
        if i == len(goals) - 1:
            adv["rewards"] = {"loot": [f"{NS}:tutorials/{key}"]}
            w(f"{LOOT_DIR}tutorials/{key}.json", {"type": "minecraft:advancement_reward", "pools": [
                {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item,
                                          "functions": [{"function": "minecraft:set_count", "count": count}]}]}
                for item, count in rewards]})
        w(f"{ADV_DIR}tutorials/{key}/{g}.json", adv)
        parent = f"{NS}:tutorials/{key}/{g}"

items_pred = {"tag": f"{NS}:guide_catalysts"} if OLD else {"items": f"#{NS}:guide_catalysts"}
w(f"{ADV_DIR}root.json", {"display": {"icon": icon(f"{NS}:bronze_cogwheel"),
      "title": {"translate": f"advancements.{NS}.root.title"},
      "description": {"translate": f"advancements.{NS}.root.description"},
      "background": "minecraft:textures/block/iron_block.png", "show_toast": False, "announce_to_chat": False},
      "criteria": {"part": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [items_pred]}}}})
lang[f"advancements.{NS}.root.title"] = "Create: Gradus"
lang[f"advancements.{NS}.root.description"] = "Get a metal shaft, cogwheel or gearbox"

# ---------------------------------------------------------------- recipe
w(f"{RECIPE_DIR}{BOOK}.json", {"type": f"{NS}:crafting_shapeless_keep_catalyst", "category": "misc",
   "ingredients": [{"item": "minecraft:book"}, {"tag": f"{NS}:guide_catalysts"}],
   "catalyst": {"tag": f"{NS}:guide_catalysts"}, "book": f"{NS}:{BOOK}"})

# ---------------------------------------------------------------- lang
p = f"{RES}assets/{NS}/lang/en_us.json"
old = json.load(open(p, encoding="utf-8"))
old = {k: v for k, v in old.items() if not (k.startswith(f"advancements.{NS}.") or k.startswith(f"{K}."))}
old.update(lang)
with open(p, "w", newline="\n", encoding="utf-8") as f:
    json.dump(dict(sorted(old.items())), f, indent=2, ensure_ascii=False)
    f.write("\n")

bad = [k for k, v in lang.items() if any(c in v for c in "\u2013\u2014") or any(ord(c) > 127 for c in v)]
print("ok", MC, "| lines with dashes or non-ASCII:", bad)
