"""Premios extra (hasta 300). Cada uno reutiliza un arquetipo de su coleccion (forma y rasgos) con otra paleta,
nombre y descripcion. Se importa desde make_content.py."""
import colorsys, random

# (nombre ES, nombre EN) por coleccion; 12 por coleccion. Rarezas fijas por posicion.
RARITY = [0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 3]

NAMES = {
    "plush": [("Osito Miel", "Honey Bear"), ("Conejo Fresa", "Strawberry Bunny"), ("Gatita Luna", "Moon Kitten"), ("Perrito Churro", "Churro Pup"), ("Panda Perezoso", "Lazy Panda"),
              ("Zorro Canela", "Cinnamon Fox"), ("Koala Menta", "Mint Koala"), ("Leon Dulce", "Sweet Lion"), ("Oveja Nube", "Cloud Lamb"), ("Unicornio Aurora", "Aurora Unicorn"),
              ("Dragon Brasa", "Ember Dragon"), ("Oso Estelar", "Star Bear")],
    "space": [("Cohete Turbo", "Turbo Rocket"), ("Luna Bostezo", "Yawning Moon"), ("Planeta Anillos", "Ringed Planet"), ("Estrella Fugaz", "Shooting Star"), ("Satelite Curioso", "Curious Satellite"),
              ("Alien Gelatina", "Jelly Alien"), ("Cometa Rosa", "Pink Comet"), ("Astronauta Mini", "Mini Astronaut"), ("Nebulosa Dulce", "Sweet Nebula"), ("Sol Dormilon", "Sleepy Sun"),
              ("Agujero Amable", "Friendly Black Hole"), ("Galaxia Espiral", "Spiral Galaxy")],
    "ocean": [("Pez Burbuja", "Bubble Fish"), ("Medusa Neon", "Neon Jellyfish"), ("Estrella de Mar", "Sea Star"), ("Cangrejo Bailon", "Dancing Crab"), ("Caballito Coral", "Coral Seahorse"),
              ("Pulpo Tinta", "Ink Octopus"), ("Delfin Salto", "Leaping Dolphin"), ("Tortuga Lenta", "Slow Turtle"), ("Ballena Sonriente", "Smiling Whale"), ("Tiburon Gominola", "Gummy Shark"),
              ("Sirena Perla", "Pearl Mermaid"), ("Kraken Pequeno", "Tiny Kraken")],
    "kawaii": [("Donut Sonrisa", "Smile Donut"), ("Onigiri Feliz", "Happy Onigiri"), ("Helado Pastel", "Pastel Ice Cream"), ("Cupcake Brillo", "Sparkle Cupcake"), ("Sushi Gatito", "Kitty Sushi"),
               ("Pizza Risueña", "Giggly Pizza"), ("Taza Espuma", "Foam Cup"), ("Galleta Chispas", "Chip Cookie"), ("Tarta Fresita", "Berry Cake"), ("Boba Estrella", "Star Boba"),
               ("Huevo Frito Feliz", "Happy Fried Egg"), ("Banquete Mini", "Mini Feast")],
    "robots": [("Robot Tuerca", "Nut Robot"), ("Cubito Bip", "Beep Cube"), ("Dron Amigo", "Friendly Drone"), ("Latita Pila", "Battery Tin"), ("Robot Antena", "Antenna Robot"),
               ("Mecano Alegre", "Cheerful Mecha"), ("Chip Veloz", "Fast Chip"), ("Androide Nube", "Cloud Android"), ("Robot Cocinero", "Chef Robot"), ("Centinela Dorado", "Golden Sentinel"),
               ("Titan Pixel", "Pixel Titan"), ("Robot Eclipse", "Eclipse Robot")],
    "dino": [("Rex Chiquito", "Little Rex"), ("Trice Verde", "Green Trice"), ("Estegosaurio Flor", "Flower Stego"), ("Raptor Veloz", "Swift Raptor"), ("Huevo Moteado", "Spotted Egg"),
             ("Braqui Largo", "Long Brachi"), ("Ptero Nube", "Cloud Ptero"), ("Anquilo Casco", "Helmet Anky"), ("Dino Fosil", "Fossil Dino"), ("Espino Vela", "Sail Spino"),
             ("Rex Dorado", "Golden Rex"), ("Dino Cosmico", "Cosmic Dino")],
    "music": [("Nota Saltarina", "Jumping Note"), ("Tambor Pum", "Boom Drum"), ("Casco Beat", "Beat Headphones"), ("Teclado Mini", "Mini Keys"), ("Maraca Alegre", "Happy Maraca"),
              ("Guitarra Dulce", "Sweet Guitar"), ("Disco Vinilo", "Vinyl Disc"), ("Sinte Neon", "Neon Synth"), ("Trompeta Sol", "Sun Trumpet"), ("Altavoz Latido", "Heartbeat Speaker"),
              ("Violin Aurora", "Aurora Violin"), ("Piano Estelar", "Starry Piano")],
    "retro": [("Invasor Pixel", "Pixel Invader"), ("Fantasma 8 bits", "8-bit Ghost"), ("Moneda Giratoria", "Spinning Coin"), ("Espada Pixel", "Pixel Sword"), ("Cohete Retro", "Retro Rocket"),
              ("Slime Verde", "Green Slime"), ("Cartucho Mini", "Mini Cartridge"), ("Joystick Veloz", "Speedy Joystick"), ("Heroe Pixel", "Pixel Hero"), ("Jefe Final", "Final Boss"),
              ("Princesa 8 bits", "8-bit Princess"), ("Mago Glitch", "Glitch Wizard")],
    "fantasy": [("Hada Chispa", "Spark Fairy"), ("Gnomo Seta", "Mushroom Gnome"), ("Pocion Burbuja", "Bubble Potion"), ("Varita Mini", "Mini Wand"), ("Duende Trebol", "Clover Elf"),
                ("Fenix Ceniza", "Ash Phoenix"), ("Grifo Nube", "Cloud Griffin"), ("Cristal Mistico", "Mystic Crystal"), ("Bruja Dulce", "Sweet Witch"), ("Dragon Zafiro", "Sapphire Dragon"),
                ("Reina Aurora", "Aurora Queen"), ("Mago Estelar", "Star Wizard")],
    "vehicles": [("Cochecito Rojo", "Little Red Car"), ("Moto Chispa", "Spark Bike"), ("Autobus Feliz", "Happy Bus"), ("Tractor Verde", "Green Tractor"), ("Tren Chuchu", "Choo-choo Train"),
                 ("Avion Papel", "Paper Plane"), ("Barco Pirata", "Pirate Boat"), ("Camion Helado", "Ice Cream Truck"), ("Taxi Dorado", "Golden Taxi"), ("Bolido Turbo", "Turbo Racer"),
                 ("Nave Cometa", "Comet Ship"), ("Globo Aerostatico", "Hot Air Balloon")],
    "pets": [("Perrito Pelota", "Ball Puppy"), ("Gatito Lana", "Yarn Kitten"), ("Pajarito Trino", "Chirpy Bird"), ("Hamster Bola", "Ball Hamster"), ("Tortuga Hoja", "Leaf Turtle"),
             ("Conejillo Heno", "Hay Guinea Pig"), ("Pez Dorado", "Goldfish"), ("Loro Charlatan", "Chatty Parrot"), ("Erizo Manzana", "Apple Hedgehog"), ("Cobaya Zen", "Zen Cavy"),
             ("Gato Astronauta", "Astro Cat"), ("Perro Corona", "Crown Dog")],
    "festive": [("Regalo Lazo", "Ribbon Gift"), ("Muneco de Nieve", "Snowman"), ("Calabaza Risa", "Giggly Pumpkin"), ("Arbolito Luces", "Light Tree"), ("Corazon San Valentin", "Valentine Heart"),
                ("Huevo Pascua", "Easter Egg"), ("Gorro Fiesta", "Party Hat"), ("Campana Dorada", "Golden Bell"), ("Piñata Alegre", "Happy Pinata"), ("Fuegos Artificiales", "Fireworks"),
                ("Estrella Navidena", "Christmas Star"), ("Trineo Magico", "Magic Sleigh")],
}

