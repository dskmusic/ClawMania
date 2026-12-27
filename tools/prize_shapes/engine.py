"""Motor de formas de premio: se describen UNA vez aqui (datos) y de aqui salen
  - la vista previa en PNG (matplotlib, para revisar el dibujo sin compilar), y
  - app/.../art/ShapeData.kt (lo que dibuja la app, via un interprete pequeno en PrizeArt.kt).
Coordenadas: espacio unitario del premio (radio 1, y hacia abajo). Mantener todo dentro de ~±1.5.
Colores: c0 c1 c2 (paleta del premio), w (blanco), k (tinta), #RRGGBB; sufijo +N aclara N%, -N oscurece N%.
Condiciones: need=(rasgos que deben estar), none=(que no deben), one=(al menos uno).
"""
import math, re, json, os

class Pth:
    def __init__(s, cmds=None): s.c = cmds or []
    def m(s, x, y): s.c.append(("M", [x, y])); return s
    def l(s, x, y): s.c.append(("L", [x, y])); return s
    def cu(s, a, b, c, d, e, f): s.c.append(("C", [a, b, c, d, e, f])); return s
    def q(s, a, b, c, d): s.c.append(("Q", [a, b, c, d])); return s
    def z(s): s.c.append(("Z", [])); return s
    def tf(s, tx=0, ty=0, sx=1, sy=None, rot=0):
        sy = sx if sy is None else sy
        ca, sa = math.cos(math.radians(rot)), math.sin(math.radians(rot))
        out = []
        for k, v in s.c:
            nv = []
            for i in range(0, len(v), 2):
                x, y = v[i] * sx, v[i + 1] * sy
                nv += [x * ca - y * sa + tx, x * sa + y * ca + ty]
            out.append((k, nv))
        return Pth(out)
    def mx(s): return s.tf(sx=-1, sy=1)
    def svg(s): return " ".join(k + "".join(" %g" % round(x, 3) for x in v) for k, v in s.c)

def P(*pts):
    p = Pth(); first = True
    for x, y in pts:
        p.m(x, y) if first else p.l(x, y); first = False
    return p.z()

def smooth(pts, closed=True):
    """curva suave (Catmull-Rom -> cubicas) por los puntos"""
    n = len(pts); p = Pth().m(*pts[0])
    rng = range(n) if closed else range(n - 1)
    for i in rng:
        p0 = pts[(i - 1) % n] if closed or i > 0 else pts[i]
        p1 = pts[i]; p2 = pts[(i + 1) % n]
        p3 = pts[(i + 2) % n] if closed or i + 2 < n else p2
        p.cu(p1[0] + (p2[0] - p0[0]) / 6, p1[1] + (p2[1] - p0[1]) / 6, p2[0] - (p3[0] - p1[0]) / 6, p2[1] - (p3[1] - p1[1]) / 6, p2[0], p2[1])
    return p.z() if closed else p

def ell(cx, cy, rx, ry, rot=0):
    k = 0.5523
    p = Pth().m(rx, 0).cu(rx, k * ry, k * rx, ry, 0, ry).cu(-k * rx, ry, -rx, k * ry, -rx, 0).cu(-rx, -k * ry, -k * rx, -ry, 0, -ry).cu(k * rx, -ry, rx, -k * ry, rx, 0).z()
    return p.tf(cx, cy, 1, 1, rot)

def rrect(x, y, w, h, r):
    return Pth().m(x + r, y).l(x + w - r, y).q(x + w, y, x + w, y + r).l(x + w, y + h - r).q(x + w, y + h, x + w - r, y + h).l(x + r, y + h).q(x, y + h, x, y + h - r).l(x, y + r).q(x, y, x + r, y).z()

def star(cx, cy, ro, ri, n=5, rot=-90):
    pts = []
    for i in range(n * 2):
        r = ro if i % 2 == 0 else ri; a = math.radians(rot + i * 180 / n)
        pts.append((cx + math.cos(a) * r, cy + math.sin(a) * r))
    return P(*pts)

def arcp(cx, cy, rx, ry, a0, a1, steps=14):
    """arco (grados, y hacia abajo) como polilinea suave abierta"""
    pts = [(cx + math.cos(math.radians(a0 + (a1 - a0) * i / steps)) * rx, cy + math.sin(math.radians(a0 + (a1 - a0) * i / steps)) * ry) for i in range(steps + 1)]
    p = Pth().m(*pts[0])
    for x, y in pts[1:]: p.l(x, y)
    return p

def L(op, col, path=None, v=(), sw=0, a=1, sh=False, need=(), none=(), one=()):
    return dict(op=op, col=col, path=path, v=list(v), sw=sw, a=a, sh=sh, need=tuple(need), none=tuple(none), one=tuple(one))
