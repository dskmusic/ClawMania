from helpers import *

FEET = [[stroke(Pth().m(s * 0.28, 0.9).l(s * 0.28, 1.1), "c2", 0.07), stroke(Pth().m(s * 0.28 - 0.14, 1.12).l(s * 0.28 + 0.14, 1.12), "c2", 0.07)] for s in (-1, 1)]
fan = []
import math
for a in range(-75, 76, 25):
    cx, cy = math.sin(math.radians(a)) * 1.1, 0.35 - math.cos(math.radians(a)) * 1.1
    fan.append(fill(ell(cx, cy, 0.24, 0.45, a), "c0+8", sh=True, need=("x_peacock",)))
    ex, ey = math.sin(math.radians(a)) * 1.3, 0.35 - math.cos(math.radians(a)) * 1.3
    fan.append(circ(ex, ey, 0.11, "c2", need=("x_peacock",)))
    fan.append(circ(ex, ey, 0.055, "c1", need=("x_peacock",)))
flame = lambda x, y, s, c: fill(Pth().m(x - 0.13 * s, y).cu(x - 0.2 * s, y - 0.25 * s, x - 0.02 * s, y - 0.35 * s, x, y - 0.6 * s).cu(x + 0.02 * s, y - 0.35 * s, x + 0.2 * s, y - 0.25 * s, x + 0.13 * s, y).z(), c, need=("x_phoenix",))

