from helpers import *
belly = band   # mas abajo este modulo define su propio band
two = lambda f: [f(-1), f(1)]

# ------------------------------------------------------------ mariposa / polilla / luciernaga alada
up = smooth([(0.12, -0.2), (0.5, -0.95), (1.15, -1.05), (1.45, -0.6), (1.3, -0.05), (0.7, 0.12)])
lo = smooth([(0.12, 0.05), (0.95, 0.02), (1.3, 0.45), (1.05, 0.95), (0.5, 0.88), (0.15, 0.45)])
mup = smooth([(0.12, -0.15), (0.5, -0.7), (1.05, -0.78), (1.3, -0.45), (1.1, -0.05), (0.6, 0.1)])
mlo = smooth([(0.12, 0.05), (0.8, 0.05), (1.05, 0.4), (0.85, 0.8), (0.45, 0.75), (0.15, 0.4)])
shape("butterfly", [
    # alas (detras)
    [fill(up.tf(sx=s, sy=1), "c0", sh=True, none=("x_moth", "x_glass")) for s in (1, -1)],
    [fill(lo.tf(sx=s, sy=1), "c0-12", sh=True, none=("x_moth", "x_glass")) for s in (1, -1)],
    [fill(up.tf(sx=s, sy=1), "c0", a=0.55, need=("x_glass",)) for s in (1, -1)],
    [fill(lo.tf(sx=s, sy=1), "c0", a=0.45, need=("x_glass",)) for s in (1, -1)],
    [fill(mup.tf(sx=s, sy=1), "c0", sh=True, need=("x_moth",)) for s in (1, -1)],
    [fill(mlo.tf(sx=s, sy=1), "c0-15", sh=True, need=("x_moth",)) for s in (1, -1)],
    [stroke(up.tf(sx=s, sy=1), "c0-40", 0.05, none=("x_moth",)) for s in (1, -1)],
    [stroke(lo.tf(sx=s, sy=1), "c0-40", 0.05, none=("x_moth",)) for s in (1, -1)],
    [stroke(mup.tf(sx=s, sy=1), "c0-40", 0.04, need=("x_moth",)) for s in (1, -1)],
    [stroke(mlo.tf(sx=s, sy=1), "c0-40", 0.04, need=("x_moth",)) for s in (1, -1)],
    # dibujo de las alas
    [circ(s * 0.95, -0.55, 0.2, "c1", none=("x_moth", "x_monarch")) for s in (1, -1)],
    [circ(s * 0.85, 0.45, 0.15, "c1", none=("x_moth", "x_monarch")) for s in (1, -1)],
    [circ(s * 1.18, -0.2, 0.08, "c1", none=("x_moth", "x_monarch")) for s in (1, -1)],
    [stroke(Pth().m(s * 0.2, -0.1).cu(s * 0.5, -0.3, s * 0.9, -0.5, s * 1.3, -0.5), "k", 0.035, a=0.7, need=("x_monarch",)) for s in (1, -1)],
    [stroke(Pth().m(s * 0.2, 0.0).cu(s * 0.6, -0.1, s * 1.0, -0.2, s * 1.4, -0.2), "k", 0.035, a=0.7, need=("x_monarch",)) for s in (1, -1)],
    [stroke(Pth().m(s * 0.2, 0.15).cu(s * 0.5, 0.4, s * 0.8, 0.6, s * 0.95, 0.85), "k", 0.035, a=0.7, need=("x_monarch",)) for s in (1, -1)],
    [circ(s * (0.85 + 0.18 * i), -0.95 + 0.1 * abs(i), 0.05, "w", need=("x_monarch",)) for s in (1, -1) for i in range(0, 2)],
    [stroke(Pth().m(s * 0.2, -0.1).l(s * 1.2, -0.7), "c1", 0.03, a=0.8, need=("x_glass",)) for s in (1, -1)],
    [stroke(Pth().m(s * 0.2, 0.05).l(s * 1.1, 0.5), "c1", 0.03, a=0.8, need=("x_glass",)) for s in (1, -1)],
    [circ(s * 0.9, -0.55, 0.16, "c1", a=0.6, need=("x_moth",)) for s in (1, -1)],
    # cuerpo
    fill(ell(0, 0.15, 0.2, 0.6), "c0-45", sh=True),
    fill(ell(0, -0.52, 0.3, 0.28), "c0-30", sh=True),
    # antenas
    [stroke(Pth().m(s * 0.1, -0.75).cu(s * 0.2, -1.05, s * 0.45, -1.25, s * 0.6, -1.2), "c0-50", 0.045) for s in (1, -1)],
    [circ(s * 0.6, -1.2, 0.07, "c1") for s in (1, -1)],
    [stroke(Pth().m(s * 0.1, -0.75).cu(s * 0.22, -1.0, s * 0.35, -1.12, s * 0.5, -1.1), "c0-50", 0.05, need=("x_moth",)) for s in (1,)],
    smile(0, -0.52, 0.72),
    cheeks(0, -0.52, 0.72, 0.62),
], topper(0, -0.8, 0.55), face=(0, -0.52, 0.72), eyes=2)

