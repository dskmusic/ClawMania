"""Deportes: balones con sus costuras reales (proyectadas desde la esfera) y material deportivo."""
from helpers import *
from defs_vehicles import spoked, wheel, box, lamp, MET, RIM

R = 0.95
def rot3(p, ax, ay, az=0):
    x, y, z = p
    for a, k in ((ax, 0), (ay, 1), (az, 2)):
        c, s = math.cos(math.radians(a)), math.sin(math.radians(a))
        if k == 0: y, z = y * c - z * s, y * s + z * c
        elif k == 1: x, z = x * c + z * s, -x * s + z * c
        else: x, y = x * c - y * s, x * s + y * c
    return x, y, z
def norm(p):
    n = math.sqrt(sum(v * v for v in p)); return tuple(v / n for v in p)
def limb(p, r=R):
    """proyecta; lo que cae detras se lleva al borde visible"""
    x, y, z = p
    if z < 0: n = math.hypot(x, y) or 1; x, y = x / n, y / n
    return x * r, y * r
def seam(pts, col, sw, r=R, **k):
    """linea sobre la esfera: solo los tramos de la cara visible"""
    out, run = [], []
    for p in list(pts) + [(0, 0, -1)]:
        if p[2] > 0.02: run.append((p[0] * r, p[1] * r))
        else:
            if len(run) > 2: out.append(stroke(smooth(run, False), col, sw, **k))
            run = []
    return out
def patch(pts, col, r=R, **k):
    if sum(p[2] for p in pts) / len(pts) < -0.15 or not any(p[2] > 0 for p in pts): return []
    return [fill(P(*[limb(p, r) for p in pts]), col, **k)]
def slerp(a, b, n=5): return [norm(tuple(a[i] + (b[i] - a[i]) * t / n for i in range(3))) for t in range(n)]
def ring(ax, ay, off=0.0, n=48):
    """circulo de la esfera (paralelo a distancia `off` del centro) girado"""
    q = math.sqrt(1 - off * off)
    return [rot3((math.cos(2 * math.pi * i / n) * q, math.sin(2 * math.pi * i / n) * q, off), ax, ay) for i in range(n + 1)]
def ball_face(y=0.0, s=0.8): return [smile(0, y, s), cheeks(0, y, s)]

# --- futbol: icosaedro truncado con un hexagono de frente (ahi va la cara)
G = (1 + 5 ** 0.5) / 2
ICO = [norm(v) for a in (-1, 1) for b in (-G, G) for v in ((0, a, b), (a, b, 0), (b, 0, a))]
def _ico():
    f = norm(tuple(sum(v[i] for v in ((0, 1, G), (0, -1, G), (G, 0, 1))) for i in range(3)))   # centro de una cara -> al frente
    ay = -math.degrees(math.atan2(f[0], f[2])); q = [rot3(v, 0, ay) for v in ICO]; g = rot3(f, 0, ay)
    q = [rot3(v, math.degrees(math.atan2(g[1], g[2])), 0) for v in q]
    return [rot3(v, 0, 0, 90) for v in q]
ico = _ico(); pent, edges = [], []
for i, v in enumerate(ico):
    nb = sorted((j for j in range(12) if j != i), key=lambda j: -sum(a * b for a, b in zip(v, ico[j])))[:5]
    u = norm(tuple(ico[nb[0]][k] - v[k] * sum(a * b for a, b in zip(v, ico[nb[0]])) for k in range(3)))
    w = (v[1] * u[2] - v[2] * u[1], v[2] * u[0] - v[0] * u[2], v[0] * u[1] - v[1] * u[0])
    nb.sort(key=lambda j: math.atan2(sum(a * b for a, b in zip(ico[j], w)), sum(a * b for a, b in zip(ico[j], u))))
    c = [norm(tuple(v[k] * 2 / 3 + ico[j][k] / 3 for k in range(3))) for j in nb]
    pent.append([p for a, b in zip(c, c[1:] + c[:1]) for p in slerp(a, b)])
    edges += [slerp(norm(tuple(v[k] * 2 / 3 + ico[j][k] / 3 for k in range(3))), norm(tuple(v[k] / 3 + ico[j][k] * 2 / 3 for k in range(3))), 6) for j in nb if j > i]