def fill(path, col, **k): return L("p", col, path, **k)
def stroke(path, col, sw, **k): return L("P", col, path, sw=sw, **k)
def circ(x, y, r, col, **k): return L("c", col, v=(x, y, r), **k)
def line(x1, y1, x2, y2, col, sw, **k): return L("l", col, v=(x1, y1, x2, y2), sw=sw, **k)

def both(layer_fn):
    """duplica una capa en espejo (x -> -x): layer_fn(s) con s=+1/-1"""
    return [layer_fn(1), layer_fn(-1)]

SHAPES = {}
def shape(name, body, top=(), face=(0, 0, 0.8), eyes=2):
    flat = lambda xs: [y for x in xs for y in (flat(x) if isinstance(x, list) else [x])]
    SHAPES[name] = dict(body=flat(body), top=flat(top), face=face, eyes=eyes)

# ---------------------------------------------------------------- colores
def parse_col(col):
    m = re.match(r"^(c0|c1|c2|w|k|#[0-9A-Fa-f]{6})([+-]\d+)?$", col)
    assert m, col
    base, mod = m.group(1), int(m.group(2) or 0)
    return base, mod / 100.0

def resolve(col, pal):
    base, mod = parse_col(col)
    h = {"w": "#FFFFFF", "k": "#263238"}.get(base) or (pal[int(base[1])] if base[0] == "c" and len(base) == 2 else base)
    r, g, b = int(h[1:3], 16) / 255, int(h[3:5], 16) / 255, int(h[5:7], 16) / 255
    t = 1.0 if mod > 0 else 0.0
    f = abs(mod)
    return (r + (t - r) * f, g + (t - g) * f, b + (t - b) * f)

# ---------------------------------------------------------------- Kotlin
def kt_str(s): return '"' + s.replace("\\", "\\\\").replace('"', '\\"') + '"'
def kt_arr(t): return "NONE" if not t else "arrayOf(" + ", ".join(kt_str(x) for x in t) + ")"

def emit_kotlin(path):
    def lay(l):
        base, mod = parse_col(l["col"])
        role = {"c0": 0, "c1": 1, "c2": 2}.get(base, 3)
        hexv = {"w": "0xFFFFFFFF", "k": "0xFF263238"}.get(base) or ("0xFF" + base[1:].upper() if base[0] == "#" else "0")
        d = "svg(%s)" % kt_str(l["path"].svg()) if l["path"] is not None else "null"
        v = "floatArrayOf(%s)" % ", ".join("%gf" % round(x, 3) for x in l["v"]) if l["v"] else "NOV"
        return "L('%s', %d, %sL, %gf, %s, %s, %s, %s, %s, %s, %gf, %gf)" % (l["op"], role, hexv, mod, d, v, kt_arr(l["need"]), kt_arr(l["none"]), kt_arr(l["one"]), "true" if l["sh"] else "false", l["sw"], l["a"])
    out = ["// GENERADO por tools/prize_shapes/build.py - no editar a mano (editar tools/prize_shapes/defs_*.py y regenerar).",
           "package com.dskmusic.clawmania.art", ""]
    for name, s in SHAPES.items():
        for part in ("body", "top"):
            out.append("private fun %s_%s(): List<L> = listOf(" % (part[0], name))
            out.append(",\n".join("    " + lay(l) for l in s[part]))
            out.append(")\n")
    # cada forma se construye la primera vez que se dibuja (parsear todos los trazados de golpe congelaria el arranque)
    out += ["internal val SHAPE_DATA: Map<String, Lazy<ShapeDef>> = mapOf("]
    for name, s in SHAPES.items():
        fx, fy, fs = s["face"]
        out.append('    %s to lazy { ShapeDef(b_%s(), t_%s(), %gf, %gf, %gf, %d) },' % (kt_str(name), name, name, fx, fy, fs, s["eyes"]))
    out.append(")\n")
    open(path, "w", encoding="utf-8", newline="\n").write("\n".join(out))