# ------------------------------------------------------------ libelula
dw = lambda y, rot, len_, sg: ell(sg * (0.12 + len_), y, len_, 0.16, sg * rot)
shape("dragonfly", [
    [fill(dw(-0.35, -10, 0.82, s), "c1", a=0.6) for s in (1, -1)],
    [fill(dw(0.0, 6, 0.72, s), "c1", a=0.6) for s in (1, -1)],
    [stroke(dw(-0.35, -10, 0.82, s), "c0", 0.035, a=0.8) for s in (1, -1)],
    [stroke(dw(0.0, 6, 0.72, s), "c0", 0.035, a=0.8) for s in (1, -1)],
    fill(ell(0, 0.28, 0.17, 0.95), "c0", sh=True),
    [fill(ell(0, 0.0 + 0.4 * i, 0.19, 0.06), "c2", a=0.9) for i in range(0, 3)],
    fill(ell(0, -0.65, 0.32, 0.3), "c0+10", sh=True),
    [circ(s * 0.27, -0.7, 0.19, "c2", sh=True) for s in (1, -1)],
    [circ(s * 0.3, -0.7, 0.08, "k") for s in (1, -1)], [circ(s * 0.27, -0.73, 0.03, "w") for s in (1, -1)],
    smile(0, -0.58, 0.6),
], topper(0, -0.9, 0.5), face=(0, -0.66, 0.5), eyes=0)

# ------------------------------------------------------------ abeja / avispa
def band(cx, cy, r, y1, y2):
    import math
    def xs(y): return math.sqrt(max(r * r - (y - cy) ** 2, 0))
    a, b = xs(y1), xs(y2)
    return Pth().m(cx - a, y1).l(cx + a, y1).l(cx + b, y2).l(cx - b, y2).z()
shape("bee", [
    [fill(ell(s * 0.55, -0.75, 0.5, 0.3, s * -35), "w", a=0.7) for s in (1, -1)],
    [stroke(ell(s * 0.55, -0.75, 0.5, 0.3, s * -35), "c1", 0.04, a=0.9) for s in (1, -1)],
    [stroke(Pth().m(s * 0.2, -0.75).cu(s * 0.3, -1.15, s * 0.5, -1.3, s * 0.65, -1.2), "k", 0.05) for s in (1, -1)],
    [circ(s * 0.65, -1.2, 0.08, "k") for s in (1, -1)],
    circ(0, 0.12, 0.82, "c0", sh=True),
    fill(band(0, 0.12, 0.82, -0.42, -0.1), "c2", a=0.95),
    fill(band(0, 0.12, 0.82, 0.38, 0.7), "c2", a=0.95),
    fill(Pth().m(-0.14, 0.9).l(0.14, 0.9).l(0, 1.18).z(), "k", need=("x_wasp",)),
    smile(0, 0.05, 0.9),
    cheeks(0, 0.05, 0.9),
], topper(0, -0.78, 0.9), face=(0, 0.05, 0.9), eyes=2)