shape("soccer", [circ(0, 0, R, "c0", sh=True), [seam(e, "#90A4AE", 0.035, none=("x_c2",)) + seam(e, "c2-10", 0.035, need=("x_c2",)) for e in edges],
                 [patch(p, "c1", none=("x_c2",)) + patch(p, "c2", need=("x_c2",)) for p in pent]], ball_face(0, 0.75), face=(0, 0, 0.75))

shape("basket", [circ(0, 0, R, "c0", sh=True), seam(ring(0, 78), "c2", 0.05), seam(ring(80, 0), "c2", 0.05), [seam(ring(0, 90 - 4, o), "c2", 0.05) for o in (-0.62, 0.62)]], ball_face(0.38, 0.75), face=(0, 0.38, 0.75))
shape("tennis", [circ(0, 0, R, "c0", sh=True), [stroke(Pth().m(s * 0.62, -0.7).cu(s * 0.3, -0.35, s * 0.3, 0.35, s * 0.62, 0.7), "w", 0.09) for s in (-1, 1)],
                 [line(math.cos(a) * 0.8, math.sin(a) * 0.8, math.cos(a) * 0.86, math.sin(a) * 0.86, "c0-25", 0.03) for a in [i * 0.42 for i in range(15)]]], ball_face(0, 0.62), face=(0, 0, 0.62))
def stitch(s, t):
    a, b, c, d = (0.62, -0.7), (0.32, -0.35), (0.32, 0.35), (0.62, 0.7); u = 1 - t
    x, y = (u ** 3 * a[i] + 3 * u * u * t * b[i] + 3 * u * t * t * c[i] + t ** 3 * d[i] for i in (0, 1))
    return [line(s * (x - 0.09), y - 0.05, s * x, y, "c2", 0.04), line(s * (x + 0.09), y - 0.07, s * x, y, "c2", 0.04)]
shape("baseball", [circ(0, 0, R, "c0", sh=True), [stroke(Pth().m(s * 0.62, -0.7).cu(s * 0.32, -0.35, s * 0.32, 0.35, s * 0.62, 0.7), "c2", 0.035) for s in (-1, 1)], [stitch(s, 0.06 + i * 0.125) for s in (-1, 1) for i in range(8)]], ball_face(0, 0.6), face=(0, 0, 0.6))

# --- voleibol: cubo inflado, cada cara con tres franjas
def _volley():
    fil, sea = [], []
    for ax in range(3):
        for sg in (-1, 1):
            def pt(u, v):
                p = [0, 0, 0]; p[ax] = sg; p[(ax + 1) % 3] = u; p[(ax + 2) % 3] = v
                return rot3(norm(p), 32, 40, 12)
            for k in range(3):
                a, b = -1 + 2 * k / 3, -1 + 2 * (k + 1) / 3; t = [-1 + i / 5 for i in range(11)]
                quad = [pt(a, x) for x in t] + [pt(x, 1) for x in (a, (a + b) / 2, b)] + [pt(b, -x) for x in t] + [pt((a + b) / 2, -1)]
                fil += patch(quad, ("c0", "c2", "w")[k]); sea += seam([pt(a, x) for x in t], "c2-35", 0.03) + seam([pt(b, x) for x in t], "c2-35", 0.03)
            for e in (-1, 1): sea += seam([pt(-1 + i / 5, e) for i in range(11)], "c2-35", 0.03)
    return fil + sea
shape("volley", [circ(0, 0, R, "c0", sh=True), _volley()], eyes=0)

def _dimples():
    out = []; n = 150
    for i in range(n):
        z = 1 - 2 * (i + 0.5) / n; a = i * 2.399963; q = math.sqrt(1 - z * z); x, y = math.cos(a) * q, math.sin(a) * q
        if z > 0.15 and not (abs(x) < 0.42 and -0.24 < y < 0.36): out.append(fill(ell(x * 0.78, y * 0.78 - 0.24, 0.05 * z, 0.05, math.degrees(math.atan2(y, x))), "c1-16"))
    return out