# ---------------------------------------------------------------- vista previa
def preview(prizes, out_png, title, cols=5):
    import matplotlib; matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    from matplotlib.patches import PathPatch, Circle, Rectangle, FancyBboxPatch
    from matplotlib.path import Path as MP
    rows = (len(prizes) + cols - 1) // cols
    fig, axs = plt.subplots(rows, cols, figsize=(cols * 2.6, rows * 3.0), facecolor="white")
    axs = axs.ravel() if rows * cols > 1 else [axs]
    for ax in axs: ax.axis("off")
    def to_mp(p):
        verts, codes = [], []
        cur = None
        for k, v in p.c:
            if k == "M": verts.append((v[0], v[1])); codes.append(MP.MOVETO)
            elif k == "L": verts.append((v[0], v[1])); codes.append(MP.LINETO)
            elif k == "C": verts += [(v[0], v[1]), (v[2], v[3]), (v[4], v[5])]; codes += [MP.CURVE4] * 3
            elif k == "Q": verts += [(v[0], v[1]), (v[2], v[3])]; codes += [MP.CURVE3] * 2
            elif k == "Z": verts.append(verts[-1] if verts else (0, 0)); codes.append(MP.CLOSEPOLY)
        return MP(verts, codes)
    def ok(l, f):
        return all(x in f for x in l["need"]) and not any(x in f for x in l["none"]) and (not l["one"] or any(x in f for x in l["one"]))
    for ax, p in zip(axs, prizes):
        ax.set_xlim(-1.9, 1.9); ax.set_ylim(1.9, -1.9); ax.set_aspect("equal")
        ax.add_patch(FancyBboxPatch((-1.85, -1.85), 3.7, 3.7, boxstyle="round,pad=0,rounding_size=0.25", fc="#241447", ec="none", zorder=0))
        pal = ["#" + c.lstrip("#") for c in p["col"]]; f = set(p["f"]); sd = SHAPES[p["shape"]]
        z = 1
        def draw(ls):
            nonlocal z
            for l in ls:
                if not ok(l, f): continue
                c = resolve(l["col"], pal)
                if l["op"] == "p": ax.add_patch(PathPatch(to_mp(l["path"]), fc=c, ec="none", alpha=l["a"], zorder=z))
                elif l["op"] == "P": ax.add_patch(PathPatch(to_mp(l["path"]), fc="none", ec=c, lw=max(0.6, l["sw"] * 40), alpha=l["a"], zorder=z, capstyle="round", joinstyle="round"))
                elif l["op"] == "c": ax.add_patch(Circle((l["v"][0], l["v"][1]), l["v"][2], fc=c, ec="none", alpha=l["a"], zorder=z))
                elif l["op"] == "l": ax.plot([l["v"][0], l["v"][2]], [l["v"][1], l["v"][3]], color=c, lw=max(0.6, l["sw"] * 40), alpha=l["a"], zorder=z, solid_capstyle="round")
                z += 1
        draw(sd["body"])
        fx, fy, fs = sd["face"]
        if sd["eyes"] == 2:
            for s in (-1, 1):
                ax.add_patch(Circle((fx + s * 0.3 * fs, fy - 0.08 * fs), 0.09 * fs, fc="#263238", zorder=z)); ax.add_patch(Circle((fx + s * 0.3 * fs - 0.03 * fs, fy - 0.11 * fs), 0.03 * fs, fc="w", zorder=z + 1))
        elif sd["eyes"] == 1:
            ax.add_patch(Circle((fx + 0.1 * fs, fy - 0.08 * fs), 0.1 * fs, fc="#263238", zorder=z)); ax.add_patch(Circle((fx + 0.07 * fs, fy - 0.11 * fs), 0.035 * fs, fc="w", zorder=z + 1))
        z += 2
        draw(sd["top"])
        ax.text(0, 1.62, p["name_es"], ha="center", va="center", color="white", fontsize=8, fontweight="bold", zorder=99)
        ax.text(0, 1.8, p["id"] + " - " + p["shape"], ha="center", va="center", color="#B9A8E0", fontsize=6, zorder=99)
    fig.suptitle(title, fontsize=14, fontweight="bold")
    fig.tight_layout(); fig.savefig(out_png, dpi=90); plt.close(fig)

def preview_pixels(prizes, out_png):
    from PIL import Image, ImageDraw
    im = Image.new("RGB", (5 * 200, 5 * 200), "#241447"); d = ImageDraw.Draw(im)
    for n, p in enumerate(prizes):
        pal = p["col"]; rows = p["px"].split("/"); c = 150 / len(rows)
        cm = {"1": "c0", "2": "c1", "3": "c2", "d": "c0-28", "l": "c0+45", "w": "w", "k": "k"}
        for y, r in enumerate(rows):
            for x, ch in enumerate(r):
                if ch in cm: d.rectangle([n % 5 * 200 + 25 + x * c, n // 5 * 200 + 12 + y * c, n % 5 * 200 + 25 + (x + 1) * c, n // 5 * 200 + 12 + (y + 1) * c], fill=tuple(int(v * 255) for v in resolve(cm[ch], pal)))
        d.text((n % 5 * 200 + 30, n // 5 * 200 + 175), p["name_es"], fill="white")
    im.save(out_png)
