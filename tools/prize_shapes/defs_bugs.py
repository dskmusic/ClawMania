from helpers import *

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
claw = lambda s: [
    stroke(Pth().m(s * 0.35, -0.35).cu(s * 0.7, -0.6, s * 0.95, -0.55, s * 1.05, -0.75), "c0-20", 0.14),
    fill(Pth().m(s * 1.05, -0.75).cu(s * 1.45, -0.7, s * 1.5, -1.05, s * 1.2, -1.2).cu(s * 1.1, -1.0, s * 0.95, -0.95, s * 0.8, -0.95).z(), "c0-5", sh=True),
    stroke(Pth().m(s * 1.1, -0.85).l(s * 1.3, -0.98), "c0-50", 0.03),
]
shape("scorpion", [
    claw(1), claw(-1),
    [stroke(Pth().m(s * 0.55, 0.1 + 0.2 * i).l(s * 0.95, 0.2 + 0.28 * i), "c0+20", 0.07) for s in (1, -1) for i in range(3)],
    # cola curvada con aguijon
    stroke(Pth().m(0.05, 0.95).cu(0.55, 1.2, 0.95, 0.75, 0.85, 0.1), "c0-10", 0.24),
    stroke(Pth().m(0.85, 0.1).cu(0.78, -0.5, 0.5, -0.65, 0.2, -0.6), "c0-10", 0.2),
    fill(Pth().m(0.1, -0.5).l(0.3, -0.7).l(0.32, -0.45).z(), "c2"),
    fill(ell(0, 0.3, 0.6, 0.75), "c0", sh=True),
    [stroke(Pth().m(-0.5, 0.35 + 0.28 * i).q(0, 0.45 + 0.28 * i, 0.5, 0.35 + 0.28 * i), "c0-35", 0.04, a=0.7) for i in range(2)],
    smile(0, 0.1, 0.95),
    cheeks(0, 0.1, 0.95, 0.6),
], topper(0, -0.48, 0.7), face=(0, 0.1, 0.95), eyes=2)

# ------------------------------------------------------------ saltamontes / grillo
shape("hopper", [
    stroke(Pth().m(-0.45, 0.3).cu(-0.75, -0.35, -1.0, -0.3, -1.1, 0.2), "c0-30", 0.17),
    stroke(Pth().m(-1.1, 0.2).l(-1.2, 0.8), "c0-30", 0.1),
    [stroke(Pth().m(s, 0.4).l(s + 0.1, 0.85), "c0-30", 0.1) for s in (0.15, 0.45)],
    stroke(Pth().m(0.62, -0.28).cu(0.7, -0.8, 1.0, -1.1, 1.35, -1.1), "c0+25", 0.04),
    fill(ell(-0.2, 0.25, 0.95, 0.34, -6), "c0", sh=True),
    fill(ell(-0.3, 0.1, 0.8, 0.17, -8), "c1", a=0.85),
    fill(ell(-0.1, 0.45, 0.7, 0.14), "c1", a=0.6),
    fill(ell(0.62, 0.0, 0.38, 0.34), "c0+6", sh=True),
    smile(0.62, 0.0, 0.62),
], topper(0.62, -0.34, 0.5), face=(0.62, 0.0, 0.62), eyes=1)

# ------------------------------------------------------------ mantis
shape("mantis", [
    [stroke(Pth().m(s * 0.3, 0.7).l(s * 0.35, 1.2), "c0-30", 0.1) for s in (1, -1)],
    [stroke(Pth().m(s * 0.2, 0.0).cu(s * 0.9, -0.1, s * 0.95, -0.7, s * 0.5, -0.75), "c0-15", 0.12) for s in (1, -1)],
    fill(ell(0, 0.35, 0.34, 0.95), "c0", sh=True),
    fill(ell(0, 0.5, 0.2, 0.55), "c1", a=0.8),
    fill(P((-0.4, -0.45), (0.4, -0.45), (0, -1.0)), "c0+6", sh=True),
    [stroke(Pth().m(s * 0.12, -0.9).cu(s * 0.2, -1.15, s * 0.4, -1.25, s * 0.5, -1.2), "c0+25", 0.035) for s in (1, -1)],
    smile(0, -0.62, 0.62),
], topper(0, -0.98, 0.5), face=(0, -0.62, 0.62), eyes=2)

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