shape("bird", [
    fan,
    # alas grandes (fenix / murcielago)
    [fill(Pth().m(s * 0.55, 0.0).cu(s * 1.2, -0.85, s * 1.65, -0.9, s * 1.55, -0.2).cu(s * 1.45, 0.05, s * 1.35, 0.15, s * 1.3, 0.3).cu(s * 1.15, 0.2, s * 1.0, 0.3, s * 0.85, 0.4).cu(s * 0.8, 0.35, s * 0.7, 0.3, s * 0.6, 0.35).z(), "c2", sh=True, need=("x_phoenix",)) for s in (1, -1)],
    [fill(Pth().m(s * 0.55, 0.0).cu(s * 1.1, -0.55, s * 1.4, -0.55, s * 1.38, -0.15).cu(s * 1.2, -0.05, s * 1.0, 0.1, s * 0.7, 0.3).z(), "c1", need=("x_phoenix",)) for s in (1, -1)],
    S("x_bat", [[fill(Pth().m(s * 0.4, 0.25).cu(s * 0.5, -0.2, s * 0.72, -0.6, s * 1.0, -0.78).cu(s * 1.3, -0.7, s * 1.5, -0.3, s * 1.52, 0.25).q(s * 1.36, 0.08, s * 1.18, 0.32).q(s * 1.0, 0.18, s * 0.86, 0.46).q(s * 0.66, 0.36, s * 0.42, 0.62).z(), "c0-12", sh=True),
        [stroke(Pth().m(s * 1.0, -0.74).q(*q), "c1", 0.04, a=0.6) for q in ((s * 1.16, -0.2, s * 1.18, 0.24), (s * 0.92, -0.2, s * 0.86, 0.38))], stroke(Pth().m(s * 0.45, 0.1).cu(s * 0.55, -0.25, s * 0.75, -0.6, s * 1.0, -0.76).cu(s * 1.28, -0.68, s * 1.46, -0.3, s * 1.5, 0.18), "c0+22", 0.07), circ(s * 1.0, -0.8, 0.05, "c2"),
        F(Pth().m(s * 0.12, -0.55).cu(s * 0.2, -1.0, s * 0.45, -1.2, s * 0.62, -1.25).cu(s * 0.75, -0.9, s * 0.72, -0.55, s * 0.6, -0.25).z(), "c0"), fill(Pth().m(s * 0.3, -0.62).cu(s * 0.35, -0.88, s * 0.48, -1.02, s * 0.57, -1.06).cu(s * 0.64, -0.85, s * 0.6, -0.6, s * 0.52, -0.45).z(), "c1"), E(s * 0.24, 0.86, 0.14, 0.1, "c0-25")] for s in (-1, 1)],
        fill(fur(0, 0.14, 0.68, 26, 0.09), "c0", sh=True), fill(ell(0, 0.5, 0.36, 0.26), "c1", a=0.75)),
    # cola
    [fill(ell(s * 0.2, 1.08, 0.12, 0.38, s * 18), "c1", need=("x_parrot",)) for s in (-1, 0, 1)] if False else [],
    [fill(ell(0.3 * s, 1.1, 0.13, 0.42, -s * 14), "c1" if s else "c2", sh=True, need=("x_parrot",)) for s in (-1, 0, 1)],
    [fill(ell(s * 0.5, -0.8, 0.12, 0.5, s * 28), "c2", sh=True, need=("x_rooster",)) for s in (-1, 1)],
    [fill(ell(s * 0.72, -0.62, 0.1, 0.42, s * 45), "c0-15", sh=True, need=("x_rooster",)) for s in (-1, 1)],
    [FEET[0], FEET[1]] if False else [],
    [stroke(Pth().m(s * 0.28, 0.85).l(s * 0.28, 1.1), "c2", 0.075, none=("x_bat",)) for s in (-1, 1)],
    [stroke(Pth().m(s * 0.28 - 0.14, 1.12).l(s * 0.28 + 0.14, 1.12), "c2", 0.075, none=("x_bat", "x_penguin")) for s in (-1, 1)],
    [fill(ell(s * 0.3, 1.12, 0.22, 0.07), "c2", need=("x_penguin",)) for s in (-1, 1)],
    # cuerpo
    fill(ell(0, 0.12, 0.84, 0.82), "c0", sh=True, none=("x_penguin", "x_toucan", "x_bat")),
    fill(ell(0, 0.2, 0.8, 0.95), "c0", sh=True, need=("x_penguin",)),
    fill(ell(0, 0.2, 0.8, 0.9), "c0", sh=True, need=("x_toucan",)),
    fill(ell(0, 0.5, 0.52, 0.34), "c1", a=0.9, none=("x_penguin", "x_toucan", "x_bat")),
    fill(ell(0, 0.38, 0.58, 0.66), "c1", sh=True, need=("x_penguin",)),
    fill(ell(0, 0.0, 0.55, 0.78), "c1", sh=True, need=("x_toucan",)),
    # alas pequenas
    [fill(ell(s * 0.8, 0.25, 0.26, 0.5, s * 16), "c1" if False else "c0-20", sh=True, none=("x_parrot", "x_bat", "x_phoenix")) for s in (-1, 1)],
    [fill(ell(s * 0.8, 0.25, 0.26, 0.5, s * 16), "c1", sh=True, need=("x_parrot",)) for s in (-1, 1)],
    [fill(ell(s * 0.8, 0.25, 0.26, 0.5, s * 16), "c0-20", sh=True, need=("x_phoenix",)) for s in ()],
    # cresta
    [fill(Pth().m(-0.3, -0.62).cu(-0.45, -1.0, -0.15, -1.0, -0.12, -0.8).cu(-0.1, -1.18, 0.15, -1.18, 0.14, -0.8).cu(0.2, -1.05, 0.45, -1.0, 0.32, -0.6).z(), "#E53935", sh=True, need=("x_hen",))],
    [fill(Pth().m(-0.36, -0.58).cu(-0.58, -1.18, -0.2, -1.25, -0.14, -0.92).cu(-0.1, -1.4, 0.2, -1.4, 0.18, -0.92).cu(0.28, -1.25, 0.6, -1.15, 0.38, -0.58).z(), "#E53935", sh=True, need=("x_rooster",))],
    [stroke(Pth().m(s * 0.04, -0.75).cu(s * 0.1, -1.0, s * 0.3, -1.1, s * 0.34, -1.0), "c0-10", 0.05, need=("x_chick",)) for s in (-1, 0, 1)],
    [fill(ell(0.17 * s, -0.86 + 0.04 * abs(s), 0.09, 0.24, 28 * s), "c1" if s else "c0+15", sh=True, need=("x_parrot",)) for s in (-1, 1, 0)],
    [fill(ell(s * 0.35, -0.75, 0.1, 0.22, s * 20), "c2", need=("x_phoenix",)) for s in ()],
    flame(0, -0.65, 1.0, "c2"), flame(-0.3, -0.62, 0.75, "#FFB300"), flame(0.3, -0.62, 0.75, "#FFB300"),
    flame(0, 1.2, 0.9, "c2"),
    # picos
    fill(P((-0.15, 0.0), (0.15, 0.0), (0, 0.27)), "c2", none=("x_duck", "x_toucan", "x_bat", "x_parrot")),
    fill(rrect(-0.28, 0.0, 0.56, 0.2, 0.1), "c2", need=("x_duck",)),
    fill(Pth().m(-0.16, -0.02).cu(-0.2, 0.28, 0.2, 0.28, 0.16, -0.02).cu(0.1, -0.1, -0.1, -0.1, -0.16, -0.02).z(), "w", need=("x_parrot",)),
    fill(Pth().m(-0.38, -0.05).cu(-0.45, 0.45, 0.45, 0.45, 0.38, -0.05).cu(0.2, -0.15, -0.2, -0.15, -0.38, -0.05).z(), "c2", sh=True, need=("x_toucan",)),
    stroke(Pth().m(-0.38, 0.12).q(0, 0.3, 0.38, 0.12), "k", 0.03, a=0.5, need=("x_toucan",)),
    fill(ell(0, 0.34, 0.07, 0.13), "#E53935", need=("x_hen", "x_rooster")) if False else [],
    fill(ell(0, 0.3, 0.07, 0.14), "#E53935", one=("x_hen", "x_rooster")),
    S("x_bat", [circ(s * 0.27, -0.19, 0.135, "w") for s in (-1, 1)]),
    S("x_bat", stroke(Pth().m(-0.2, 0.09).q(0, 0.24, 0.2, 0.09), "k", 0.045), [fill(P((s * 0.15, 0.125), (s * 0.05, 0.16), (s * 0.095, 0.29)), "w") for s in (-1, 1)]),

    [circ(s * 0.5, -0.07, 0.1, "#FFF3E0", a=0.9, need=("x_toucan",)) for s in ()],
    smile(0, -0.05, 0.9) if False else [],
    cheeks(0, -0.12, 0.9, 0.62),
], topper(0, -0.7, 0.8), face=(0, -0.12, 0.9), eyes=2)