THEME = {"plush": ("los abrazos", "hugs"), "space": ("las estrellas", "the stars"), "ocean": ("el mar", "the sea"), "kawaii": ("los postres", "desserts"),
         "robots": ("los engranajes", "gears"), "dino": ("la prehistoria", "prehistory"), "music": ("la musica", "music"), "retro": ("los videojuegos", "video games"),
         "fantasy": ("la magia", "magic"), "vehicles": ("la carretera", "the road"), "pets": ("jugar en casa", "playing at home"), "festive": ("las fiestas", "parties")}
LINES_ES = ["Le encanta {t}.", "Siempre aparece cuando hay {t}.", "Un clasico de {t} que no te puedes perder.", "Dicen que trae suerte a quien ama {t}.",
            "Es el favorito de quienes aman {t}.", "Nadie sabe de donde viene, solo que adora {t}."]
LINES_EN = ["Loves {t}.", "Always shows up when there is {t}.", "A classic of {t} you can't miss.", "They say it brings luck to those who love {t}.",
            "A favorite of anyone who loves {t}.", "Nobody knows where it comes from, only that it adores {t}."]


def hue(color, dh, ds=1.0, dv=1.0):
    r, g, b = (int(color[i:i + 2], 16) / 255 for i in (1, 3, 5))
    h, s, v = colorsys.rgb_to_hsv(r, g, b)
    h = (h + dh) % 1.0
    s = min(1.0, s * ds)
    v = min(1.0, v * dv)
    r, g, b = colorsys.hsv_to_rgb(h, s, v)
    return "#%02X%02X%02X" % (round(r * 255), round(g * 255), round(b * 255))


def sprite(rng):
    """Sprite 8x8 simetrico tipo invasor, con 3 tonos."""
    rows = []
    for _ in range(8):
        half = "".join(rng.choice(".1112") for _ in range(4))
        rows.append(half + half[::-1])
    rows[0] = "...11..." if rows[0].count(".") > 6 else rows[0]
    return "/".join(rows)


def generate(prizes):
    out = []
    rng = random.Random(7)
    by = {}
    for p in prizes:
        by.setdefault(p["c"], []).append(p)
    for coll, names in NAMES.items():
        base = by[coll]
        for k, (nes, nen) in enumerate(names):
            r = RARITY[k]
            pool = [p for p in base if p["r"] == r] or base
            a = pool[k % len(pool)]
            dh = (0.07 + 0.11 * k + rng.random() * 0.04) % 1.0
            cols = [hue(a["col"][0], dh, 1.0, 1.0), hue(a["col"][1], dh, 0.9, 1.0), hue(a["col"][2], dh + 0.05, 1.0, 1.0)]
            te, tn = THEME[coll]
            d = {"id": "%s_%02d" % (coll, 14 + k), "c": coll, "r": r, "shape": a["shape"], "col": cols, "f": list(a["f"]),
                 "size": round(max(0.7, min(1.4, a["size"] * (0.94 + 0.12 * ((k * 7) % 5) / 4))), 2), "w": a["w"],
                 "name_es": nes, "name_en": nen,
                 "desc_es": LINES_ES[k % 6].format(t=te), "desc_en": LINES_EN[k % 6].format(t=tn)}
            if a["shape"] == "pixel":
                d["px"] = sprite(rng)
            out.append(d)
    return out