shape("golf", [fill(Pth().m(-0.34, 0.5).l(0.34, 0.5).q(0.12, 0.66, 0.08, 0.8).l(0.0, 1.18).l(-0.08, 0.8).q(-0.12, 0.66, -0.34, 0.5).z(), "#FF7043", sh=True), circ(0, -0.24, 0.8, "c0", sh=True), _dimples()], ball_face(-0.22, 0.66), face=(0, -0.22, 0.66))

def rp(p): return p.tf(rot=-28)
shape("rugby", [fill(rp(Pth().m(-1.15, 0).cu(-0.75, -0.85, 0.75, -0.85, 1.15, 0).cu(0.75, 0.85, -0.75, 0.85, -1.15, 0).z()), "c0", sh=True),
    [stroke(rp(Pth().m(s * 0.72, -0.46).q(s * 0.86, 0, s * 0.72, 0.46)), "w", 0.11) for s in (-1, 1)], stroke(rp(Pth().m(-0.34, -0.42).l(0.34, -0.42)), "w", 0.05), [stroke(rp(Pth().m(-0.27 + 0.18 * i, -0.52).l(-0.27 + 0.18 * i, -0.32)), "w", 0.055) for i in range(4)]],
    ball_face(0.12, 0.75), face=(0, 0.12, 0.75))

# ------------------------------------------------------------ material
def _strings():
    o = []
    for i in range(-3, 4):
        d = i * 0.155; q = math.sqrt(1 - (d / 0.6) ** 2); o += [line(d, -0.42 - 0.7 * q, d, -0.42 + 0.7 * q, "w", 0.025), line(-0.6 * math.sqrt(1 - (d / 0.7) ** 2), -0.42 + d, 0.6 * math.sqrt(1 - (d / 0.7) ** 2), -0.42 + d, "w", 0.025)]
    return o
def tilt(ls, a):
    """gira capas alrededor del origen"""
    for l in ls:
        if l["path"] is not None: l["path"] = l["path"].tf(rot=a)
        c, s = math.cos(math.radians(a)), math.sin(math.radians(a)); v = l["v"]
        for i in range(0, 4 if l["op"] == "l" else 2 if l["op"] == "c" else 0, 2): v[i], v[i + 1] = v[i] * c - v[i + 1] * s, v[i] * s + v[i + 1] * c
    return ls
shape("racket", tilt(S(None, fill(ell(0, -0.42, 0.6, 0.7), "w", a=0.18), _strings(), stroke(Pth().m(-0.32, 0.17).l(0, 0.55).l(0.32, 0.17), "c0-10", 0.1), stroke(ell(0, -0.42, 0.6, 0.7), "c0", 0.14), line(0, 0.5, 0, 0.72, "c0", 0.15), line(0, 0.75, 0, 1.12, "#8D5A2B", 0.2), [line(-0.08, 0.78 + 0.13 * i, 0.08, 0.84 + 0.13 * i, "#D7A86E", 0.035) for i in range(3)]), 32)
      + [circ(0.55, 0.68, 0.29, "#C6FF00", sh=True), stroke(Pth().m(0.34, 0.52).q(0.55, 0.66, 0.49, 0.93), "w", 0.05)], eyes=0)

shape("sneaker", [
    fill(Pth().m(-1.0, 0.45).cu(-1.08, 0.0, -1.0, -0.4, -0.92, -0.68).q(-0.8, -0.78, -0.68, -0.62).q(-0.5, -0.45, -0.28, -0.6).q(-0.1, -0.72, 0.02, -0.55).cu(0.2, -0.2, 0.5, -0.02, 0.82, 0.06).cu(1.12, 0.15, 1.15, 0.3, 1.13, 0.48).z(), "c0", sh=True),
    fill(Pth().m(1.13, 0.48).cu(1.15, 0.3, 1.12, 0.15, 0.82, 0.06).q(0.6, 0.2, 0.62, 0.48).z(), "c1"), fill(Pth().m(-1.0, 0.45).cu(-1.06, 0.1, -1.0, -0.2, -0.96, -0.45).q(-0.62, -0.1, -0.66, 0.48).z(), "c1"),
    fill(Pth().m(-0.5, 0.28).cu(-0.2, 0.32, 0.2, 0.1, 0.42, -0.08).cu(0.2, -0.02, -0.1, 0.08, -0.32, 0.02).z(), "#FF5252"),
    [line(-0.06 + 0.16 * i, -0.42 + 0.14 * i, -0.24 + 0.16 * i, -0.28 + 0.13 * i, "c1-15", 0.07) for i in range(4)],
    fill(Pth().m(-1.05, 0.42).l(1.14, 0.42).q(1.2, 0.72, 1.0, 0.74).l(-0.92, 0.74).q(-1.08, 0.7, -1.05, 0.42).z(), "w", sh=True), line(-0.98, 0.6, 1.08, 0.6, "c1", 0.06)], eyes=0)