# ------------------------------------------------------------ escarabajo / mariquita / luciernaga
shape("beetle", [
    [stroke(Pth().m(s * 0.65, 0.05 + 0.25 * i).l(s * 1.1, -0.05 + 0.45 * i), "c0+22", 0.07) for s in (1, -1) for i in range(3)],
    [stroke(Pth().m(s * 0.15, -0.9).cu(s * 0.2, -1.15, s * 0.4, -1.25, s * 0.55, -1.2), "c0+25", 0.05) for s in (1, -1)],
    # cuerno de escarabajo rinoceronte
    fill(Pth().m(-0.12, -0.9).cu(-0.1, -1.3, 0.05, -1.5, 0.35, -1.45).cu(0.15, -1.3, 0.12, -1.1, 0.12, -0.9).z(), "c2", sh=True, need=("x_horn",)),
    fill(ell(0, 0.28, 0.88, 0.88), "c0", sh=True),
    stroke(Pth().m(0, -0.55).l(0, 1.15), "k", 0.035, a=0.7, none=("x_firefly",)),
    [circ(s * 0.42, 0.15 + dy, 0.17, "c2", need=("x_spots",)) for s in (1, -1) for dy in (0.0, 0.5)],
    [circ(0, 0.35, 0.14, "c2", need=("x_spots",))],
    [fill(ell(s * 0.95, 0.15, 0.5, 0.22, s * -25), "w", a=0.55, need=("x_firefly",)) for s in (1, -1)],
    fill(ell(0, 0.82, 0.55, 0.38), "c1", sh=True, need=("x_firefly",)),
    circ(0, 0.82, 0.3, "#FFF59D", a=0.8, need=("x_firefly",)),
    fill(ell(0, -0.62, 0.52, 0.4), "c0-30", sh=True),
    smile(0, -0.62, 0.8),
    cheeks(0, -0.62, 0.8, 0.62),
], topper(0, -0.98, 0.55), face=(0, -0.62, 0.8), eyes=2)

# ------------------------------------------------------------ hormiga
shape("ant", [
    [stroke(Pth().m(s * 0.2, 0.05 + 0.18 * i).cu(s * 0.7, 0.0 + 0.25 * i, s * 0.95, 0.2 + 0.35 * i, s * 1.05, 0.5 + 0.35 * i), "c0+25", 0.08) for s in (1, -1) for i in range(3)],
    [stroke(Pth().m(s * 0.15, -0.95).cu(s * 0.25, -1.2, s * 0.5, -1.3, s * 0.7, -1.2), "c0+25", 0.05) for s in (1, -1)],
    fill(ell(0, 0.72, 0.45, 0.55), "c0", sh=True),
    fill(ell(0, 0.0, 0.32, 0.3), "c0-10", sh=True),
    fill(ell(0, -0.66, 0.46, 0.4), "c0+5", sh=True),
    smile(0, -0.66, 0.85),
    cheeks(0, -0.66, 0.85, 0.6),
], topper(0, -1.02, 0.55), face=(0, -0.66, 0.85), eyes=2)

# ------------------------------------------------------------ arana
shape("spider", [
    [stroke(Pth().m(s * 0.4, 0.05 + 0.15 * i).cu(s * 0.9, -0.5 + 0.2 * i, s * 1.3, -0.3 + 0.25 * i, s * 1.35, 0.35 + 0.28 * i), "c0+25", 0.08) for s in (1, -1) for i in range(4)],
    circ(0, 0.2, 0.66, "c0", sh=True),
    circ(0, -0.46, 0.42, "c0+8", sh=True),
    [circ(s * 0.2, 0.2 + dy, 0.12, "c2", a=0.8) for s in (1, -1) for dy in (0.15, 0.4)],
    smile(0, -0.46, 0.78),
    cheeks(0, -0.46, 0.78, 0.6),
], topper(0, -0.86, 0.55), face=(0, -0.46, 0.78), eyes=2)

