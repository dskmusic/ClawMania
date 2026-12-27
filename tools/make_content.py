#!/usr/bin/env python3
"""Genera assets/content/{collections,prizes,machines}.json de Claw Mania.

Uso:  python tools/make_content.py
Los premios y maquinas se describen aqui (datos, no codigo de la app) y se escriben a JSON.
Para paquetes de actualizacion externos usa tools/clawpack.py.
Rarezas: 0 comun, 1 raro, 2 epico, 3 legendario, 4 secreto.
"""
import json, os

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "assets", "content")

COLLECTIONS = [
    ("plush", "Peluches", "Plushies", "#FF8FB1"),
    ("space", "Espacio", "Space", "#7C4DFF"),
    ("ocean", "Oceano", "Ocean", "#00B8D4"),
    ("kawaii", "Comida kawaii", "Kawaii food", "#FFB74D"),
    ("robots", "Robots", "Robots", "#90A4AE"),
    ("dino", "Dinosaurios", "Dinosaurs", "#8BC34A"),
    ("music", "Musica y sintes", "Music and synths", "#E040FB"),
    ("retro", "Retro 8 bits", "Retro 8-bit", "#69F0AE"),
    ("fantasy", "Fantasia", "Fantasy", "#B388FF"),
    ("vehicles", "Vehiculos", "Vehicles", "#FF5252"),
    ("pets", "Mascotas", "Pets", "#FFD54F"),
    ("festive", "Festivos", "Festive", "#FF6E40"),
    ("sweets", "Dulces", "Sweets", "#FF80AB"),
    ("farm", "Granja", "Farm", "#D7A86E"),
    ("safari", "Safari", "Safari", "#FFCA28"),
    ("bugs", "Bichitos", "Critters", "#9CCC65"),
    ("sports", "Deportes", "Sports", "#42A5F5"),
    ("monsters", "Monstruitos", "Little monsters", "#7E57C2"),
    ("garden", "Jardín y frutas", "Garden and fruit", "#66BB6A"),
    ("tech", "Gadgets", "Gadgets", "#26C6DA"),
]

PRIZES = []


def P(pid, c, r, shape, cols, feats, nes, nen, des, den, size=1.0, w=1.0, px="", season=""):
    d = {"id": pid, "c": c, "r": r, "shape": shape, "col": cols, "f": feats.split() if feats else [],
         "size": size, "w": w, "name_es": nes, "name_en": nen, "desc_es": des, "desc_en": den}
    if px:
        d["px"] = px
    if season:
        d["season"] = season
    PRIZES.append(d)


# ---------------------------------------------------------------- PELUCHES
c = "plush"
P("plush_01", c, 0, "bear", ["#C98B5B", "#F2D2A9", "#E85D75"], "ears_round eyes smile bow", "Osito Caramelo", "Caramel Bear", "Huele a galleta recien hecha.", "Smells like fresh cookies.")
P("plush_02", c, 0, "bear", ["#F5F5FA", "#FFC1D6", "#8EC5FF"], "ears_long eyes smile cheeks", "Conejito Nube", "Cloud Bunny", "Suave como una nube de verano.", "Soft as a summer cloud.", 0.95, 0.8)
P("plush_03", c, 0, "bear", ["#9DB4FF", "#FFFFFF", "#FFD54F"], "ears_point eyes smile stripes whiskers", "Gatito Pijama", "Pajama Kitten", "Siempre lleva su pijama de rayas.", "Always wears striped pajamas.")
P("plush_04", c, 0, "bear", ["#FFFFFF", "#2B2B33", "#7ED957"], "ears_round eyes_patch smile leaf", "Pandita Bambu", "Bamboo Panda", "Duerme abrazada a su hoja favorita.", "Sleeps hugging her favorite leaf.", 1.05, 1.1)
P("plush_05", c, 0, "bear", ["#FF8A3D", "#FFF1DC", "#4B2E2A"], "ears_point eyes smile tail cheeks", "Zorrito Naranja", "Orange Fox", "Su cola esponjosa nunca pasa desapercibida.", "His fluffy tail never goes unnoticed.")
P("plush_06", c, 1, "bear", ["#B0B7C3", "#E8EBF0", "#5C6370"], "ears_round eyes smile snout", "Koala Dormilon", "Sleepy Koala", "Se echa una siesta cada cinco minutos.", "Takes a nap every five minutes.", 1.1, 1.2)
P("plush_07", c, 1, "bear", ["#7FB3FF", "#CFE3FF", "#3D6FD1"], "ears_round eyes smile snout cheeks", "Elefantito Azul", "Little Blue Elephant", "Nunca olvida un abrazo.", "Never forgets a hug.", 1.2, 1.4)
P("plush_08", c, 1, "bear", ["#F2B84B", "#FFE9B0", "#B5651D"], "mane eyes smile snout", "Leoncito Melena", "Little Lion", "Ruge muy bajito para no despertar a nadie.", "Roars very softly so as not to wake anyone.", 1.1)
P("plush_09", c, 1, "cloud", ["#FFFFFF", "#F4E7D3", "#2B2B33"], "eyes smile cheeks", "Ovejita Rizos", "Curly Sheep", "Cuenta ovejas y se cuenta a si misma.", "Counts sheep and counts herself too.", 1.1, 0.8)
P("plush_10", c, 2, "bear", ["#FFFFFF", "#FFC6F0", "#B388FF"], "horns mane ears_point eyes smile cheeks", "Unicornio Algodon", "Cotton Unicorn", "Su cuerno huele a algodon de azucar.", "Its horn smells of cotton candy.", 1.1, 1.0)
P("plush_11", c, 2, "bear", ["#3DDC97", "#C8FFE6", "#FF6E6E"], "horns wings tail eyes smile", "Dragoncito Pelusa", "Fluffy Dragon", "Solo escupe purpurina.", "Only breathes glitter.", 1.15, 1.2)
P("plush_12", c, 3, "bear", ["#FFE082", "#FFFFFF", "#FF5252"], "rainbow ears_round eyes smile cheeks halo", "Oso Arcoiris", "Rainbow Bear", "Dicen que el final del arcoiris es su barriga.", "They say the end of the rainbow is his belly.", 1.25, 1.3)
P("plush_13", c, 4, "blob", ["#E0F7FA", "#B2EBF2", "#7C4DFF"], "eyes smile gloss", "Peluche Fantasma", "Ghost Plush", "Aparece solo cuando nadie mira.", "Only appears when nobody is looking.", 1.1, 0.6)