shape("glove", [
    box(-0.45, 0.52, 0.95, 0.55, 0.12, "w", sh=True), line(-0.4, 0.72, 0.45, 0.72, "c0", 0.09), 
    fill(Pth().m(-0.45, 0.6).cu(-0.62, 0.3, -0.8, 0.1, -0.8, -0.3).cu(-0.8, -0.9, -0.35, -1.08, 0.12, -1.05).cu(0.7, -1.02, 0.98, -0.65, 0.95, -0.2).cu(0.92, 0.2, 0.6, 0.35, 0.5, 0.6).z(), "c0", sh=True),
    fill(Pth().m(-0.5, 0.42).cu(-1.0, 0.3, -1.18, -0.05, -1.05, -0.35).cu(-0.92, -0.6, -0.6, -0.5, -0.55, -0.2).cu(-0.5, 0.0, -0.4, 0.1, -0.25, 0.15).z(), "c0+12", sh=True), stroke(Pth().m(-0.55, -0.2).cu(-0.5, 0.0, -0.4, 0.1, -0.25, 0.15), "c0-35", 0.045),
    [stroke(Pth().m(-0.15 + 0.34 * i, -1.0 + 0.03 * i).q(-0.12 + 0.34 * i, -0.85, -0.16 + 0.34 * i, -0.68), "c0-28", 0.045) for i in range(3)]], [smile(0.2, -0.25, 0.8), [circ(0.2 + s * 0.38, -0.14, 0.08, "#FFCDD2", a=0.7) for s in (-1, 1)]], face=(0.2, -0.25, 0.8))

shape("pin", [
    circ(0.62, 0.72, 0.42, "#5C6BC0", sh=True), [circ(0.62 + x, 0.55 + y, 0.05, "#1A237E") for x, y in ((0, 0), (0.14, 0.03), (0.05, 0.13))],
    fill(Pth().m(-0.38, 1.12).cu(-0.62, 0.75, -0.68, 0.35, -0.48, -0.05).cu(-0.35, -0.32, -0.4, -0.5, -0.46, -0.72).cu(-0.5, -1.28, 0.22, -1.28, 0.18, -0.72).cu(0.12, -0.5, 0.07, -0.32, 0.2, -0.05).cu(0.4, 0.35, 0.34, 0.75, 0.1, 1.12).z(), "c0", sh=True),
    stroke(Pth().m(-0.38, -0.42).q(-0.14, -0.34, 0.1, -0.42), "c1", 0.09), stroke(Pth().m(-0.39, -0.24).q(-0.14, -0.16, 0.11, -0.24), "c1", 0.09)], [smile(-0.14, 0.3, 0.75), cheeks(-0.14, 0.3, 0.75, 0.45)], face=(-0.14, 0.3, 0.75))

shape("helmet", [
    stroke(Pth().m(-0.5, 0.3).l(-0.12, 0.92).l(0.35, 0.32), "#CFD8DC", 0.07), box(-0.24, 0.84, 0.24, 0.15, 0.05, "c2"),
    fill(Pth().m(-1.12, 0.3).cu(-1.15, -0.5, -0.55, -0.88, 0.05, -0.85).cu(0.65, -0.82, 1.05, -0.4, 1.12, 0.12).q(1.12, 0.26, 0.95, 0.27).cu(0.4, 0.22, -0.2, 0.32, -0.75, 0.48).q(-1.08, 0.52, -1.12, 0.3).z(), "c0", sh=True),
    [fill(Pth().m(x0, y0).cu(x0 + 0.1, y0 - 0.32, x1 - 0.35, y1 - 0.08, x1, y1).cu(x1 - 0.25, y1 + 0.16, x0 + 0.35, y0 - 0.1, x0, y0).z(), "#37474F") for x0, y0, x1, y1 in ((-0.92, 0.08, -0.05, -0.62), (-0.5, 0.1, 0.45, -0.5), (0.0, 0.05, 0.8, -0.25))],
    stroke(Pth().m(-1.05, 0.3).cu(-0.4, 0.3, 0.3, 0.05, 1.05, 0.13), "c2", 0.09), fill(Pth().m(0.72, 0.08).l(1.08, 0.08).q(1.28, 0.2, 1.22, 0.33).l(0.75, 0.27).z(), "c2-15", sh=True)], eyes=0)