# ------------------------------------------------------------ escorpion
def pincer(s):
    a = tube([(0.35, 0.4, 0.11), (0.82, 0.42, 0.1), (1.08, 0.15, 0.09), (1.05, -0.08, 0.1)])
    c = [fill(Pth().m(0.88, -0.05).cu(0.68, -0.35, 0.78, -0.72, 1.06, -0.88).cu(0.96, -0.66, 0.98, -0.52, 1.06, -0.4).cu(1.12, -0.55, 1.22, -0.68, 1.36, -0.72).cu(1.46, -0.4, 1.36, -0.08, 1.12, 0.04).z(), "c0", sh=True)]
    return [fill(a if s > 0 else a.mx(), "c0-10", sh=True), put(c, 0, 0, 1, s)]
TAIL = [(0.2, -0.2, 0.2), (0.42, -0.42, 0.19), (0.52, -0.69, 0.175), (0.44, -0.95, 0.165), (0.22, -1.12, 0.16), (-0.06, -1.14, 0.17)]
shape("scorpion", [
    [stroke(Pth().m(s * 0.4, 0.5 + 0.12 * i).cu(s * 0.75, 0.42 + 0.16 * i, s * 0.95, 0.6 + 0.14 * i, s * (1.12 - 0.12 * i), 0.92 + 0.1 * i), "c0-22", 0.085) for s in (1, -1) for i in range(3)],
    # cola articulada que se arquea sobre la cabeza, con aguijon
    [C(x, y, r, "c0-14" if i % 2 else "c0-4") for i, (x, y, r) in enumerate(TAIL)], fill(Pth().m(-0.08, -1.31).cu(-0.32, -1.3, -0.44, -1.08, -0.36, -0.76).cu(-0.3, -0.92, -0.2, -0.98, -0.04, -0.98).z(), "c0-35", sh=True),
    pincer(1), pincer(-1),
    fill(uni(ell(0, 0.62, 0.52, 0.45), ell(0, 0.22, 0.62, 0.52)), "c0", sh=True), fill(ell(0, 0.8, 0.34, 0.2), "c1", a=0.7), [stroke(Pth().m(-0.24 + 0.02 * i, 0.75 + 0.1 * i).q(0, 0.8 + 0.1 * i, 0.24 - 0.02 * i, 0.75 + 0.1 * i), "c0-25", 0.035, a=0.7) for i in range(2)],
    smile(0, 0.18, 0.9), cheeks(0, 0.18, 0.9, 0.52),
], topper(0, -0.24, 0.6), face=(0, 0.18, 0.9), eyes=2)