# ---------------------------------------------------------------- ESPACIO
c = "space"
P("space_01", c, 0, "rocket", ["#E0E6F0", "#FF5252", "#4FC3F7"], "flame star_mark", "Cohete Mini", "Mini Rocket", "Pequeno pero con muchas ganas.", "Small but full of drive.", 1.0, 0.9)
P("space_02", c, 0, "moon", ["#FFE9A8", "#F2C96B", "#B58B2A"], "eyes smile", "Luna Sonriente", "Smiling Moon", "Siempre te sigue desde el cielo.", "Always follows you from the sky.", 1.0, 0.8)
P("space_03", c, 0, "star", ["#FFEB3B", "#FFF59D", "#FF9800"], "eyes smile", "Estrella Fugaz", "Shooting Star", "Pide un deseo antes de que se apague.", "Make a wish before it fades.", 1.0, 0.7)
P("space_04", c, 0, "ball", ["#FF8A65", "#FFCCBC", "#6D4C41"], "ring stripes", "Planeta Anillos", "Ringed Planet", "Presume de anillos mas grandes que su cabeza.", "Shows off rings bigger than its head.", 1.1, 1.0)
P("space_05", c, 0, "box", ["#B0BEC5", "#FFD54F", "#455A64"], "antenna panels", "Satelite Chispa", "Spark Satellite", "Da vueltas sin marearse.", "Spins around without getting dizzy.", 0.95, 0.9)
P("space_06", c, 1, "blob", ["#76FF03", "#CCFF90", "#33691E"], "antenna eyes_big smile", "Alienito Verde", "Little Green Alien", "Viene en son de paz y con hambre.", "Comes in peace and hungry.", 1.0, 0.9)
P("space_07", c, 1, "ball", ["#ECEFF1", "#B3E5FC", "#FF7043"], "visor star_mark", "Astronauta Pompon", "Pompom Astronaut", "Flota hasta cuando esta quieto.", "Floats even when standing still.", 1.1, 1.1)
P("space_08", c, 1, "drop", ["#80D8FF", "#E1F5FE", "#0091EA"], "flame eyes smile", "Cometa Helado", "Frozen Comet", "Deja una estela de escarcha.", "Leaves a trail of frost.", 1.0, 0.8)
P("space_09", c, 1, "cloud", ["#B388FF", "#E1BEE7", "#4A148C"], "stars eyes smile", "Nebulosa Pelusa", "Fluffy Nebula", "Una nube con millones de estrellas dentro.", "A cloud with millions of stars inside.", 1.2, 0.7)
P("space_10", c, 2, "disc", ["#9E9E9E", "#69F0AE", "#212121"], "dome antenna lights", "Nave Nodriza", "Mothership", "Aterriza donde hay premios.", "Lands wherever there are prizes.", 1.3, 1.3)
P("space_11", c, 2, "ball", ["#1A1033", "#7C4DFF", "#FF4081"], "ring eyes smile gloss", "Agujero Negro Jugueton", "Playful Black Hole", "Se traga calcetines y calcetines.", "Swallows socks and more socks.", 1.2, 1.5)
P("space_12", c, 3, "ball", ["#FFC107", "#FFEB3B", "#FF6F00"], "rays eyes smile cheeks", "Sol Dorado", "Golden Sun", "El mejor premio de toda la galaxia.", "The best prize in the whole galaxy.", 1.3, 1.2)
P("space_13", c, 4, "star", ["#311B92", "#B388FF", "#FFFFFF"], "star_mark gloss", "Constelacion Perdida", "Lost Constellation", "Nadie sabe donde estaba escondida.", "Nobody knows where it was hiding.", 1.2, 0.9)

# ---------------------------------------------------------------- OCEANO
c = "ocean"
P("ocean_01", c, 0, "fish", ["#FF9800", "#FFE0B2", "#FFFFFF"], "eyes smile fins stripes", "Pececito Naranja", "Little Orange Fish", "Nada en circulos felices.", "Swims in happy circles.", 0.95, 0.8)
P("ocean_02", c, 0, "blob", ["#F48FB1", "#FCE4EC", "#AD1457"], "tentacles eyes smile glow", "Medusa Neon", "Neon Jellyfish", "Brilla cuando se emociona.", "Glows when excited.", 1.05, 0.6)
P("ocean_03", c, 0, "star", ["#FF7043", "#FFAB91", "#BF360C"], "eyes smile spots", "Estrella de Mar", "Starfish", "Cinco brazos para cinco abrazos.", "Five arms for five hugs.", 1.0, 0.8)
P("ocean_04", c, 0, "disc", ["#FFCCBC", "#FFF3E0", "#F48FB1"], "shellmark", "Concha Perlada", "Pearly Shell", "Si la acercas al oido, susurra.", "Hold it to your ear and it whispers.", 0.9, 0.9)
P("ocean_05", c, 0, "blob", ["#E53935", "#FF8A80", "#B71C1C"], "claws eyes smile", "Cangrejito Pellizco", "Little Pinch Crab", "Camina de lado para evitar discusiones.", "Walks sideways to avoid arguments.", 1.0, 0.9)
P("ocean_06", c, 1, "blob", ["#9575CD", "#D1C4E9", "#4527A0"], "tentacles eyes smile cheeks", "Pulpo Violeta", "Violet Octopus", "Ocho brazos y ninguna prisa.", "Eight arms and no rush.", 1.15, 1.0)
P("ocean_07", c, 1, "ball", ["#66BB6A", "#C8E6C9", "#2E7D32"], "shellmark eyes smile fins", "Tortuga Marina", "Sea Turtle", "Lleva su casa y su sonrisa.", "Carries her home and her smile.", 1.15, 1.3)
P("ocean_08", c, 1, "ball", ["#FFEE58", "#FFF9C4", "#F9A825"], "spikes eyes_big smile fins", "Pez Globo", "Pufferfish", "Se hincha de orgullo.", "Puffs up with pride.", 1.15, 1.0)
P("ocean_09", c, 1, "fish", ["#4FC3F7", "#E1F5FE", "#0277A1"], "eyes smile fins beak", "Delfin Saltarin", "Jumping Dolphin", "Salta las olas por diversion.", "Jumps over waves for fun.", 1.2, 1.1)
P("ocean_10", c, 2, "fish", ["#1565C0", "#90CAF9", "#E3F2FD"], "eyes smile fins spots", "Ballenita Azul", "Little Blue Whale", "Canta canciones que dan sueno.", "Sings sleepy songs.", 1.4, 1.6)
P("ocean_11", c, 2, "drop", ["#FFD54F", "#FFF8E1", "#F57F17"], "crown fins eyes smile", "Caballito de Mar Real", "Royal Seahorse", "Gobierna el reino de las burbujas.", "Rules the kingdom of bubbles.", 1.1, 1.0)
P("ocean_12", c, 3, "blob", ["#00897B", "#80CBC4", "#00332E"], "tentacles crown eyes smile glow", "Kraken Bebe", "Baby Kraken", "Aun no sabe hundir barcos, solo abrazarlos.", "Can't sink ships yet, only hug them.", 1.4, 1.5)
P("ocean_13", c, 4, "ball", ["#E0F7FA", "#B2EBF2", "#7C4DFF"], "gloss glow", "Perla Abisal", "Abyssal Pearl", "Solo se ve en lo mas profundo.", "Only seen in the deepest depths.", 1.0, 1.0)