shape("target", [
    [line(s * 0.4, 0.5, s * 0.62, 1.12, "#A1662F", 0.12) for s in (-1, 1)], [circ(0, -0.08, r, c, sh=(i == 0)) for i, (r, c) in enumerate(((0.95, "c0"), (0.76, "c1"), (0.57, "c0"), (0.38, "c1"), (0.19, "c0")))],
    line(0.0, -0.08, 0.72, -0.72, "#8D5A2B", 0.07), fill(P((0.66, -0.7), (0.72, -1.0), (1.0, -1.18), (0.98, -0.9)), "#29B6F6"), fill(P((0.7, -0.66), (1.0, -0.66), (1.2, -0.92), (0.94, -0.92)), "#0288D1")], eyes=0)

shape("rollerskate", [
    fill(Pth().m(-0.75, 0.3).l(-0.78, -0.95).q(-0.45, -1.08, -0.05, -0.95).l(-0.02, -0.42).cu(0.15, -0.2, 0.55, -0.22, 0.82, -0.05).q(1.0, 0.08, 0.98, 0.3).z(), "c0", sh=True), box(-0.84, -1.05, 0.84, 0.22, 0.09, "c1", sh=True),
    [line(-0.22, -0.7 + 0.18 * i, 0.02 + 0.03 * i, -0.74 + 0.18 * i, "w", 0.06) for i in range(3)], line(0.05, -0.24, 0.2, -0.02, "w", 0.06), fill(star(-0.45, -0.25, 0.22, 0.1), "#FFEB3B"),
    box(-0.86, 0.26, 1.9, 0.15, 0.05, "w"), box(-0.68, 0.4, 0.3, 0.2, 0.04, MET), box(0.5, 0.4, 0.3, 0.2, 0.04, MET), circ(1.04, 0.42, 0.13, "#FF7043", sh=True),
    [wheel(x, 0.75, 0.24, "#FFEB3B", "#FF7043") for x in (-0.72, -0.28, 0.4, 0.84)]], eyes=0)

shape("bike", [
    spoked(-0.68, 0.38, 0.48), spoked(0.7, 0.38, 0.48),
    [stroke(p, "c0", 0.1) for p in (Pth().m(-0.68, 0.38).l(-0.05, 0.4).l(0.44, -0.3).l(-0.27, -0.27).l(-0.05, 0.4), Pth().m(-0.68, 0.38).l(-0.27, -0.27), Pth().m(0.7, 0.38).l(0.38, -0.5))],
    line(-0.27, -0.27, -0.34, -0.5, MET, 0.07), fill(Pth().m(-0.62, -0.6).l(-0.08, -0.55).q(-0.1, -0.44, -0.3, -0.45).q(-0.55, -0.42, -0.62, -0.6).z(), "#FF7043", sh=True),
    stroke(Pth().m(0.38, -0.52).l(0.62, -0.56).cu(0.9, -0.55, 0.88, -0.22, 0.62, -0.25), "#FF7043", 0.09),
    stroke(ell(-0.05, 0.4, 0.17, 0.17), "#FFD54F", 0.06), line(-0.05, 0.4, 0.1, 0.62, MET, 0.06), line(0.0, 0.64, 0.2, 0.62, RIM, 0.08), line(-0.05, 0.57, -0.68, 0.45, "#FFD54F", 0.03), line(0.08, -0.17, 0.2, -0.17, "w", 0.05)], eyes=0)

