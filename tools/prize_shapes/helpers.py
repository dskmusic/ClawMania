from engine import *

def smile(fx, fy, s):
    return [stroke(arcp(fx, fy + 0.16 * s, 0.15 * s, 0.11 * s, 20, 160), "k", 0.045 * s)]

def cheeks(fx, fy, s, dx=0.5):
    return [circ(fx + sg * dx * s, fy + 0.12 * s, 0.1 * s, "#FF8A80", a=0.55) for sg in (-1, 1)]

def crown(x, y, s=1.0):
    """corona con la base centrada en (x,y)"""
    cr = P((-0.45, 0), (-0.55, -0.45), (-0.2, -0.2), (0, -0.55), (0.2, -0.2), (0.55, -0.45), (0.45, 0)).tf(x, y, s, s)
    return [fill(cr, "#FFD54F", need=("crown",)), stroke(cr, "#FF8F00", 0.04 * s, need=("crown",)), circ(x, y - 0.35 * s, 0.06 * s, "#FF4081", need=("crown",))]

def halo(x, y, s=1.0):
    return [stroke(ell(x, y, 0.45 * s, 0.14 * s), "#FFE57F", 0.07 * s, need=("halo",))]

def topper(x, y, s=1.0):
    return crown(x, y, s) + halo(x, y - 0.05 * s, s)

def eye(x, y, s=1.0, r=0.085):
    return [circ(x, y, r * s, "k"), circ(x - 0.025 * s, y - 0.03 * s, 0.03 * s, "w")]

def mouth(x, y, w=0.3, curve=0.1, sw=0.045):
    return stroke(Pth().m(x - w / 2, y).q(x, y + curve * 2, x + w / 2, y), "k", sw)

def _flat(xs):
    for x in xs:
        if isinstance(x, list): yield from _flat(x)
        else: yield x

def S(flag, *layers):
    """capas visibles solo con el rasgo `flag`"""
    out = list(_flat(layers))
    for l in out: l["need"] = tuple(l["need"]) + ((flag,) if flag else ())
    return out

def leg(x, top, bot, w, col, **k):
    return fill(rrect(x - w / 2, top, w, bot - top, w * 0.45), col, **k)

def wings_back(flag="x_wings"):
    return [fill(Pth().m(s * 0.0 - 0.15, -0.2).cu(-0.35, -0.75, -0.9, -1.35, -1.15, -1.1).cu(-1.0, -0.9, -0.95, -0.7, -0.85, -0.45).cu(-0.75, -0.55, -0.55, -0.45, -0.35, -0.15).z(), "w", a=0.92, need=(flag,)) for s in (0,)] + \
           [stroke(Pth().m(-0.2, -0.25).cu(-0.45, -0.8, -0.85, -1.2, -1.1, -1.08), "c1", 0.04, need=(flag,))]

# ---------------------------------------------------------------- atajos para formas nuevas
INK, WOOD, METAL, GOLD, GLASS = "#455A64", "#A1662F", "#B0BEC5", "#FFD54F", "#B3E5FC"
def E(x, y, rx, ry, col, rot=0, **k): return fill(ell(x, y, rx, ry, rot), col, sh=True, **k)
def C(x, y, r, col, **k): return circ(x, y, r, col, sh=True, **k)
def F(path, col, **k): return fill(path, col, sh=True, **k)
def B(x, y, w, h, r, col, **k): return fill(rrect(x, y, w, h, r), col, sh=True, **k)
def ln(col, sw, *pts, **k):
    """polilinea"""
    p = Pth().m(*pts[0])
    for q in pts[1:]: p.l(*q)
    return stroke(p, col, sw, **k)
def SM(col, *pts, **k): return fill(smooth(pts), col, sh=True, **k)          # mancha suave por puntos
def arc(x, y, rx, ry, a0, a1, col, sw, **k): return stroke(arcp(x, y, rx, ry, a0, a1), col, sw, **k)
def shine(x, y, s=1.0, a=0.6): return [fill(ell(x, y, 0.1 * s, 0.2 * s, 35), "w", a=a), circ(x - 0.1 * s, y + 0.27 * s, 0.05 * s, "w", a=a)]
def big_eye(x, y, r, px=0.0, py=0.0): return [circ(x, y, r, "w"), circ(x + px, y + py, r * 0.55, "k"), circ(x + px - r * 0.18, y + py - r * 0.2, r * 0.18, "w")]
def fur(x, y, r, n=24, d=0.13): return star(x, y, r * (1 + d), r * (1 - d * 0.6), n)
def leaf(x, y, l, rot, col="#66BB6A", **k): return F(Pth().m(0, 0).cu(l * 0.25, -l * 0.4, l * 0.75, -l * 0.4, l, 0).cu(l * 0.75, l * 0.4, l * 0.25, l * 0.4, 0, 0).z().tf(x, y, 1, 1, rot), col, **k)
def bow(x, y, s, col): return [F(Pth().m(0, 0).cu(d * 0.2, -0.3, d * 0.55, -0.35, d * 0.55, 0).cu(d * 0.55, 0.35, d * 0.2, 0.3, 0, 0).z().tf(x, y, s), col) for d in (-1, 1)] + [C(x, y, 0.13 * s, col + "-15" if "+" not in col and "-" not in col else col)]
def heart(x, y, s): return Pth().m(0, 0.9).cu(-1.35, 0.05, -0.95, -0.95, 0, -0.45).cu(0.95, -0.95, 1.35, 0.05, 0, 0.9).z().tf(x, y, s)
def wave_row(y, col="#4FC3F7", sw=0.09): return stroke(Pth().m(-1.1, y).q(-0.92, y - 0.13, -0.73, y).q(-0.55, y + 0.13, -0.37, y).q(-0.18, y - 0.13, 0, y).q(0.18, y + 0.13, 0.37, y).q(0.55, y - 0.13, 0.73, y).q(0.92, y + 0.13, 1.1, y), col, sw)
def N(flag, *ls):
    """capas visibles solo SIN el rasgo"""
    out = list(_flat(ls))
    for l in out: l["none"] = tuple(l["none"]) + (flag,)
    return out
def sh(name, body, y=None, s=0.75, x=0.0, top=(), ck=True, crown_at=None):
    """forma con cara estandar en (x,y) y corona/aureola opcional en crown_at=(x,y,escala)"""
    t = list(top)
    if y is not None: t += smile(x, y, s) + (cheeks(x, y, s) if ck else [])
    if crown_at: t += crown(*crown_at) + halo(crown_at[0], crown_at[1] - 0.2 * crown_at[2], crown_at[2])
    shape(name, list(body), t, face=(x, y or 0, s), eyes=0 if y is None else 2)