# ------------------------------------------------------------ saltamontes / grillo
def bent(col, sw, *p): return [stroke(Pth().m(*p[0]).l(*p[1]).l(*p[2]).l(*p[3]), col, sw)]
HP = [(-1.25, 0.42, 0.05), (-0.85, 0.36, 0.17), (-0.35, 0.28, 0.26), (0.15, 0.2, 0.29), (0.5, 0.1, 0.27)]
shape("hopper", [
    # patas del lado lejano
    fill(tube([(-0.1, 0.35, 0.1), (-0.4, -0.05, 0.12), (-0.62, -0.42, 0.06)]), "c0-32", sh=True), bent("c0-32", 0.07, (-0.62, -0.42), (-0.82, 0.3), (-0.95, 0.85), (-0.78, 0.9)),
    [bent("c0-32", 0.07, (x, 0.35), (x + 0.16, 0.6), (x + 0.1, 0.86), (x + 0.24, 0.9)) for x in (0.12, 0.46)],
    [stroke(Pth().m(0.62 + 0.12 * d, -0.45).cu(0.62 + 0.2 * d, -0.95, 0.6 + 0.45 * d, -1.2, 0.5 + 0.85 * d, -1.25), "c0-20", 0.045) for d in (-0.3, 0.8)],
    fill(tube(HP), "c0", sh=True), fill(belly(HP, 0.15, 0.95, 0.24), "c1", a=0.9), [stroke(Pth().m(x, 0.34 + d).q(x + 0.05, 0.42 + d, x + 0.02, 0.5 + d), "c0-22", 0.03, a=0.7) for x, d in ((-0.7, 0.03), (-0.5, 0.02), (-0.3, 0.0), (-0.1, -0.02))],
    # ala plegada
    fill(Pth().m(0.3, -0.06).cu(-0.1, -0.16, -0.8, -0.02, -1.38, 0.3).cu(-0.9, 0.38, -0.1, 0.4, 0.3, 0.2).z(), "c0+24", sh=True), [stroke(Pth().m(0.2, 0.02 + 0.07 * i).cu(-0.2, -0.02 + 0.08 * i, -0.7, 0.08 + 0.06 * i, -1.15, 0.26 + 0.01 * i), "c0-12", 0.025, a=0.6) for i in range(3)],
    # patas cercanas: la trasera, grande y plegada en V
    [bent("c0-14", 0.08, (x, 0.38), (x + 0.16, 0.64), (x + 0.08, 0.92), (x + 0.24, 0.96)) for x in (0.0, 0.34)],
    bent("c0-14", 0.085, (-0.78, -0.48), (-0.95, 0.3), (-1.08, 0.9), (-0.88, 0.96)), fill(tube([(-0.12, 0.38, 0.11), (-0.42, 0.02, 0.16), (-0.66, -0.3, 0.1), (-0.8, -0.5, 0.06)]), "c0-6", sh=True), [stroke(Pth().m(-0.34 - 0.12 * i, 0.04 - 0.15 * i).l(-0.46 - 0.1 * i, 0.08 - 0.15 * i), "c0-28", 0.03, a=0.7) for i in range(3)],
    fill(ell(0.62, -0.08, 0.46, 0.43), "c0+6", sh=True), smile(0.62, -0.06, 0.8), cheeks(0.62, -0.06, 0.8, 0.42),
], topper(0.62, -0.46, 0.5), face=(0.62, -0.06, 0.8), eyes=2)

# ------------------------------------------------------------ mantis
def foreleg(s):
    """pata prensora plegada en actitud de rezo"""
    return put([fill(tube([(0.2, 0.0, 0.1), (0.55, 0.08, 0.11), (0.82, -0.2, 0.1)]), "c0-14", sh=True), [fill(P((0.6 - 0.1 * i, -0.32 - 0.12 * i), (0.5 - 0.1 * i, -0.22 - 0.1 * i), (0.52 - 0.1 * i, -0.36 - 0.1 * i)), "c2") for i in ()], fill(tube([(0.82, -0.2, 0.095), (0.72, -0.5, 0.075), (0.5, -0.62, 0.05), (0.32, -0.5, 0.015)]), "c0+8", sh=True)], 0, 0.28, 1, s)
shape("mantis", [
    [bent("c0-28", 0.075, (s * 0.15, 0.45 + 0.15 * i), (s * (0.72 - 0.1 * i), 0.4 + 0.22 * i), (s * (0.82 - 0.14 * i), 1.1), (s * (0.95 - 0.14 * i), 1.12)) for s in (1, -1) for i in range(2)],
    two(lambda s: fill(ell(s * 0.2, 0.75, 0.2, 0.52, s * -12), "c0-14", sh=True)), fill(uni(ell(0, 0.72, 0.27, 0.5), tube([(0, -0.35, 0.13), (0, 0.0, 0.17), (0, 0.4, 0.22)])), "c0", sh=True), fill(ell(0, 0.72, 0.16, 0.38), "c1", a=0.85), [stroke(Pth().m(-0.13, y).q(0, y + 0.05, 0.13, y), "c0-15", 0.03, a=0.7) for y in (0.55, 0.7, 0.85)],
    foreleg(1), foreleg(-1),
    two(lambda s: stroke(Pth().m(s * 0.12, -0.95).cu(s * 0.2, -1.2, s * 0.42, -1.35, s * 0.66, -1.28), "c0-15", 0.045)),
    fill(smooth([(-0.62, -0.88), (-0.3, -1.04), (0.3, -1.04), (0.62, -0.88), (0.5, -0.52), (0.16, -0.24), (-0.16, -0.24), (-0.5, -0.52)]), "c0+6", sh=True), two(lambda s: [C(s * 0.44, -0.76, 0.24, "c0+30"), circ(s * 0.4, -0.74, 0.125, "k"), circ(s * 0.4 - 0.04, -0.785, 0.045, "w")]), smile(0, -0.54, 0.7),
], topper(0, -1.0, 0.5), face=(0, -0.62, 0.62), eyes=0)