# ---------------------------------------------------------------- COMIDA KAWAII
c = "kawaii"
P("kawaii_01", c, 0, "tri", ["#FFFFFF", "#212121", "#FF8A80"], "eyes smile cheeks", "Onigiri Feliz", "Happy Rice Ball", "Relleno de buen humor.", "Stuffed with good mood.", 1.0, 0.9)
P("kawaii_02", c, 0, "disc", ["#F8BBD0", "#FFE0B2", "#FFFFFF"], "sprinkles hole eyes smile", "Dona Rosa", "Pink Donut", "Con un agujero y mucha ilusion.", "With a hole and lots of hope.", 1.05, 0.9)
P("kawaii_03", c, 0, "cup", ["#F06292", "#FFE0B2", "#D32F2F"], "eyes smile cheeks sprinkles", "Cupcake Fresa", "Strawberry Cupcake", "Tiene una cereza muy presumida.", "Has a very vain cherry on top.", 1.0, 0.9)
P("kawaii_04", c, 0, "box", ["#FFE0B2", "#FFB74D", "#795548"], "eyes smile cheeks bite", "Tostada Sonriente", "Smiling Toast", "Crujiente por fuera, tierna por dentro.", "Crispy outside, tender inside.", 1.0, 0.8)
P("kawaii_05", c, 0, "drop", ["#FFAB40", "#FFE0B2", "#E65100"], "eyes smile cheeks leaf", "Gota de Zumo", "Juice Drop", "Naranja y refrescante.", "Orange and refreshing.", 0.95, 0.8)
P("kawaii_06", c, 1, "capsule", ["#FFFFFF", "#212121", "#FF7043"], "eyes smile cheeks stripes", "Sushi Rollito", "Little Sushi Roll", "Rueda cuesta abajo con estilo.", "Rolls downhill in style.", 1.0, 1.0)
P("kawaii_07", c, 1, "cone", ["#FFCC80", "#F8BBD0", "#FFFFFF"], "eyes smile cheeks sprinkles", "Helado Cono", "Ice Cream Cone", "Nunca se derrite si lo abrazas fuerte.", "Never melts if you hug it tight.", 1.05, 0.9)
P("kawaii_08", c, 1, "cup", ["#D7B899", "#FFF3E0", "#4E342E"], "eyes smile cheeks pearls", "Boba Te", "Boba Tea", "Perlitas de tapioca con mucha personalidad.", "Tapioca pearls with lots of personality.", 1.1, 1.1)
P("kawaii_09", c, 1, "tri", ["#FFCA28", "#EF5350", "#FFF59D"], "eyes smile cheeks spots", "Pizza Triangulito", "Little Pizza Slice", "Siempre es la ultima porcion.", "Always the last slice.", 1.0, 1.0)
P("kawaii_10", c, 2, "blob", ["#FFFFFF", "#F5F5F5", "#FF8A80"], "eyes smile cheeks bow", "Dumpling Panda", "Panda Dumpling", "Envuelto en cariño y masa.", "Wrapped in love and dough.", 1.15, 1.0)
P("kawaii_11", c, 2, "cup", ["#FF8A80", "#FFE082", "#80DEEA"], "rainbow eyes smile cheeks", "Tarta Arcoiris", "Rainbow Cake", "Cada capa es de un color.", "Every layer is a different color.", 1.25, 1.2)
P("kawaii_12", c, 3, "cup", ["#FFB74D", "#FFF3E0", "#D84315"], "crown eyes smile cheeks steam", "Ramen Rey", "Ramen King", "Gobierna con fideos de oro.", "Rules with golden noodles.", 1.3, 1.3)
P("kawaii_13", c, 4, "drop", ["#7CB342", "#C5E1A5", "#3E2723"], "eyes smile cheeks stars", "Aguacate Cosmico", "Cosmic Avocado", "Su hueso guarda una galaxia.", "Its pit hides a galaxy.", 1.1, 1.0)

# ---------------------------------------------------------------- ROBOTS
c = "robots"
P("robots_01", c, 0, "robot", ["#90A4AE", "#CFD8DC", "#FFD54F"], "antenna eyes_big screen", "Robotin Cubo", "Cube Bot", "Hace bip cuando esta contento.", "Beeps when happy.", 1.0, 1.0)
P("robots_02", c, 0, "capsule", ["#80CBC4", "#E0F2F1", "#00695C"], "antenna eyes_big smile", "Robotin Capsula", "Capsule Bot", "Compacto y portatil.", "Compact and portable.", 1.0, 0.9)
P("robots_03", c, 0, "disc", ["#FF8A65", "#FFCCBC", "#37474F"], "propellers eyes_big", "Dron Mini", "Mini Drone", "Vuela bajito para no asustar.", "Flies low so as not to scare.", 1.0, 0.7)
P("robots_04", c, 0, "box", ["#B0BEC5", "#FFAB91", "#546E7A"], "slots eyes_big smile", "Tostadorbot", "Toasterbot", "Prepara el desayuno y los chistes.", "Makes breakfast and jokes.", 1.05, 1.1)
P("robots_05", c, 0, "disc", ["#42A5F5", "#BBDEFB", "#1565C0"], "eyes_big lights", "Robot Aspiradora", "Vacuum Bot", "Se pierde, pero con mucho entusiasmo.", "Gets lost, but with great enthusiasm.", 1.1, 1.0)
P("robots_06", c, 1, "robot", ["#A1887F", "#D7CCC8", "#5D4037"], "ears_point tail eyes_big", "Robo-Perro", "Robo-Dog", "Trae la pelota y la bateria.", "Fetches the ball and the battery.", 1.05, 1.1)
P("robots_07", c, 1, "robot", ["#B39DDB", "#EDE7F6", "#4527A0"], "ears_point tail eyes_big whiskers", "Robo-Gato", "Robo-Cat", "Ronronea a 440 Hz.", "Purrs at 440 Hz.", 1.0, 0.9)
P("robots_08", c, 1, "robot", ["#FFB74D", "#FFE0B2", "#E65100"], "visor antenna gears", "Mecanico Bot", "Mechanic Bot", "Arregla todo menos su mala suerte.", "Fixes everything but its bad luck.", 1.1, 1.3)
P("robots_09", c, 1, "robot", ["#FFEE58", "#FFF9C4", "#F57F17"], "bolt eyes_big screen", "Rayo Bot", "Lightning Bot", "Va tan rapido que no se le ve.", "So fast you can't see it.", 1.0, 1.0)
P("robots_10", c, 2, "robot", ["#EF5350", "#FFCDD2", "#212121"], "horns visor gears antenna", "Mega Mecha", "Mega Mecha", "Pesa mucho y presume de ello.", "Heavy and proud of it.", 1.4, 1.8)
P("robots_11", c, 2, "robot", ["#80DEEA", "#E0F7FA", "#00ACC1"], "gloss eyes_big halo screen", "Androide Cristal", "Crystal Android", "Transparente en sus intenciones.", "Transparent in its intentions.", 1.15, 1.1)
P("robots_12", c, 3, "robot", ["#FFD54F", "#FFF8E1", "#FF6F00"], "crown visor antenna gears gloss", "Robot Emperador", "Emperor Robot", "Ordena apagar las luces a las diez.", "Orders lights out at ten.", 1.4, 1.7)
P("robots_13", c, 4, "robot", ["#212121", "#69F0AE", "#00E676"], "glitch screen eyes_big antenna", "Prototipo Cero", "Prototype Zero", "Nadie recuerda quien lo construyo.", "Nobody remembers who built it.", 1.15, 1.2)

# ---------------------------------------------------------------- DINOSAURIOS
c = "dino"
P("dino_01", c, 0, "dino", ["#66BB6A", "#C8E6C9", "#2E7D32"], "eyes smile tail spikes", "T-Rexito", "Little T-Rex", "Sus bracitos no llegan, pero lo intenta.", "His tiny arms can't reach, but he tries.", 1.05, 1.0)
P("dino_02", c, 0, "dino", ["#FFB74D", "#FFE0B2", "#E65100"], "eyes smile horns tail", "Tricera Pelota", "Tricera Ball", "Embiste con cariño.", "Charges with affection.", 1.05, 1.1)
P("dino_03", c, 0, "dino", ["#4DB6AC", "#B2DFDB", "#00695C"], "eyes smile tail longneck", "Brontito", "Little Bronto", "El mas alto de la clase.", "The tallest in the class.", 1.1, 1.0)
P("dino_04", c, 0, "drop", ["#E0E0E0", "#A5D6A7", "#2E7D32"], "spots", "Huevo Moteado", "Spotted Egg", "Algo se mueve ahi dentro.", "Something is moving inside.", 0.95, 0.9)
P("dino_05", c, 0, "dino", ["#F48FB1", "#FCE4EC", "#880E4F"], "eyes smile tail feathers", "Raptor Pluma", "Feather Raptor", "Veloz, listo y muy esponjoso.", "Fast, clever, and very fluffy.", 1.0, 0.9)
P("dino_06", c, 1, "dino", ["#8D6E63", "#D7CCC8", "#3E2723"], "eyes spikes tail armor", "Anquilosaurio Coraza", "Armor Ankylosaur", "Una armadura, dos mazas.", "One armor, two clubs.", 1.2, 1.6)
P("dino_07", c, 1, "dino", ["#29B6F6", "#B3E5FC", "#01579B"], "wings beak eyes smile", "Pterodactilo", "Pterodactyl", "Planea sobre la pila de premios.", "Glides over the prize pile.", 1.1, 0.8)
P("dino_08", c, 1, "dino", ["#EF5350", "#FFCDD2", "#B71C1C"], "eyes smile tail sail", "Espinosaurio Vela", "Sail Spinosaur", "Su vela le sirve de abanico.", "His sail doubles as a fan.", 1.2, 1.3)
P("dino_09", c, 1, "ball", ["#FFF8E1", "#AED581", "#558B2F"], "shellmark eyes smile", "Dino Bebe", "Baby Dino", "Acaba de romper el cascaron.", "Just hatched from the shell.", 1.0, 0.9)
P("dino_10", c, 2, "dino", ["#FFA000", "#FFE082", "#BF360C"], "crown eyes smile tail spikes", "T-Rex Rey", "T-Rex King", "Reina sobre todas las cajas.", "Rules over all the crates.", 1.4, 1.7)
P("dino_11", c, 2, "dino", ["#80DEEA", "#E0F7FA", "#00ACC1"], "gloss eyes smile tail spikes", "Dino Cristal", "Crystal Dino", "Brilla como un diamante fosil.", "Shines like a fossil diamond.", 1.2, 1.2)
P("dino_12", c, 3, "dino", ["#FFD54F", "#FFF8E1", "#FF6F00"], "bones gloss eyes tail spikes crown", "Dino Fosil Dorado", "Golden Fossil Dino", "Excavado en la ultima capa del museo.", "Dug up from the museum's deepest layer.", 1.45, 1.8)
P("dino_13", c, 4, "blob", ["#B2DFDB", "#E0F2F1", "#26A69A"], "spikes tail eyes smile gloss", "Dino Fantasma", "Ghost Dino", "Su rugido es un susurro antiguo.", "His roar is an ancient whisper.", 1.2, 0.6)

