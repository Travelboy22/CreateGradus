"""Generates Create: Gradus' assets and data: metal textures (recoloured from Create's own, which is MIT licensed),
block and item models, blockstates, loot tables, the tier files, tags, recipes and the base lang lines.

Run from the repo root:  python tools/gen_assets.py 1.21.1     (or 1.20.1)
Needs Pillow and Create's jar in the Gradle cache (the textures are read from it).
"""
import glob
import io
import json
import os
import sys
import zipfile

from PIL import Image

MC = sys.argv[1] if len(sys.argv) > 1 else "1.21.1"
OLD = MC == "1.20.1"
NS = "creategradus"
RES = "src/main/resources/"
A = f"{RES}assets/{NS}/"
D = f"{RES}data/{NS}/"
LOOT = "loot_tables" if OLD else "loot_table"
RECIPES = "recipes" if OLD else "recipe"
BTAGS = "tags/blocks" if OLD else "tags/block"
ITAGS = "tags/items" if OLD else "tags/item"
COND = "forge" if OLD else "neoforge"

TIERS = ["bronze", "wrought_iron", "steel", "black_steel"]
NAMES = {"andesite": "Andesite", "bronze": "Bronze", "wrought_iron": "Wrought Iron", "steel": "Steel", "black_steel": "Black Steel"}
# Agreed defaults (2026-12-04): RPM / SU per tier; black steel has no stress limit.
LIMITS = {"andesite": (64, 2048), "bronze": (96, 4096), "wrought_iron": (128, 8192), "steel": (192, 16384), "black_steel": (256, 0)}
COLORS = {"andesite": "#A9B0A6", "bronze": "#D08A45", "wrought_iron": "#B7B1A8", "steel": "#9FB3C8", "black_steel": "#6E6E80"}
# dark, mid, light colour of each metal; textures are remapped along this gradient by brightness
PALETTES = {
    "bronze": [(62, 34, 18), (168, 102, 48), (238, 186, 112)],
    "wrought_iron": [(40, 39, 40), (112, 108, 103), (196, 192, 182)],
    "steel": [(44, 50, 60), (124, 136, 150), (214, 222, 232)],
    "black_steel": [(14, 14, 18), (48, 48, 56), (112, 112, 128)],
}
# Fallback ingredient when no mod supplies the metal (see the recipes below).
FALLBACK = {"bronze": "minecraft:copper_ingot", "wrought_iron": "minecraft:iron_ingot",
            "steel": "minecraft:iron_block", "black_steel": "minecraft:netherite_scrap"}
TFC = {t: f"tfc:metal/ingot/{t}" for t in TIERS}

lang = {}


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", newline="\n", encoding="utf-8") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


def create_jar():
    pat = os.path.expanduser("~/.gradle/caches/modules-2/files-2.1/com.simibubi.create/create-" + MC + "/*/*/*.jar")
    jars = [j for j in glob.glob(pat) if "sources" not in j]
    if not jars:
        sys.exit("Create jar not found: " + pat)
    return sorted(jars)[-1]


# ---------------------------------------------------------------- textures
def recolour(img, pal):
    img = img.convert("RGBA")
    px = img.load()
    lums = [0.299 * r + 0.587 * g + 0.114 * b for x in range(img.width) for y in range(img.height)
            for (r, g, b, a) in [px[x, y]] if a > 0]
    lo, hi = min(lums), max(lums)
    span = max(hi - lo, 1)
    out = Image.new("RGBA", img.size)
    op = out.load()
    for x in range(img.width):
        for y in range(img.height):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            t = ((0.299 * r + 0.587 * g + 0.114 * b) - lo) / span
            c0, c1, k = (pal[0], pal[1], t * 2) if t < 0.5 else (pal[1], pal[2], t * 2 - 1)
            op[x, y] = tuple(round(c0[i] + (c1[i] - c0[i]) * k) for i in range(3)) + (a,)
    return out


TEXTURES = ["axis", "axis_top", "cogwheel", "cogwheel_axis", "large_cogwheel", "gearbox", "andesite_casing"]
with zipfile.ZipFile(create_jar()) as z:
    src = {n: Image.open(io.BytesIO(z.read(f"assets/create/textures/block/{n}.png"))) for n in TEXTURES}
for tier in TIERS:
    for n, img in src.items():
        out = f"{A}textures/block/{tier}/" + ("casing" if n == "andesite_casing" else n) + ".png"
        os.makedirs(os.path.dirname(out), exist_ok=True)
        recolour(img, PALETTES[tier]).save(out)


# ---------------------------------------------------------------- models and blockstates
def tex(tier, n):
    return f"{NS}:block/{tier}/{n}"