shape("puck", [
    stroke(Pth().m(0.95, -1.1).l(0.2, 0.62).q(0.12, 0.78, -0.1, 0.78).l(-0.85, 0.78), "#D7A86E", 0.17), stroke(Pth().m(-0.25, 0.78).l(-0.85, 0.78), "#ECEFF1", 0.19), line(0.95, -1.1, 0.82, -0.8, "#E53935", 0.19),
    fill(Pth().m(-1.0, -0.2).l(-1.0, 0.25).cu(-0.95, 0.7, 0.55, 0.7, 0.6, 0.25).l(0.6, -0.2).z(), "c1-22", sh=True), fill(ell(-0.2, -0.2, 0.8, 0.32), "c1", sh=True), stroke(ell(-0.2, -0.2, 0.56, 0.2), "c1+35", 0.045)], [mouth(-0.2, 0.34, 0.24, 0.06, 0.045)], face=(-0.2, 0.28, 0.9))

shape("medal", [
    fill(P((-0.75, -1.15), (-0.3, -1.15), (0.2, -0.2), (-0.15, -0.05)), "c2", sh=True), fill(P((0.75, -1.15), (0.3, -1.15), (-0.2, -0.2), (0.15, -0.05)), "c2+15", sh=True), [stroke(Pth().m(s * 0.52, -1.12).l(s * 0.02, -0.15), "w", 0.07) for s in (-1, 1)],
    stroke(ell(0, -0.2, 0.13, 0.13), "c0-10", 0.07), circ(0, 0.42, 0.7, "c0-22", sh=True), circ(0, 0.42, 0.57, "c0+15", sh=True), [circ(math.cos(i * math.pi / 8) * 0.635, 0.42 + math.sin(i * math.pi / 8) * 0.635, 0.035, "w") for i in range(16)]], ball_face(0.42, 0.7), face=(0, 0.42, 0.7))

shape("kayak", [
    circ(-0.02, -0.62, 0.23, "#FFCC99", sh=True), fill(Pth().m(-0.27, -0.64).cu(-0.27, -0.98, 0.23, -0.98, 0.23, -0.64).z(), "#FFEB3B", sh=True), fill(Pth().m(-0.32, 0.2).cu(-0.38, -0.25, -0.25, -0.4, 0, -0.4).cu(0.25, -0.4, 0.34, -0.25, 0.28, 0.2).z(), "c2", sh=True), circ(0.05, -0.6, 0.03, "k"), circ(0.15, -0.6, 0.03, "k"), mouth(0.1, -0.52, 0.09, 0.02, 0.025),
    line(-0.85, -0.52, 0.85, 0.28, "#ECEFF1", 0.07), fill(ell(-0.95, -0.57, 0.24, 0.12, 25), "#FFEB3B", sh=True), circ(-0.22, -0.2, 0.08, "#FFCC99"), circ(0.28, 0.02, 0.08, "#FFCC99"),
    fill(Pth().m(-1.2, 0.05).cu(-0.8, 0.2, 0.8, 0.2, 1.2, 0.05).cu(0.95, 0.62, 0.5, 0.66, 0, 0.66).cu(-0.5, 0.66, -0.95, 0.62, -1.2, 0.05).z(), "c0", sh=True), stroke(Pth().m(-1.05, 0.25).cu(-0.6, 0.42, 0.6, 0.42, 1.05, 0.25), "w", 0.07), fill(ell(0.98, 0.36, 0.24, 0.12, 25), "#FFEB3B", sh=True),
    stroke(Pth().m(-1.15, 0.72).q(-0.95, 0.58, -0.75, 0.72).q(-0.55, 0.86, -0.35, 0.72).q(-0.15, 0.58, 0.05, 0.72).q(0.25, 0.86, 0.45, 0.72).q(0.65, 0.58, 0.85, 0.72).q(1.0, 0.82, 1.15, 0.72), "#4FC3F7", 0.1)], eyes=0)