# ---------------------------------------------------------------- MUSICA
c = "music"
P("music_01", c, 0, "ball", ["#E040FB", "#F8BBD0", "#6A1B9A"], "note eyes smile", "Nota Saltarina", "Bouncing Note", "Rebota al ritmo de la musica.", "Bounces to the beat.", 0.95, 0.8)
P("music_02", c, 0, "disc", ["#EF5350", "#FFCDD2", "#B71C1C"], "drumhead eyes smile", "Tambor Redondo", "Round Drum", "Siempre marca el compas.", "Always keeps the beat.", 1.1, 1.1)
P("music_03", c, 0, "capsule", ["#FFB74D", "#FFE0B2", "#E65100"], "stripes eyes smile", "Maraca Alegre", "Happy Maraca", "Suena aunque no la muevas.", "Rattles even when still.", 0.95, 0.8)
P("music_04", c, 0, "box", ["#7E57C2", "#D1C4E9", "#FFEB3B"], "knobs keys", "Sintetizador Mini", "Mini Synth", "Tres perillas y mucho carácter.", "Three knobs and lots of character.", 1.0, 1.0)
P("music_05", c, 0, "ball", ["#26C6DA", "#B2EBF2", "#006064"], "headphones eyes smile", "Auricular Feliz", "Happy Headphones", "Solo escucha lo bueno.", "Only listens to the good stuff.", 1.0, 0.9)
P("music_06", c, 1, "capsule", ["#FF7043", "#FFCCBC", "#3E2723"], "strings eyes smile", "Guitarra Electrica Pop", "Pop Electric Guitar", "Siempre en tono mayor.", "Always in a major key.", 1.1, 1.1)
P("music_07", c, 1, "box", ["#FFFFFF", "#212121", "#FF4081"], "keys rainbow", "Teclado Arcoiris", "Rainbow Keyboard", "Cada tecla suena a color.", "Every key sounds like a color.", 1.2, 1.2)
P("music_08", c, 1, "disc", ["#212121", "#E040FB", "#FFFFFF"], "grooves gloss", "Vinilo Brillante", "Shiny Vinyl", "Gira a 33 vueltas de alegria.", "Spins at 33 turns of joy.", 1.1, 1.0)
P("music_09", c, 1, "box", ["#546E7A", "#FF4081", "#FFEB3B"], "pads eyes smile", "Cajita de Ritmos", "Rhythm Box", "Dieciseis pasos, cero descanso.", "Sixteen steps, zero rest.", 1.1, 1.1)
P("music_10", c, 2, "box", ["#37474F", "#69F0AE", "#FF5252"], "knobs cables keys", "Sinte Modular", "Modular Synth", "Un enredo de cables que suena genial.", "A tangle of cables that sounds great.", 1.3, 1.5)
P("music_11", c, 2, "blob", ["#AB47BC", "#E1BEE7", "#4A148C"], "tentacles headphones eyes smile", "DJ Pulpo Bass", "DJ Octo Bass", "Ocho brazos, ocho platos.", "Eight arms, eight decks.", 1.3, 1.2)
P("music_12", c, 3, "box", ["#FFD54F", "#FFF8E1", "#FF6F00"], "knobs keys crown gloss", "Teclado Dorado", "Golden Keyboard", "Cada nota vale su peso en oro.", "Every note is worth its weight in gold.", 1.4, 1.6)
P("music_13", c, 4, "cloud", ["#B39DDB", "#EDE7F6", "#7C4DFF"], "waves eyes smile gloss", "Onda Fantasma", "Ghost Wave", "Es un eco que nadie ha grabado.", "An echo nobody has recorded.", 1.2, 0.6)

# ---------------------------------------------------------------- RETRO 8 BITS
c = "retro"
P("retro_01", c, 0, "pixel", ["#FF1744", "#FF8A80", "#FFFFFF"], "", "Corazon Pixel", "Pixel Heart", "Una vida extra para ti.", "An extra life for you.", 1.0, 0.8, ".11..11./12211111/12111111/11111111/.111111./..1111../...11.../........")
P("retro_02", c, 0, "pixel", ["#FFD600", "#FFF59D", "#FF6F00"], "", "Moneda Pixel", "Pixel Coin", "Suena ding al tocarla.", "Goes ding when touched.", 0.95, 0.9, "..1111../.122221./12233221/12233221/12233221/12233221/.122221./..1111..")
P("retro_03", c, 0, "pixel", ["#D50000", "#FF8A80", "#2E7D32"], "", "Cerezas Pixel", "Pixel Cherries", "Dos puntos por pareja.", "Two points per pair.", 1.0, 0.8, "....3.../...3.3../..3...3./.11..11./1211.121/1111.111/.11...11/........")
P("retro_04", c, 0, "pixel", ["#76FF03", "#CCFF90", "#1B5E20"], "", "Slime Pixel", "Pixel Slime", "Blandito y pegajoso.", "Soft and sticky.", 1.0, 0.9, "......../...11.../..1111../.111111./.131131./11111111/11111111/.111111.")
P("retro_05", c, 0, "pixel", ["#FFEB3B", "#FFF9C4", "#FF9800"], "", "Estrella Pixel", "Pixel Star", "Te hace invencible durante diez segundos.", "Makes you invincible for ten seconds.", 1.0, 0.8, "...11.../...11.../11111111/.111111./..1111../.11..11./.1....1./........")
P("retro_06", c, 1, "pixel", ["#00E676", "#B9F6CA", "#FF1744"], "", "Invasor Pixel", "Pixel Invader", "Baja una fila cada vez.", "Drops down one row at a time.", 1.05, 1.0, "..1..1../...11.../..1111../.11..11./11111111/1.1111.1/1.1..1.1/...11...")
P("retro_07", c, 1, "pixel", ["#40C4FF", "#E1F5FE", "#212121"], "", "Fantasmita Pixel", "Pixel Ghost", "Persigue a quien no mira.", "Chases whoever isn't looking.", 1.05, 0.9, "..1111../.111111./12311231/12311231/11111111/11111111/11111111/11.11.11")
P("retro_08", c, 1, "pixel", ["#FFD54F", "#FFF8E1", "#5D4037"], "", "Llave Pixel", "Pixel Key", "Abre la puerta del siguiente nivel.", "Opens the door to the next level.", 1.0, 0.9, ".1111.../12..21../12..21../.1111.../..11..../..1133../..11..../..1133..")
P("retro_09", c, 1, "pixel", ["#B388FF", "#EDE7F6", "#7C4DFF"], "", "Pocion Pixel", "Pixel Potion", "Recarga una barra de vida.", "Refills a health bar.", 1.0, 0.9, "...33.../...11.../..1221../.122221./12222221/12222221/.111111./........")
P("retro_10", c, 2, "pixel", ["#CFD8DC", "#90A4AE", "#FFB300"], "", "Espada Pixel", "Pixel Sword", "Corta pixeles por la mitad.", "Cuts pixels in half.", 1.2, 1.2, ".......1/......11/.....11./1...11../.1.11.../..11..../.3311.../33......")
P("retro_11", c, 2, "pixel", ["#EF5350", "#FFCDD2", "#212121"], "", "Mando Pixel", "Pixel Joystick", "Cinco botones y ninguna instruccion.", "Five buttons and no instructions.", 1.2, 1.2, "...11.../..1221../...11.../...11.../...11.../.333333./33333333/33333333")
P("retro_12", c, 3, "pixel", ["#FFC107", "#FFECB3", "#E91E63"], "", "Corona Pixel", "Pixel Crown", "Rey del salon recreativo.", "King of the arcade.", 1.4, 1.4, "1..11..1/1.1111.1/11111111/12231322/11111111/22222222/......../........")
P("retro_13", c, 4, "pixel", ["#7C4DFF", "#B388FF", "#00E5FF"], "glitch", "Cartucho Glitch", "Glitch Cartridge", "Cargarlo es una aventura imprevisible.", "Loading it is an unpredictable adventure.", 1.3, 1.2, "11111111/12222221/12333321/12333321/12222221/11111111/1.1111.1/1.1111.1")