def axis_states(model):
    return {"variants": {"axis=x": {"model": model, "x": 90, "y": 90}, "axis=y": {"model": model},
                         "axis=z": {"model": model, "x": 90, "y": 180}}}


for tier in TIERS:
    mb = f"{A}models/block/{tier}/"
    axis, top, cog_axis = tex(tier, "axis"), tex(tier, "axis_top"), tex(tier, "cogwheel_axis")
    w(mb + "shaft.json", {"parent": "create:block/shaft", "textures": {"0": axis, "1": top, "particle": axis}})
    w(mb + "shaft_half.json", {"parent": "create:block/shaft_half", "textures": {"0": axis, "1": top, "particle": axis}})
    w(mb + "cogwheel.json", {"parent": "create:block/cogwheel", "textures": {
        "0": cog_axis, "3": top, "1_2": tex(tier, "cogwheel"), "particle": tex(tier, "cogwheel")}})
    w(mb + "cogwheel_shaft.json", {"parent": "create:block/cogwheel_shaft", "textures": {"0": top, "1": cog_axis, "particle": top}})
    w(mb + "large_cogwheel.json", {"parent": "create:block/large_cogwheel", "textures": {
        "0": cog_axis, "3": top, "4": tex(tier, "large_cogwheel"), "particle": tex(tier, "large_cogwheel")}})
    w(mb + "cogwheel_shaftless.json", {"parent": "create:block/cogwheel_shaftless", "textures": {
        "1_2": tex(tier, "cogwheel"), "particle": tex(tier, "cogwheel")}})
    w(mb + "large_cogwheel_shaftless.json", {"parent": "create:block/large_cogwheel_shaftless", "textures": {
        "4": tex(tier, "large_cogwheel"), "particle": tex(tier, "large_cogwheel")}})
    casing = tex(tier, "casing")
    w(mb + "gearbox.json", {"parent": "create:block/gearbox/block", "textures": {"0": casing, "1": tex(tier, "gearbox"), "particle": casing}})
    w(mb + "gearbox_item.json", {"parent": "create:block/gearbox/item", "textures": {
        "0": casing, "1": tex(tier, "gearbox"), "particle": casing, "1_0": axis, "1_1": top}})
    w(mb + "vertical_gearbox_item.json", {"parent": "create:block/gearbox/item_vertical", "textures": {
        "0": axis, "1": top, "gearbox_top": casing, "gearbox": tex(tier, "gearbox"), "particle": casing}})

    for part, model in [("shaft", "shaft"), ("cogwheel", "cogwheel"), ("large_cogwheel", "large_cogwheel")]:
        w(f"{A}blockstates/{tier}_{part}.json", axis_states(f"{NS}:block/{tier}/{model}"))
        w(f"{A}models/item/{tier}_{part}.json", {"parent": f"{NS}:block/{tier}/{model}"})
    gb = axis_states(f"{NS}:block/{tier}/gearbox")
    for v in gb["variants"].values():
        v["uvlock"] = True
    w(f"{A}blockstates/{tier}_gearbox.json", gb)
    w(f"{A}models/item/{tier}_gearbox.json", {"parent": f"{NS}:block/{tier}/gearbox_item"})
    w(f"{A}models/item/{tier}_vertical_gearbox.json", {"parent": f"{NS}:block/{tier}/vertical_gearbox_item"})

    n = NAMES[tier]
    lang[f"block.{NS}.{tier}_shaft"] = f"{n} Shaft"
    lang[f"block.{NS}.{tier}_cogwheel"] = f"{n} Cogwheel"
    lang[f"block.{NS}.{tier}_large_cogwheel"] = f"Large {n} Cogwheel"
    lang[f"block.{NS}.{tier}_gearbox"] = f"{n} Gearbox"
    lang[f"item.{NS}.{tier}_vertical_gearbox"] = f"Vertical {n} Gearbox"

    # loot tables: every part drops itself (the gearbox block code swaps in the vertical item when sideways)
    for part in ["shaft", "cogwheel", "large_cogwheel", "gearbox"]:
        w(f"{D}{LOOT}/blocks/{tier}_{part}.json", {"type": "minecraft:block", "pools": [{
            "rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{NS}:{tier}_{part}"}],
            "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

# ---------------------------------------------------------------- encased metal parts
# Encasing a metal part (a casing on it, as with Create's own) swaps in one of these. The casing looks like Create's,
# so the blockstates point at Create's own encased models; the turning part inside is drawn by this mod's renderers.
# Like Create's, they have no item and drop the part (the casing is used up).
CASINGS = ["andesite", "brass"]
ENCASED = [("shaft", "encased_shaft"), ("cogwheel", "encased_cogwheel"), ("large_cogwheel", "encased_large_cogwheel")]
ENCASED_IDS = {t: [] for t in TIERS}
with zipfile.ZipFile(create_jar()) as z:
    for tier in TIERS:
        for casing in CASINGS:
            for part, kind in ENCASED:
                name = f"{casing}_encased_{tier}_{part}"
                ENCASED_IDS[tier].append(f"{NS}:{name}")
                w(f"{A}blockstates/{name}.json", json.loads(z.read(f"assets/create/blockstates/{casing}_{kind}.json")))
                part_name = {"shaft": f"{NAMES[tier]} Shaft", "cogwheel": f"{NAMES[tier]} Cogwheel",
                             "large_cogwheel": f"Large {NAMES[tier]} Cogwheel"}[part]
                lang[f"block.{NS}.{name}"] = f"{casing.capitalize()} Encased {part_name}"
                w(f"{D}{LOOT}/blocks/{name}.json", {"type": "minecraft:block", "pools": [{
                    "rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{NS}:{tier}_{part}"}],
                    "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

PARTS = [f"{NS}:{t}_{p}" for t in TIERS for p in ["shaft", "cogwheel", "large_cogwheel", "gearbox"]]
ALL_ENCASED = [i for t in TIERS for i in ENCASED_IDS[t]]
w(f"{RES}data/minecraft/{BTAGS}/mineable/pickaxe.json", {"replace": False, "values": PARTS + ALL_ENCASED})
w(f"{RES}data/minecraft/{BTAGS}/mineable/axe.json", {"replace": False, "values": ALL_ENCASED})

# ---------------------------------------------------------------- tiers and block tags
CREATE_TIER1 = ["create:shaft", "create:cogwheel", "create:large_cogwheel", "create:gearbox",
                "create:andesite_encased_shaft", "create:brass_encased_shaft",
                "create:andesite_encased_cogwheel", "create:brass_encased_cogwheel",
                "create:andesite_encased_large_cogwheel", "create:brass_encased_large_cogwheel",
                "create:metal_girder_encased_shaft", "create:belt", "create:encased_chain_drive",
                "create:adjustable_chain_gearshift", "create:clutch", "create:gearshift", "create:sequenced_gearshift",
                "create:rotation_speed_controller", "create:chain_conveyor"]
OPTIONAL_TIER1 = ["create_connected:parallel_gearbox", "create_connected:six_way_gearbox",
                  "create_connected:encased_chain_cogwheel", "create_connected:inverted_clutch",
                  "create_connected:inverted_gearshift", "create_connected:centrifugal_clutch",
                  "create_connected:freewheel_clutch", "create_connected:brass_gearbox",
                  "create_connected:crank_wheel", "create_connected:large_crank_wheel"]
w(f"{D}{BTAGS}/tiers/andesite.json", {"replace": False,
  "values": CREATE_TIER1 + [{"id": i, "required": False} for i in OPTIONAL_TIER1]})
for order, tier in enumerate(["andesite"] + TIERS, 1):
    rpm, su = LIMITS[tier]
    t = {"order": order, "max_rpm": rpm, "color": COLORS[tier]}
    if su:
        t["max_stress"] = su
    w(f"{D}gradus/tiers/{tier}.json", t)
    lang[f"{NS}.tier.{NS}.{tier}"] = NAMES[tier]
    if tier != "andesite":
        w(f"{D}{BTAGS}/tiers/{tier}.json", {"replace": False, "values": [
            f"{NS}:{tier}_shaft", f"{NS}:{tier}_cogwheel", f"{NS}:{tier}_large_cogwheel", f"{NS}:{tier}_gearbox"]
            + ENCASED_IDS[tier]})

ALL_ITEMS = [f"{NS}:{t}_{p}" for t in TIERS for p in ["shaft", "cogwheel", "large_cogwheel", "gearbox", "vertical_gearbox"]]
w(f"{D}{ITAGS}/guide_catalysts.json", {"replace": False, "values": ALL_ITEMS})
w(f"{D}{ITAGS}/metal_parts.json", {"replace": False, "values": ALL_ITEMS})

# ---------------------------------------------------------------- recipes
# Each part is made from the tag creategradus:ingredients/<tier> (c:ingots/<tier> and TFC's ingot, both optional).
# When that tag is empty (no mod adds the metal), a fallback recipe uses a vanilla item instead.
for tier in TIERS:
    w(f"{D}{ITAGS}/ingredients/{tier}.json", {"replace": False, "values": [
        {"id": f"#{'forge' if OLD else 'c'}:ingots/{tier}", "required": False}, {"id": TFC[tier], "required": False}]})


def result(item, count=1):
    return {"item": item, "count": count} if OLD else {"id": item, "count": count}


def cond(empty, tag):
    c = {"type": f"{COND}:tag_empty", "tag": tag}
    if not empty:
        c = {"type": f"{COND}:not", "value": c}
    return {"conditions": [c]} if OLD else {f"{COND}:conditions": [c]}


def recipes(tier, ing, prefix, conditions):
    s, c, l, g, v = (f"{NS}:{tier}_{p}" for p in ["shaft", "cogwheel", "large_cogwheel", "gearbox", "vertical_gearbox"])
    base = f"{D}{RECIPES}/{prefix}{tier}_"
    w(base + "shaft.json", {**conditions, "type": "minecraft:crafting_shaped", "category": "misc",
      "pattern": ["I", "I"], "key": {"I": ing}, "result": result(s, 4)})
    w(base + "cogwheel.json", {**conditions, "type": "minecraft:crafting_shapeless", "category": "misc",
      "ingredients": [{"item": s}, ing], "result": result(c)})
    w(base + "large_cogwheel.json", {**conditions, "type": "minecraft:crafting_shapeless", "category": "misc",
      "ingredients": [{"item": s}, ing, ing], "result": result(l)})
    w(base + "large_cogwheel_from_little.json", {**conditions, "type": "minecraft:crafting_shapeless", "category": "misc",
      "ingredients": [{"item": c}, ing], "result": result(l)})


for tier in TIERS:
    tag = f"{NS}:ingredients/{tier}"
    recipes(tier, {"tag": tag}, "", cond(False, tag))
    recipes(tier, {"item": FALLBACK[tier]}, "fallback/", cond(True, tag))
    s, c, g, v = (f"{NS}:{tier}_{p}" for p in ["shaft", "cogwheel", "gearbox", "vertical_gearbox"])
    w(f"{D}{RECIPES}/{tier}_gearbox.json", {"type": "minecraft:crafting_shaped", "category": "misc",
      "pattern": [" C ", "CBC", " C "], "key": {"B": {"item": "create:andesite_casing"}, "C": {"item": c}}, "result": result(g)})
    w(f"{D}{RECIPES}/{tier}_vertical_gearbox_from_conversion.json", {"type": "minecraft:crafting_shapeless",
      "category": "misc", "ingredients": [{"item": g}], "result": result(v)})
    w(f"{D}{RECIPES}/{tier}_gearbox_from_conversion.json", {"type": "minecraft:crafting_shapeless",
      "category": "misc", "ingredients": [{"item": v}], "result": result(g)})

# ---------------------------------------------------------------- lang
lang.update({
    f"itemGroup.{NS}": "Create: Gradus",
    f"{NS}.tooltip.tier": "Transmission tier: %s",
    f"{NS}.tooltip.limit_both": "Up to %s RPM and %s SU",
    f"{NS}.tooltip.limit_rpm": "Up to %s RPM",
    f"{NS}.tooltip.limit_stress": "Up to %s SU",
    f"{NS}.tooltip.no_limit": "No limit",
    f"{NS}.goggles.tier": "Transmission tier: %s",
    f"{NS}.goggles.speed": "Speed: %s / %s RPM",
    f"{NS}.goggles.speed_free": "Speed: %s RPM (no limit)",
    f"{NS}.goggles.stress": "Network stress: %s / %s SU",
    f"{NS}.goggles.stress_free": "Network stress: %s SU (no limit)",
    f"{NS}.goggles.capacity": "Network capacity: %s / %s SU",
    f"{NS}.goggles.capacity_free": "Network capacity: %s SU (no limit)",
    f"{NS}.goggles.stalled": "Transmission overloaded",
    f"{NS}.goggles.stalled.speed": "%1$s at %2$s turns at %3$s RPM, but its tier (%4$s) allows only %5$s RPM.",
    f"{NS}.goggles.stalled.stress": "The network carries %1$s SU, but %2$s at %3$s (%4$s tier) takes only %5$s SU.",
    f"{NS}.goggles.stalled.fix": "Upgrade that part to a stronger tier, or lower the speed or the load. The network starts again by itself.",
})
p = f"{A}lang/en_us.json"
old = json.load(open(p, encoding="utf-8")) if os.path.exists(p) else {}
old.update(lang)
w(p, dict(sorted(old.items())))

bad = [k for k, v in lang.items() if any(c in v for c in "\u2013\u2014") or any(ord(c) > 127 for c in v)]
print("ok", MC, "| lines with dashes or non-ASCII:", bad)