# ------------------------------------------------------------ oruga / ciempies / serpiente
def seg_centers(n, x0, x1, amp):
    import math
    return [(x0 + (x1 - x0) * i / (n - 1), 0.35 + amp * math.sin(i * 1.2)) for i in range(n)]
oru = seg_centers(5, -0.95, 0.65, 0.12)
cen = seg_centers(8, -1.1, 0.7, 0.08)
shape("worm", [
    # --- oruga
    [circ(x, y, 0.3 - 0.01 * i, "c0" if i % 2 == 0 else "c1", sh=True, none=("x_centipede", "x_snake")) for i, (x, y) in enumerate(oru)],
    [line(x, y + 0.25, x - 0.02, y + 0.42, "k", 0.07, none=("x_centipede", "x_snake")) for x, y in oru[:-1]],
    # --- ciempies
    [line(x, y + 0.2, x - 0.05, y + 0.5, "k", 0.06, need=("x_centipede",)) for x, y in cen[:-1]],
    [circ(x, y, 0.27, "c0" if i % 2 == 0 else "c1", sh=True, need=("x_centipede",)) for i, (x, y) in enumerate(cen)],
    # --- serpiente
    stroke(Pth().m(-1.15, 0.8).cu(-0.6, 0.95, -0.5, 0.35, 0.0, 0.5).cu(0.4, 0.62, 0.45, 0.1, 0.6, 0.05), "c0", 0.42, need=("x_snake",)),
    stroke(Pth().m(-1.15, 0.8).cu(-0.6, 0.95, -0.5, 0.35, 0.0, 0.5).cu(0.4, 0.62, 0.45, 0.1, 0.6, 0.05), "c1", 0.16, a=0.8, need=("x_snake",)),
    fill(ell(0.75, 0.02, 0.4, 0.34), "c0+5", sh=True, need=("x_snake",)),
    stroke(Pth().m(1.1, 0.02).l(1.3, 0.02).l(1.4, -0.08), "#E53935", 0.05, need=("x_snake",)),
    stroke(Pth().m(1.3, 0.02).l(1.4, 0.12), "#E53935", 0.05, need=("x_snake",)),
    fill(P((-1.25, 0.7), (-1.5, 0.95), (-1.1, 0.95)), "c2", need=("x_snake", "x_rattle")),
    # --- cabeza oruga / ciempies
    fill(ell(0.75, 0.05, 0.4, 0.38).tf(0, 0), "c0+8", sh=True, none=("x_snake",)),
    [stroke(Pth().m(0.8, -0.28).cu(0.85, -0.65, 1.05, -0.75, 1.2, -0.72), "k", 0.04, none=("x_snake",))],
    [stroke(Pth().m(0.65, -0.28).cu(0.6, -0.65, 0.5, -0.75, 0.38, -0.72), "k", 0.04, none=("x_snake",))],
    [circ(1.2, -0.72, 0.06, "c2", none=("x_snake",)), circ(0.38, -0.72, 0.06, "c2", none=("x_snake",))],
    smile(0.72, 0.05, 0.75),
    cheeks(0.72, 0.05, 0.75, 0.6),
], topper(0.75, -0.3, 0.55), face=(0.72, 0.05, 0.75), eyes=2)