# ---------------------------------------------------------------- FANTASIA
c = "fantasy"
P("fantasy_01", c, 0, "bear", ["#FFFFFF", "#FFC6F0", "#B388FF"], "horns ears_point eyes smile", "Unicornio Mini", "Mini Unicorn", "Su cuerno es solo decorativo.", "Its horn is just for show.")
P("fantasy_02", c, 0, "drop", ["#7C4DFF", "#B388FF", "#E1BEE7"], "bubbles gloss", "Pocion Burbujeante", "Bubbling Potion", "No te la bebas, es para mirar.", "Don't drink it, just look.", 0.95, 0.9)
P("fantasy_03", c, 0, "star", ["#CE93D8", "#F3E5F5", "#FFEB3B"], "wand eyes smile", "Varita Estelar", "Star Wand", "Cumple deseos pequenos.", "Grants small wishes.", 1.0, 0.8)
P("fantasy_04", c, 0, "drop", ["#80CBC4", "#E0F2F1", "#FF7043"], "spots eyes smile", "Huevo de Dragon", "Dragon Egg", "Esta calentito al tacto.", "Warm to the touch.", 1.0, 1.0)
P("fantasy_05", c, 0, "cone", ["#E53935", "#FFCDD2", "#FFFFFF"], "spots eyes smile", "Hongo Magico", "Magic Mushroom", "Crece donde nadie lo espera.", "Grows where nobody expects it.", 1.0, 0.9)
P("fantasy_06", c, 1, "gem", ["#26C6DA", "#B2EBF2", "#006064"], "gloss", "Gema Encantada", "Enchanted Gem", "Guarda un hechizo muy pequeno.", "Holds a very small spell.", 1.0, 1.2)
P("fantasy_07", c, 1, "box", ["#1E88E5", "#BBDEFB", "#FFD54F"], "emblem eyes smile", "Escudo Heroico", "Heroic Shield", "Detiene golpes y cosquillas.", "Stops blows and tickles.", 1.1, 1.4)
P("fantasy_08", c, 1, "bear", ["#FFCA28", "#FFF8E1", "#6D4C41"], "wings beak ears_point eyes smile", "Grifo Bebe", "Baby Griffin", "Medio gato, medio aguila, todo ternura.", "Half cat, half eagle, all sweetness.", 1.1, 1.0)
P("fantasy_09", c, 1, "box", ["#6A1B9A", "#E1BEE7", "#FFD54F"], "emblem star_mark", "Libro Hechizado", "Haunted Spellbook", "Se lee solo cuando nadie mira.", "Reads itself when nobody is looking.", 1.0, 1.1)
P("fantasy_10", c, 2, "dino", ["#00C853", "#B9F6CA", "#1B5E20"], "wings horns eyes smile tail spikes", "Dragon Esmeralda", "Emerald Dragon", "Duerme sobre un monton de tesoros.", "Sleeps on a pile of treasures.", 1.4, 1.5)
P("fantasy_11", c, 2, "blob", ["#F8BBD0", "#FCE4EC", "#EC407A"], "wings glow eyes smile cheeks", "Hada Brillante", "Shiny Fairy", "Deja polvo de estrellas.", "Leaves stardust behind.", 1.0, 0.6)
P("fantasy_12", c, 3, "drop", ["#FF6D00", "#FFD180", "#D50000"], "flame wings crown eyes smile", "Fenix Chispa", "Spark Phoenix", "Renace cada vez que se pierde.", "Reborn every time it is lost.", 1.35, 1.1)
P("fantasy_13", c, 4, "gem", ["#FFD54F", "#FFFFFF", "#FF4081"], "crown gloss glow", "Corona Real", "Royal Crown", "Se dice que elige a su portador.", "They say it picks its wearer.", 1.3, 1.3)

# ---------------------------------------------------------------- VEHICULOS
c = "vehicles"
P("vehicles_01", c, 0, "car", ["#F44336", "#FFCDD2", "#212121"], "wheels windows", "Cochecito Rojo", "Little Red Car", "Siempre llega el primero.", "Always arrives first.", 1.0, 1.0)
P("vehicles_02", c, 0, "car", ["#FFB300", "#FFE082", "#212121"], "wheels bed", "Camion Volquete", "Dump Truck", "Carga mas ilusion que arena.", "Carries more joy than sand.", 1.1, 1.3)
P("vehicles_03", c, 0, "car", ["#42A5F5", "#BBDEFB", "#212121"], "wheels two", "Moto Veloz", "Speedy Bike", "Hace brum-brum muy bajito.", "Goes vroom-vroom very quietly.", 0.95, 0.8)
P("vehicles_04", c, 0, "tri", ["#FFFFFF", "#E3F2FD", "#90CAF9"], "folds", "Avion de Papel", "Paper Plane", "Vuela hasta donde alcance tu aliento.", "Flies as far as your breath goes.", 0.95, 0.5)
P("vehicles_05", c, 0, "blob", ["#FFEB3B", "#FFF59D", "#FF9800"], "beak eyes smile", "Barco Patito", "Duck Boat", "Navega por la banera.", "Sails across the bathtub.", 1.0, 0.8)
P("vehicles_06", c, 1, "car", ["#8BC34A", "#DCEDC8", "#212121"], "wheels windows wagon", "Tren Pitido", "Choo-Choo Train", "Silba antes de cada curva.", "Whistles before every curve.", 1.15, 1.3)
P("vehicles_07", c, 1, "capsule", ["#FFEB3B", "#FFF9C4", "#212121"], "windows propeller", "Submarino Amarillo", "Yellow Submarine", "Vive bajo el sofa.", "Lives under the couch.", 1.1, 1.2)
P("vehicles_08", c, 1, "drop", ["#E91E63", "#F8BBD0", "#795548"], "basket stripes", "Globo Aerostatico", "Hot Air Balloon", "Sube cuando se le acaban los problemas.", "Rises when problems run out.", 1.2, 0.7)
P("vehicles_09", c, 1, "disc", ["#FF7043", "#FFCCBC", "#37474F"], "rotor windows", "Helicoptero Aspas", "Whirly Helicopter", "Sus aspas cortan el aire y el aburrimiento.", "Its blades cut the air and boredom.", 1.1, 1.0)
P("vehicles_10", c, 2, "car", ["#7C4DFF", "#D1C4E9", "#212121"], "wheels windows flame spoiler", "Bolido Turbo", "Turbo Racer", "Cero a cien en un suspiro.", "Zero to sixty in a sigh.", 1.25, 1.3)
P("vehicles_11", c, 2, "rocket", ["#FFFFFF", "#29B6F6", "#FF5252"], "flame wings windows", "Lanzadera Jet", "Jet Shuttle", "Despega sin pedir permiso.", "Takes off without asking permission.", 1.3, 1.2)
P("vehicles_12", c, 3, "car", ["#FFD54F", "#FFF8E1", "#212121"], "wheels windows gloss crown", "Limusina Dorada", "Golden Limo", "Transporta solo premios importantes.", "Carries only important prizes.", 1.45, 1.6)
P("vehicles_13", c, 4, "disc", ["#00E5FF", "#E0F7FA", "#7C4DFF"], "dome lights glow", "Platillo Secreto", "Secret Saucer", "Nunca ha sido fotografiado.", "Never been photographed.", 1.3, 1.0)

