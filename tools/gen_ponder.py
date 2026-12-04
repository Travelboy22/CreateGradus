"""Writes the ponder structures (assets/creategradus/ponder/*.nbt) and copies the scene text from
GradusScenes.java into the lang file. Run from the project folder: python tools/gen_ponder.py"""
import json
import os
import re
import sys

sys.path.insert(0, os.path.dirname(__file__))
import nbt  # noqa: E402

NS = "creategradus"
A = f"src/main/resources/assets/{NS}/"
SCENES = f"src/main/java/dev/travelboy/{NS}/client/ponder/GradusScenes.java"
PLUGIN = f"src/main/java/dev/travelboy/{NS}/client/ponder/GradusPonderPlugin.java"
# Create's own ponder structures carry this data version; Ponder reads them the same on 1.20.1 and 1.21.1.
DATA_VERSION = 2230


class Structure:
    def __init__(self, sx, sy, sz):
        self.size = (sx, sy, sz)
        self.palette, self.blocks = [], {}
        for x in range(sx):
            for z in range(sz):
                self.put((x, 0, z), "minecraft:snow_block" if (x + z) % 2 else "minecraft:white_concrete")

    def put(self, pos, name, props=None, be=None):
        state = {"Name": name}
        if props:
            state["Properties"] = dict(props)
        if state not in self.palette:
            self.palette.append(state)
        self.blocks[pos] = (self.palette.index(state), be)

    def kinetic(self, pos, name, props, speed, be_id):
        self.put(pos, name, props, {"id": be_id, "Speed": nbt.Tag(nbt.FLOAT, float(speed))})

    def save(self, name):
        blocks = []
        for pos, (state, be) in sorted(self.blocks.items()):
            b = {"pos": list(pos), "state": state}
            if be:
                b["nbt"] = be
            blocks.append(b)
        root = {
            "size": list(self.size),
            "entities": nbt.Tag(nbt.LIST, [], nbt.COMPOUND),
            "blocks": blocks,
            "palette": self.palette,
            "DataVersion": DATA_VERSION,
        }
        path = f"{A}ponder/{name}.nbt"
        os.makedirs(os.path.dirname(path), exist_ok=True)
        nbt.write(path, root)


def ax(a):
    return {"axis": a, "waterlogged": "false"}


SIMPLE = "create:simple_kinetic"
TIERED = f"{NS}:tiered_kinetic"


def motor(s, pos, facing, speed):
    s.put(pos, "create:creative_motor", {"facing": facing},
          {"id": "create:motor", "Speed": nbt.Tag(nbt.FLOAT, float(speed)), "ScrollValue": int(speed)})


# speed_limit: motor, then bronze, andesite, bronze, bronze shafts along X
s = Structure(5, 2, 5)
motor(s, (0, 1, 2), "east", 64)
for x in range(1, 5):
    if x == 2:
        s.kinetic((x, 1, 2), "create:shaft", ax("x"), 64, SIMPLE)
    else:
        s.kinetic((x, 1, 2), f"{NS}:bronze_shaft", ax("x"), 64, TIERED)
s.save("speed_limit")

# stress_limit: motor, an andesite shaft, five presses
s = Structure(7, 2, 7)
motor(s, (0, 1, 3), "east", 64)
s.kinetic((1, 1, 3), "create:shaft", ax("x"), 64, SIMPLE)
for x in range(2, 7):
    s.put((x, 1, 3), "create:mechanical_press", {"facing": "east"},
          {"id": "create:mechanical_press", "Speed": nbt.Tag(nbt.FLOAT, 64.0)})
s.save("stress_limit")

# cog_speedup: motor on a large andesite cogwheel, a small andesite cogwheel beside it, a bronze shaft on that
s = Structure(5, 3, 5)
s.kinetic((2, 1, 2), "create:large_cogwheel", ax("y"), 24, SIMPLE)
motor(s, (2, 2, 2), "down", 24)
s.kinetic((3, 1, 1), "create:cogwheel", ax("y"), -48, SIMPLE)
s.kinetic((3, 2, 1), f"{NS}:bronze_shaft", ax("y"), -48, TIERED)
s.save("cog_speedup")

# encasing: a line of bronze shafts
s = Structure(5, 2, 5)
for x in range(5):
    s.kinetic((x, 1, 2), f"{NS}:bronze_shaft", ax("x"), 32, TIERED)
s.save("encasing")

# Lang: scene titles and texts, in the order Ponder numbers them, plus the tag.
src = open(SCENES, encoding="utf-8").read()
lang = {}
for part in src.split("scene.title(")[1:]:
    m = re.match(r'"([a-z_]+)",\s*"([^"]+)"', part)
    sid, title = m.group(1), m.group(2)
    lang[f"{NS}.ponder.{sid}.header"] = title
    for i, text in enumerate(re.findall(r'\.text\("((?:[^"\\]|\\.)*)"\)', part), 1):
        lang[f"{NS}.ponder.{sid}.text_{i}"] = text.replace('\\"', '"')
plugin = open(PLUGIN, encoding="utf-8").read()
lang[f"{NS}.ponder.tag.tiered_parts"] = re.search(r'\.title\("([^"]+)"\)', plugin).group(1)
lang[f"{NS}.ponder.tag.tiered_parts.description"] = re.search(r'\.description\("([^"]+)"\)', plugin).group(1)

p = f"{A}lang/en_us.json"
old = json.load(open(p, encoding="utf-8"))
old = {k: v for k, v in old.items() if not k.startswith(f"{NS}.ponder.")}
old.update(lang)
with open(p, "w", encoding="utf-8", newline="\n") as f:
    json.dump(dict(sorted(old.items())), f, indent=2, ensure_ascii=False)
    f.write("\n")

bad = [k for k, v in lang.items() if any(c in v for c in "–—") or any(ord(c) > 127 for c in v)]
print("ok:", len(lang), "ponder lang lines | with dashes or non-ASCII:", bad)
