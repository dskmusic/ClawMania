import sys, json, os, importlib
sys.path.insert(0, os.path.dirname(__file__)); sys.path.insert(0, os.path.join(os.path.dirname(__file__), ".."))
import engine
import shape_overrides
for m in ("defs_bugs", "defs_birds", "defs_beasts", "defs_dino", "defs_sea", "defs_vehicles", "defs_sports", "defs_critter", "defs_space", "defs_food", "defs_things", "defs_extras"):
    importlib.import_module(m)
ROOT = os.path.join(os.path.dirname(__file__), "..", "..")
prizes = json.load(open(os.path.join(ROOT, "app/src/main/assets/content/prizes.json"), encoding="utf-8"))
for p in prizes:
    shape_overrides.apply(p)
mine = [p for p in prizes if p["shape"] in engine.SHAPES]
out = sys.argv[1] if len(sys.argv) > 1 else os.environ.get("TEMP", ".")
groups = {}
for p in mine: groups.setdefault(p["c"], []).append(p)
only = sys.argv[2:]   # colecciones a previsualizar (vacio = todas)
for c, ps in groups.items():
    if only and c not in only: continue
    engine.preview(ps, os.path.join(out, "prev_%s.png" % c), c)
if not only or "retro" in only: engine.preview_pixels([p for p in prizes if p["shape"] == "pixel"], os.path.join(out, "prev_retro.png"))
engine.emit_kotlin(os.path.join(ROOT, "app/src/main/java/com/dskmusic/clawmania/art/ShapeData.kt"))
print("shapes:", len(engine.SHAPES), "prizes:", len(mine))