# ---------------------------------------------------------------- MASCOTAS
c = "pets"
P("pets_01", c, 0, "bear", ["#D7A86E", "#FFF3E0", "#5D4037"], "ears_drop eyes smile tail snout", "Perrito Chispa", "Spark Puppy", "Mueve la cola por cualquier cosa.", "Wags his tail at anything.")
P("pets_02", c, 0, "bear", ["#BDBDBD", "#FFFFFF", "#212121"], "ears_point eyes smile whiskers socks", "Gatito Calcetin", "Sock Kitten", "Siempre pierde un calcetin.", "Always loses a sock.", 0.95, 0.8)
P("pets_03", c, 0, "ball", ["#FFCC80", "#FFF3E0", "#E65100"], "ears_round eyes smile cheeks wheel", "Hamster Rueda", "Wheel Hamster", "Corre mucho sin ir a ninguna parte.", "Runs a lot, goes nowhere.", 0.95, 0.8)
P("pets_04", c, 0, "blob", ["#64B5F6", "#BBDEFB", "#FFB300"], "beak wings eyes smile", "Pajarito Trino", "Tweet Bird", "Canta antes del amanecer.", "Sings before dawn.", 0.95, 0.7)
P("pets_05", c, 0, "fish", ["#FFC107", "#FFECB3", "#FF6F00"], "fins eyes smile", "Pececito Dorado", "Little Goldfish", "Cada vuelta a la pecera es una aventura.", "Every lap of the bowl is an adventure.", 0.95, 0.8)
P("pets_06", c, 1, "ball", ["#8BC34A", "#DCEDC8", "#33691E"], "shellmark eyes smile", "Tortuguita", "Little Tortoise", "Sin prisa, pero sin pausa.", "No rush, no pause.", 1.1, 1.2)
P("pets_07", c, 1, "bear", ["#FFFFFF", "#FFCDD2", "#F48FB1"], "ears_long eyes smile cheeks", "Conejillo Orejas", "Floppy Bunny", "Sus orejas escuchan hasta los suspiros.", "His ears hear even sighs.", 1.0, 0.9)
P("pets_08", c, 1, "blob", ["#E53935", "#76FF03", "#FFEB3B"], "beak wings tail eyes smile", "Loro Colores", "Rainbow Parrot", "Repite todo lo que escucha, con acento.", "Repeats everything it hears, with an accent.", 1.1, 0.9)
P("pets_09", c, 1, "ball", ["#8D6E63", "#D7CCC8", "#3E2723"], "spikes eyes smile snout", "Erizo Pincho", "Spike Hedgehog", "Pincha, pero con ternura.", "Prickly, but sweet.", 1.05, 1.0)
P("pets_10", c, 2, "bear", ["#78909C", "#ECEFF1", "#263238"], "ears_round eyes_patch tail smile", "Mapache Ladron", "Bandit Raccoon", "Roba abrazos y galletas.", "Steals hugs and cookies.", 1.2, 1.2)
P("pets_11", c, 2, "blob", ["#FFEB3B", "#FFF59D", "#FF6F00"], "beak eyes smile bow", "Pato de Goma", "Rubber Duck", "Escucha tus problemas y chilla.", "Listens to your problems and squeaks.", 1.2, 0.9)
P("pets_12", c, 3, "capsule", ["#FFFFFF", "#FFE082", "#FFB300"], "bone gloss crown", "Hueso Gigante de Oro", "Giant Golden Bone", "El premio que todo perro sueña.", "The prize every dog dreams of.", 1.4, 1.3)
P("pets_13", c, 4, "bear", ["#B39DDB", "#EDE7F6", "#4527A0"], "ears_point eyes smile whiskers glow tail", "Gato de Medianoche", "Midnight Cat", "Solo visita a quien duerme profundo.", "Only visits those who sleep deeply.", 1.15, 0.8)

# ---------------------------------------------------------------- FESTIVOS (season)
c = "festive"
P("festive_01", c, 0, "ball", ["#FF6D00", "#FFAB40", "#33691E"], "jack eyes smile", "Calabaza Sonriente", "Smiling Pumpkin", "Solo asusta a las palomitas.", "Only scares the popcorn.", 1.1, 1.1, season="halloween")
P("festive_02", c, 0, "blob", ["#FFFFFF", "#E0E0E0", "#212121"], "eyes smile cheeks", "Fantasma Sabana", "Sheet Ghost", "Sus buuus son de risa.", "His boos are laughter.", 1.0, 0.6, season="halloween")
P("festive_03", c, 0, "tri", ["#2E7D32", "#66BB6A", "#FFD54F"], "ornaments star_mark", "Arbol de Navidad", "Christmas Tree", "Brilla con luces diminutas.", "Glows with tiny lights.", 1.1, 0.9, season="xmas")
P("festive_04", c, 0, "ball", ["#FFFFFF", "#E3F2FD", "#FF7043"], "snow eyes smile scarf", "Muneco de Nieve", "Snowman", "Odia el verano, ama los abrazos.", "Hates summer, loves hugs.", 1.1, 1.0, season="xmas")
P("festive_05", c, 0, "box", ["#E53935", "#FFCDD2", "#FFD54F"], "ribbon bow", "Regalo Sorpresa", "Surprise Gift", "Dentro hay otro regalo.", "Inside there's another gift.", 1.05, 1.0)
P("festive_06", c, 1, "heart", ["#FF4081", "#F8BBD0", "#FFFFFF"], "wings eyes smile cheeks", "Corazon Cupido", "Cupid Heart", "Apunta bien y sonrie mejor.", "Aims well and smiles better.", 1.05, 0.8, season="valentine")
P("festive_07", c, 1, "drop", ["#F48FB1", "#FFF59D", "#81D4FA"], "stripes eyes smile", "Huevo de Pascua", "Easter Egg", "Escondido en el mejor sitio.", "Hidden in the best spot.", 1.0, 0.9, season="spring")
P("festive_08", c, 1, "disc", ["#E91E63", "#FFFFFF", "#FFEB3B"], "swirl stick", "Piruleta Espiral", "Spiral Lollipop", "Dulce por dentro y por fuera.", "Sweet inside and out.", 1.0, 0.8)
P("festive_09", c, 1, "blob", ["#6A1B9A", "#CE93D8", "#FFB300"], "wings eyes smile cheeks", "Murcielago Dulce", "Sweet Bat", "Vuela buscando caramelos.", "Flies in search of candy.", 1.0, 0.7, season="halloween")
P("festive_10", c, 2, "cup", ["#FFAB91", "#FFF3E0", "#E53935"], "candles eyes smile cheeks", "Pastel de Cumpleanos", "Birthday Cake", "Hace falta soplar muy fuerte.", "You have to blow very hard.", 1.3, 1.2)
P("festive_11", c, 2, "star", ["#FFEB3B", "#FFF59D", "#FF6F00"], "gloss eyes smile", "Estrella Navidena", "Christmas Star", "Corona el arbol mas alto.", "Crowns the tallest tree.", 1.2, 0.9, season="xmas")
P("festive_12", c, 3, "cone", ["#E040FB", "#FFEB3B", "#00E5FF"], "confetti stars eyes smile gloss", "Sombrero de Fiesta Dorado", "Golden Party Hat", "Convierte cualquier dia en una fiesta.", "Turns any day into a party.", 1.35, 1.0)
P("festive_13", c, 4, "star", ["#FF1744", "#FFEA00", "#00E5FF"], "burst glow", "Fuegos Artificiales", "Fireworks", "Explotan de alegria una sola vez.", "Burst with joy just once.", 1.3, 0.9)