shape("trophy", [
    [stroke(Pth().m(s * 0.55, -0.62).cu(s * 1.15, -0.72, s * 1.1, 0.0, s * 0.42, 0.1), "c0-12", 0.12) for s in (-1, 1)], box(-0.1, 0.3, 0.2, 0.42, 0.04, "c0-15"), fill(ell(0, 0.42, 0.2, 0.09), "c0", sh=True),
    fill(Pth().m(-0.65, -0.8).l(0.65, -0.8).cu(0.65, -0.1, 0.45, 0.35, 0, 0.38).cu(-0.45, 0.35, -0.65, -0.1, -0.65, -0.8).z(), "c0", sh=True), fill(ell(0, -0.8, 0.68, 0.13), "c0-25"), stroke(ell(0, -0.8, 0.68, 0.13), "c1", 0.05),
    fill(P((-0.32, 0.66), (0.32, 0.66), (0.42, 0.82), (-0.42, 0.82)), "c0-8", sh=True), box(-0.52, 0.8, 1.04, 0.34, 0.06, "#8D5A2B", sh=True), box(-0.26, 0.88, 0.52, 0.17, 0.03, "c1"), topper(0, -0.84, 0.75)], ball_face(-0.28, 0.75), face=(0, -0.28, 0.75))

shape("torch", [
    fill(Pth().m(0, -1.2).cu(0.12, -0.85, 0.62, -0.65, 0.5, -0.2).cu(0.45, 0.02, 0.25, 0.1, 0, 0.1).cu(-0.25, 0.1, -0.5, 0.0, -0.5, -0.28).cu(-0.5, -0.55, -0.3, -0.6, -0.28, -0.85).cu(-0.12, -0.78, 0.0, -0.95, 0, -1.2).z(), "#FF5722", sh=True),
    fill(Pth().m(0.02, -0.82).cu(0.1, -0.6, 0.36, -0.45, 0.3, -0.15).cu(0.25, 0.05, -0.25, 0.08, -0.3, -0.18).cu(-0.3, -0.4, -0.05, -0.5, 0.02, -0.82).z(), "#FFEB3B"),
    fill(P((-0.4, 0.2), (0.4, 0.2), (0.14, 1.15), (-0.14, 1.15)), "c0", sh=True), [line(x, 0.32, x * 0.4, 1.05, "c0-28", 0.04) for x in (-0.2, 0, 0.2)], box(-0.52, 0.02, 1.04, 0.24, 0.1, "c0-10", sh=True), line(-0.42, 0.1, 0.42, 0.1, "c0+40", 0.05)], [smile(0, -0.22, 0.7)], face=(0, -0.2, 0.7))

def _crowd():
    cs = ("#FF5252", "#FFEB3B", "#29B6F6", "w", "#FF80AB")
    return [circ(math.cos(math.radians(a)) * rx, 0.05 + math.sin(math.radians(a)) * ry, 0.05, cs[(a // 12 + j) % 5]) for j, (rx, ry) in enumerate(((0.99, 0.55), (0.84, 0.44))) for a in range(0, 360, 12)]
shape("stadium", [
    [[line(s * 0.85, -0.3, s * 0.92, -1.0, MET, 0.07), box(s * 0.92 - 0.2, -1.15, 0.4, 0.22, 0.05, "#546E7A"), [circ(s * 0.92 - 0.1 + 0.2 * i, -1.04, 0.075, "#FFF59D") for i in (0, 1)]] for s in (-1, 1)],
    fill(Pth().m(-1.15, 0.05).l(-1.02, 0.55).cu(-0.8, 1.0, 0.8, 1.0, 1.02, 0.55).l(1.15, 0.05).z(), "#B0BEC5", sh=True), [line(x, 0.62 + 0.18 * (1 - x * x), x * 0.95, 0.78 + 0.14 * (1 - x * x), "#546E7A", 0.09) for x in (-0.7, -0.42, -0.14, 0.14, 0.42, 0.7)],
    fill(ell(0, 0.05, 1.15, 0.65), "#CFD8DC", sh=True), fill(ell(0, 0.05, 1.07, 0.59), "#5C6BC0"), _crowd(), fill(ell(0, 0.05, 0.74, 0.37), "c0", sh=True),
    [fill(P((-0.48 + 0.32 * i, -0.15), (-0.32 + 0.32 * i, -0.15), (-0.32 + 0.32 * i, 0.25), (-0.48 + 0.32 * i, 0.25)), "c0+14") for i in range(3)], stroke(P((-0.5, -0.15), (0.5, -0.15), (0.5, 0.25), (-0.5, 0.25)), "w", 0.035), line(0, -0.15, 0, 0.25, "w", 0.035), stroke(ell(0, 0.05, 0.13, 0.09), "w", 0.03)], eyes=0)