# ---------------------------------------------------------------- MAQUINAS
MACHINES = [
    {
        "id": "m_plush", "name_es": "Parque Peluche", "name_en": "Plush Park",
        "desc_es": "La maquina clasica: peluches y mascotas, perfecta para aprender.",
        "desc_en": "The classic machine: plushies and pets, perfect for learning.",
        "cols": ["plush", "pets"], "rw": [58, 28, 10, 3, 1], "count": 30, "w": 100, "d": 80, "h": 88, "hole": 0.26,
        "grav": 1.0, "fric": 1.0, "bounce": 0.25, "grip": 1.0, "time": 25, "comp": 4, "level": 1, "cost": 0,
        "coinMul": 1.0, "cab": "#E91E63", "neon": "#FF80AB", "bg": "#2A1033",
        "music": {"tempo": 112, "root": 60, "scale": "major", "seed": 3, "wave": "square"},
    },
    {
        "id": "m_orbit", "name_es": "Arcade Orbital", "name_en": "Orbit Arcade",
        "desc_es": "Gravedad ligera: los premios flotan y rebotan por el espacio.",
        "desc_en": "Low gravity: prizes float and bounce through space.",
        "cols": ["space", "robots"], "rw": [52, 30, 12, 5, 1], "count": 30, "w": 104, "d": 84, "h": 90, "hole": 0.25,
        "grav": 0.55, "fric": 0.8, "bounce": 0.5, "grip": 0.95, "time": 22, "comp": 4, "level": 3, "cost": 300,
        "coinMul": 1.2, "cab": "#3F51B5", "neon": "#00E5FF", "bg": "#0B1030",
        "music": {"tempo": 124, "root": 57, "scale": "minor", "seed": 11, "wave": "saw"},
    },
    {
        "id": "m_coral", "name_es": "Cabana Coral", "name_en": "Coral Cabin",
        "desc_es": "Fondo marino resbaladizo: cuesta agarrar, pero el premio es mejor.",
        "desc_en": "Slippery sea floor: hard to grip, but the prizes are better.",
        "cols": ["ocean", "kawaii"], "rw": [50, 30, 14, 5, 1], "count": 32, "w": 100, "d": 84, "h": 88, "hole": 0.26,
        "grav": 0.8, "fric": 0.55, "bounce": 0.3, "grip": 0.9, "time": 24, "comp": 3, "level": 5, "cost": 600,
        "coinMul": 1.3, "cab": "#00ACC1", "neon": "#84FFFF", "bg": "#04243A",
        "music": {"tempo": 96, "root": 62, "scale": "pentatonic", "seed": 21, "wave": "triangle"},
    },
    {
        "id": "m_kitchen", "name_es": "Cocina Kawaii", "name_en": "Kawaii Kitchen",
        "desc_es": "Dulces, comida y premios de fiesta. Premios muy blanditos.",
        "desc_en": "Sweets, food, and party prizes. Very squishy prizes.",
        "cols": ["kawaii", "festive", "sweets"], "rw": [50, 30, 14, 5, 1], "count": 34, "w": 108, "d": 84, "h": 88, "hole": 0.24,
        "grav": 1.0, "fric": 1.2, "bounce": 0.15, "grip": 1.05, "time": 24, "comp": 4, "level": 7, "cost": 900,
        "coinMul": 1.3, "cab": "#FF7043", "neon": "#FFD180", "bg": "#33180F",
        "music": {"tempo": 128, "root": 65, "scale": "major", "seed": 33, "wave": "square"},
    },
    {
        "id": "m_dino", "name_es": "Dino Carrera", "name_en": "Dino Dash",
        "desc_es": "Premios pesados y gordotes: necesitas una garra con fuerza.",
        "desc_en": "Heavy, chunky prizes: you need a strong claw.",
        "cols": ["dino", "fantasy"], "rw": [48, 30, 15, 6, 1], "count": 28, "w": 108, "d": 88, "h": 92, "hole": 0.24,
        "grav": 1.2, "fric": 1.1, "bounce": 0.2, "grip": 0.85, "time": 22, "comp": 3, "level": 9, "cost": 1300,
        "coinMul": 1.5, "cab": "#689F38", "neon": "#CCFF90", "bg": "#142509",
        "music": {"tempo": 104, "root": 55, "scale": "minor", "seed": 45, "wave": "pulse"},
    },
    {
        "id": "m_synth", "name_es": "Estudio Sinte", "name_en": "Synth Studio",
        "desc_es": "Musica electronica y retro 8 bits. Ritmo rapido, tiempo justo.",
        "desc_en": "Electronic music and retro 8-bit. Fast beat, tight time.",
        "cols": ["music", "retro"], "rw": [46, 30, 16, 7, 1], "count": 32, "w": 104, "d": 84, "h": 90, "hole": 0.24,
        "grav": 1.0, "fric": 0.9, "bounce": 0.35, "grip": 0.9, "time": 18, "comp": 3, "level": 12, "cost": 1800,
        "coinMul": 1.6, "cab": "#9C27B0", "neon": "#EA80FC", "bg": "#1A0A2E",
        "music": {"tempo": 138, "root": 60, "scale": "dorian", "seed": 57, "wave": "saw"},
    },
    {
        "id": "m_garage", "name_es": "Garaje Turbo", "name_en": "Turbo Garage",
        "desc_es": "Vehiculos y robots. Suelo pulido: todo se desliza.",
        "desc_en": "Vehicles and robots. Polished floor: everything slides.",
        "cols": ["vehicles", "robots"], "rw": [44, 30, 17, 8, 1], "count": 32, "w": 110, "d": 88, "h": 90, "hole": 0.23,
        "grav": 1.1, "fric": 0.5, "bounce": 0.3, "grip": 0.85, "time": 20, "comp": 3, "level": 15, "cost": 2500,
        "coinMul": 1.8, "cab": "#F44336", "neon": "#FFAB91", "bg": "#2A0E0E",
        "music": {"tempo": 142, "root": 52, "scale": "minor", "seed": 69, "wave": "pulse"},
    },
    {
        "id": "m_farm", "name_es": "Granja Feliz", "name_en": "Happy Farm",
        "desc_es": "Animales de granja y bichitos sobre paja: casi no rebotan.",
        "desc_en": "Farm animals and critters on straw: they barely bounce.",
        "cols": ["farm", "bugs"], "rw": [56, 28, 11, 4, 1], "count": 30, "w": 100, "d": 80, "h": 88, "hole": 0.27,
        "grav": 1.0, "fric": 1.3, "bounce": 0.1, "grip": 1.05, "time": 26, "comp": 4, "level": 2, "cost": 200,
        "coinMul": 1.1, "cab": "#8D6E63", "neon": "#FFCC80", "bg": "#2B1B0A",
        "music": {"tempo": 100, "root": 60, "scale": "major", "seed": 93, "wave": "square"},
    },
    {
        "id": "m_safari", "name_es": "Safari Salvaje", "name_en": "Wild Safari",
        "desc_es": "Fieras y bichos de la sabana. Premios grandes y algo resbaladizos.",
        "desc_en": "Savanna beasts and bugs. Big, slightly slippery prizes.",
        "cols": ["safari", "bugs"], "rw": [50, 30, 14, 5, 1], "count": 30, "w": 106, "d": 84, "h": 90, "hole": 0.25,
        "grav": 0.9, "fric": 0.9, "bounce": 0.3, "grip": 0.9, "time": 23, "comp": 4, "level": 6, "cost": 750,
        "coinMul": 1.25, "cab": "#F9A825", "neon": "#FFF176", "bg": "#2B2208",
        "music": {"tempo": 108, "root": 55, "scale": "pentatonic", "seed": 105, "wave": "triangle"},
    },
    {
        "id": "m_garden", "name_es": "Jardín Secreto", "name_en": "Secret Garden",
        "desc_es": "Flores, frutas y dulces. Suelo suave que amortigua los premios.",
        "desc_en": "Flowers, fruit and sweets. A soft floor that cushions the prizes.",
        "cols": ["garden", "sweets"], "rw": [50, 30, 14, 5, 1], "count": 32, "w": 104, "d": 84, "h": 88, "hole": 0.25,
        "grav": 0.85, "fric": 1.1, "bounce": 0.2, "grip": 1.0, "time": 24, "comp": 4, "level": 10, "cost": 1200,
        "coinMul": 1.4, "cab": "#66BB6A", "neon": "#E6EE9C", "bg": "#10240F",
        "music": {"tempo": 92, "root": 64, "scale": "major", "seed": 111, "wave": "triangle"},
    },
    {
        "id": "m_arena", "name_es": "Arena Deportiva", "name_en": "Sports Arena",
        "desc_es": "Pelotas y trofeos: premios muy rebotones y tiempo ajustado.",
        "desc_en": "Balls and trophies: very bouncy prizes and tight time.",
        "cols": ["sports", "vehicles"], "rw": [46, 30, 16, 7, 1], "count": 32, "w": 108, "d": 86, "h": 90, "hole": 0.24,
        "grav": 1.0, "fric": 0.7, "bounce": 0.55, "grip": 0.9, "time": 20, "comp": 3, "level": 13, "cost": 2000,
        "coinMul": 1.7, "cab": "#2E7D32", "neon": "#B9F6CA", "bg": "#07200E",
        "music": {"tempo": 132, "root": 62, "scale": "major", "seed": 117, "wave": "pulse"},
    },
    {
        "id": "m_lab", "name_es": "Laboratorio Monstruo", "name_en": "Monster Lab",
        "desc_es": "Monstruitos y gadgets raros. Gravedad cambiante y poca paciencia.",
        "desc_en": "Little monsters and odd gadgets. Shifty gravity and little patience.",
        "cols": ["monsters", "tech"], "rw": [44, 30, 17, 8, 1], "count": 32, "w": 110, "d": 88, "h": 90, "hole": 0.23,
        "grav": 1.15, "fric": 0.9, "bounce": 0.35, "grip": 0.85, "time": 20, "comp": 3, "level": 16, "cost": 2800,
        "coinMul": 1.9, "cab": "#00897B", "neon": "#64FFDA", "bg": "#04201C",
        "music": {"tempo": 120, "root": 53, "scale": "minor", "seed": 129, "wave": "saw"},
    },
    {
        "id": "m_vault", "name_es": "Camara Mitica", "name_en": "Mythic Vault",
        "desc_es": "La maquina final: mas legendarios, hueco pequeno y mucha paciencia.",
        "desc_en": "The final machine: more legendaries, a small hole, and lots of patience.",
        "cols": ["fantasy", "space", "dino", "plush", "ocean"], "rw": [30, 30, 24, 14, 2], "count": 34, "w": 112, "d": 90, "h": 94, "hole": 0.2,
        "grav": 1.0, "fric": 0.9, "bounce": 0.3, "grip": 0.8, "time": 20, "comp": 3, "level": 20, "cost": 4000,
        "coinMul": 2.2, "cab": "#FFB300", "neon": "#FFE57F", "bg": "#2B2008",
        "music": {"tempo": 90, "root": 57, "scale": "harmonic", "seed": 81, "wave": "triangle"},
    },
]


ACC = {
    "Bambu": "Bambú", "Dormilon": "Dormilón", "Algodon": "Algodón", "Satelite": "Satélite", "Jugueton": "Juguetón",
    "Constelacion": "Constelación", "Delfin": "Delfín", "Saltarin": "Saltarín", "Bebe": "Bebé",
    "Te": "Té", "Cosmico": "Cósmico", "Robotin": "Robotín", "Mecanico": "Mecánico", "Pterodactilo": "Pterodáctilo",
    "Corazon": "Corazón", "Pocion": "Poción", "Dragon": "Dragón", "Fenix": "Fénix", "Camion": "Camión",
    "Avion": "Avión", "Helicoptero": "Helicóptero", "Aerostatico": "Aerostático", "Hamster": "Hámster",
    "Ladron": "Ladrón", "Muneco": "Muñeco", "Cumpleanos": "Cumpleaños", "Navidena": "Navideña", "Murcielago": "Murciélago",
    "Electrica": "Eléctrica", "Magico": "Mágico", "Oceano": "Océano", "Musica": "Música", "Vehiculos": "Vehículos",
    "Camara": "Cámara", "Cabana": "Cabaña", "Mitica": "Mítica",
}


def accent(s):
    return " ".join(ACC.get(w, w) for w in s.split(" "))

def main():
    os.makedirs(OUT, exist_ok=True)
    from extra_prizes import generate
    PRIZES.extend(generate(list(PRIZES)))
    assert len(PRIZES) == 500, len(PRIZES)
    import shape_overrides   # formas nuevas dibujadas por datos (tools/prize_shapes)
    for p in PRIZES:
        shape_overrides.apply(p)
    names = [p['name_en'] for p in PRIZES]
    nes = [p['name_es'] for p in PRIZES]
    dup = {n for n in names if names.count(n) > 1} | {n for n in nes if nes.count(n) > 1}
    assert not dup, dup
    ids = [p["id"] for p in PRIZES]
    assert len(set(ids)) == len(ids)
    cols = {c[0] for c in COLLECTIONS}
    assert all(p["c"] in cols for p in PRIZES)
    for p in PRIZES:
        assert len(p["col"]) == 3 and p["shape"], p["id"]
        if p["shape"] == "pixel":
            rows = p["px"].split("/")
            assert all(len(r) == len(rows) for r in rows), p["id"]
    for p in PRIZES:
        p["name_es"] = accent(p["name_es"]); p["desc_es"] = accent(p["desc_es"])
    for m in MACHINES:
        m["name_es"] = accent(m["name_es"])
    COLS = [(a, accent(b), c, d) for a, b, c, d in COLLECTIONS]
    out = {
        "collections.json": [{"id": a, "name_es": b, "name_en": c, "color": d} for a, b, c, d in COLS],
        "prizes.json": PRIZES,
        "machines.json": MACHINES,
    }
    for name, data in out.items():
        with open(os.path.join(OUT, name), "w", encoding="utf-8", newline="\n") as f:
            json.dump(data, f, ensure_ascii=False, indent=1)
    print("OK:", len(PRIZES), "premios,", len(COLLECTIONS), "colecciones,", len(MACHINES), "maquinas")


if __name__ == "__main__":
    main()
