"""Premios extra (hasta 500). Cada uno se define a mano con la forma y los rasgos que corresponden a su nombre.
Formato de linea: forma|rasgos|color1 color2 color3|nombre ES|nombre EN[|season]   (colores sin '#').
Los premios de forma 'pixel' llevan el sprite 8x8 como 6o campo (1,2,3 = tonos; '.' vacio) y season como 7o.
Rarezas por posicion: 12 por coleccion antigua (5 comunes, 4 raros, 2 epicos, 1 legendario) y 25 por coleccion nueva
(10, 8, 4, 2 y 1 secreto). Se importa desde make_content.py."""

RARITY12 = [0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 2, 3]
RARITY25 = [0] * 10 + [1] * 8 + [2] * 4 + [3] * 2 + [4]

DATA = {
"plush": """
bear|ears_round eyes smile snout|E0A030 FFE0A0 8D5A1B|Osito Miel|Honey Bear
bear|ears_long eyes smile cheeks|FF8FA3 FFD0DA E53950|Conejo Fresa|Strawberry Bunny
bear|ears_point eyes smile whiskers|B8C4FF E8ECFF FFE082|Gatita Luna|Moon Kitten
bear|ears_drop eyes smile snout tail|D9A25F F5DDB8 8A5A2B|Perrito Churro|Churro Pup
bear|ears_round eyes_patch smile cheeks|FFFFFF F5F5F5 2B2B33|Panda Perezoso|Lazy Panda
bear|ears_point eyes smile tail snout cheeks|D2691E FFF1DC 8A3F10|Zorro Canela|Cinnamon Fox
bear|ears_round eyes smile snout|8FD6C0 DFF7EE 2F6F5E|Koala Menta|Mint Koala
bear|mane eyes smile snout|F7B84B FFE3A0 FF8A3D|León Dulce|Sweet Lion
cloud|eyes smile cheeks|DDEBFF FFFFFF FF9EB5|Oveja Nube|Cloud Lamb
bear|horns mane ears_point eyes smile cheeks rainbow|FFFFFF FFD6F0 B388FF|Unicornio Aurora|Aurora Unicorn
dino|wings horns eyes smile tail spikes|FF7043 FFCCBC FFD54F|Dragón Brasa|Ember Dragon
bear|ears_round eyes smile glow halo|5C6BC0 C5CAE9 FFEB3B|Oso Estelar|Star Bear
""",
"space": """
rocket|flame windows wings|FFAB40 FFF3E0 D84315|Cohete Turbo|Turbo Rocket
moon|eyes smile|CFD8FF 9FA8DA 5C6BC0|Luna Bostezo|Yawning Moon
ball|ring eyes smile|E6C07B FFE9B0 8D6E63|Saturno Bebé|Baby Saturn
drop|flame eyes smile|F48FB1 FFE0EC AD1457|Cometa Rosa|Pink Comet
box|antenna panels|CFD8DC 4FC3F7 37474F|Satélite Curioso|Curious Satellite
blob|antenna eyes_big smile|B388FF E1D5FF 4527A0|Alien Gelatina|Jelly Alien
ball|visor star_mark|FFFFFF 90CAF9 FF7043|Cosmonauta Mini|Mini Cosmonaut
star|eyes smile glow|FFD54F FFF59D FF8F00|Estrella Bailarina|Dancing Star
ball|rays eyes smile cheeks|FFB300 FFE082 E65100|Sol Dormilón|Sleepy Sun
ball|ring stripes eyes smile gloss|FF4081 FFC1E3 7C4DFF|Planeta Gominola|Gummy Planet
disc|dome antenna lights glow|90A4AE 76FF03 263238|Platillo Estelar|Star Saucer
disc|swirl gloss glow|7C4DFF E040FB 00E5FF|Galaxia Espiral|Spiral Galaxy
""",
"ocean": """
fish|eyes smile fins spots|4FC3F7 B3E5FC 0277BD|Pez Burbuja|Bubble Fish
blob|tentacles eyes smile glow|CE93D8 F3E5F5 6A1B9A|Medusa Lunar|Moon Jellyfish
drop|fins eyes smile spots|FF8A65 FFCCBC D84315|Caballito Coral|Coral Seahorse
blob|claws eyes smile|EF5350 FFCDD2 B71C1C|Langosta Bailona|Dancing Lobster
blob|tentacles eyes smile|455A64 90A4AE 263238|Pulpo Tinta|Ink Octopus
fish|eyes smile fins|64B5F6 E3F2FD 1565C0|Delfín Saltarín|Leaping Dolphin
ball|shellmark eyes smile|26A69A B2DFDB 00695C|Tortuga Lenta|Slow Turtle
drop|fins eyes smile cheeks|5C9DFF DCEBFF 1A4FA0|Ballena Sonriente|Smiling Whale
fish|eyes smile fins spots|90A4AE ECEFF1 455A64|Tiburón Gominola|Gummy Shark
fish|eyes smile fins stripes|80DEEA F8BBD0 AB47BC|Sirena Perla|Pearl Mermaid
blob|tentacles eyes_big spikes|7E57C2 D1C4E9 311B92|Kraken Pequeño|Tiny Kraken
ball|gloss glow eyes smile|FFFFFF E1F5FE B39DDB|Perla Gigante|Giant Pearl
""",
"kawaii": """
disc|sprinkles hole eyes smile|E0A56B 8D4B2F FFEB3B|Donut Sonrisa|Smile Donut
capsule|eyes smile cheeks stripes|FFFFFF FF8A65 263238|Sushi Gatito|Kitty Sushi
cone|sprinkles eyes smile cheeks|A8E6CF FFD3B6 FF8B94|Helado Pastel|Pastel Ice Cream
cup|eyes smile cheeks sprinkles|90CAF9 FFFFFF FF4081|Cupcake Brillo|Sparkle Cupcake
tri|eyes smile cheeks spots|FFCA28 FFF59D E65100|Nacho Sonrisa|Smiling Nacho
cup|steam eyes smile cheeks|FFFFFF D7A86E 6D4C41|Taza Espuma|Foam Cup
disc|sprinkles eyes smile|D9A066 5D4037 FFFFFF|Galleta Chispas|Chip Cookie
cup|eyes smile cheeks pearls|FFE0B2 FF5252 B71C1C|Tarta Fresita|Berry Tart
cup|pearls eyes smile cheeks|BCAAA4 EFEBE9 5D4037|Boba Chocolate|Choco Boba
disc|eyes smile cheeks gloss|FFFFFF FFC107 FFB300|Huevo Frito Feliz|Happy Fried Egg
tri|eyes smile cheeks spots|FF5252 66BB6A 212121|Sandía Rebanada|Watermelon Slice
cup|crown candles eyes smile cheeks rainbow|FFD54F FFF3E0 FF6E40|Banquete Mini|Mini Feast
""",
"robots": """
robot|gears eyes_big antenna|B0BEC5 FFB300 455A64|Robot Tuerca|Nut Robot
box|antenna eyes_big smile|90CAF9 E3F2FD 1565C0|Cubito Bip|Beep Cube
disc|propellers eyes_big lights|CFD8DC 69F0AE 37474F|Dron Amigo|Friendly Drone
capsule|eyes_big smile stripes|66BB6A C8E6C9 1B5E20|Latita Reciclada|Recycled Can
robot|antenna screen eyes_big|FFAB91 FFE0B2 BF360C|Robot Antena|Antenna Robot
robot|visor gears antenna|7986CB C5CAE9 283593|Mecano Alegre|Cheerful Mecha
box|panels slots eyes_big|263238 69F0AE 00BFA5|Chip Veloz|Fast Chip
robot|halo screen eyes_big gloss|ECEFF1 80D8FF 455A64|Androide Nube|Cloud Android
box|slots eyes_big smile|42A5F5 FFEB3B 0D47A1|Robot Cartero|Mail Robot
robot|visor horns gears gloss|FFC107 FFF8E1 FF6F00|Centinela Dorado|Golden Sentinel
robot|visor bolt gears antenna|1976D2 90CAF9 0D47A1|Titán Cobalto|Cobalt Titan
robot|halo visor glitch gloss|212121 7C4DFF FFD600|Robot Eclipse|Eclipse Robot
""",
"dino": """
dino|eyes smile tail spikes|66BB6A C8E6C9 33691E|Tiranito Verde|Green Tyrant
dino|eyes smile horns tail|42A5F5 BBDEFB 1565C0|Tricera Azul|Blue Trike
dino|eyes smile spikes tail|F06292 FFC1E3 AD1457|Estegosaurio Flor|Flower Stego
dino|eyes smile tail feathers|FF8A65 FFE0B2 BF360C|Raptor Veloz|Swift Raptor
drop|stripes eyes smile|C5E1A5 FFF9C4 689F38|Huevo Rayado|Striped Egg
dino|eyes smile longneck tail|9CCC65 DCEDC8 558B2F|Braqui Largo|Long Brachi
dino|wings beak eyes smile|90CAF9 E3F2FD 1976D2|Ptero Nube|Cloud Ptero
dino|eyes armor spikes tail|8D6E63 D7CCC8 4E342E|Anquilo Casco|Helmet Anky
dino|bones eyes tail spikes|EFEBE9 BCAAA4 6D4C41|Dino Fósil|Fossil Dino
dino|sail eyes smile tail|26A69A B2DFDB 004D40|Espino Vela|Sail Spino
dino|crown gloss eyes smile tail spikes|FFD54F FFF8E1 FF8F00|Rex Dorado|Golden Rex
dino|wings gloss eyes smile tail spikes|5C6BC0 B39DDB FFEB3B|Dino Cósmico|Cosmic Dino
""",
"music": """
ball|note eyes smile|CE93D8 F3E5F5 6A1B9A|Corchea Bailona|Dancing Eighth
disc|drumhead eyes smile|EF5350 FFCDD2 B71C1C|Bombo Pum|Boom Drum
ball|headphones eyes smile|29B6F6 B3E5FC 01579B|Casco Beat|Beat Headphones
box|keys knobs|ECEFF1 FF4081 263238|Pianito Mini|Mini Keys
disc|drumhead eyes smile glow|FFB74D FFE0B2 E65100|Pandereta Feliz|Happy Tambourine
capsule|strings eyes smile|FFB74D FFE0B2 6D4C41|Ukelele Dulce|Sweet Ukulele
disc|grooves hole gloss|263238 FF4081 FFFFFF|Disco Pop|Pop Record
box|knobs keys gloss|311B92 00E5FF FF4081|Sinte Neón|Neon Synth
cone|stars eyes smile gloss|FFD54F FFF59D FF8F00|Trompeta Sol|Sun Trumpet
box|knobs eyes_big smile|37474F E040FB 76FF03|Altavoz Latido|Heartbeat Speaker
capsule|strings eyes smile gloss|FF8A65 FFE0B2 4E342E|Violín Aurora|Aurora Violin
box|keys crown gloss|1A237E FFFFFF FFD54F|Piano Estelar|Starry Piano
""",
"fantasy": """
blob|wings glow eyes smile cheeks|F8BBD0 FFF59D FF4081|Hada Chispa|Spark Fairy
cone|eyes smile cheeks|E53935 ECEFF1 FFD54F|Gnomo Barbudo|Bearded Gnome
drop|bubbles gloss|9C27B0 E1BEE7 FFEB3B|Elixir Violeta|Violet Elixir
star|wand gloss glow|80DEEA E0F7FA 00ACC1|Cetro de Hielo|Ice Scepter
bear|ears_point leaf eyes smile cheeks|66BB6A C8E6C9 2E7D32|Duende Trébol|Clover Elf
drop|flame wings eyes smile|90A4AE ECEFF1 FF7043|Fénix Ceniza|Ash Phoenix
bear|wings ears_point eyes smile mane|FFFFFF BBDEFB 64B5F6|Pegaso Nube|Cloud Pegasus
gem|gloss glow|B388FF E1D5FF 7C4DFF|Cristal Místico|Mystic Crystal
cone|eyes smile cheeks stars|7E57C2 D1C4E9 FFD54F|Bruja Dulce|Sweet Witch
dino|wings horns eyes smile tail spikes gloss|1E88E5 BBDEFB FFD54F|Dragón Zafiro|Sapphire Dragon
blob|crown wings eyes smile cheeks glow|F48FB1 FFE0EC 7C4DFF|Reina Aurora|Aurora Queen
cone|stars eyes smile gloss|3949AB 9FA8DA FFD54F|Mago Estelar|Star Wizard
""",
"vehicles": """
car|wheels windows|42A5F5 BBDEFB 263238|Cochecito Azul|Little Blue Car
car|wheels two|FFCA28 FFF59D 263238|Scooter Chispa|Spark Scooter
car|wheels windows|FFC107 FFF3E0 263238|Autobús Feliz|Happy Bus
car|wheels windows|66BB6A C8E6C9 33691E|Tractor Verde|Green Tractor
car|wheels windows wagon|EF5350 FFCDD2 263238|Tranvía Roja|Red Tram
rocket|windows wings flame|FF9800 FFE0B2 1976D2|Avioneta Naranja|Orange Plane
tri|folds eyes smile|FFFFFF 90CAF9 1565C0|Velero Alegre|Happy Sailboat
car|bed wheels windows|F8BBD0 FFFFFF E91E63|Camión Helado|Ice Cream Truck
car|wheels windows spoiler|FFD600 FFF59D 263238|Taxi Amarillo|Yellow Taxi
car|wheels windows flame spoiler|7C4DFF D1C4FF 00E5FF|Bólido Cometa|Comet Racer
rocket|flame wings windows|1A237E 7986CB FFEB3B|Nave Cometa|Comet Ship
capsule|windows propeller gloss|FFC107 FFF8E1 6D4C41|Zepelín Dorado|Golden Zeppelin
""",
"pets": """
bear|ears_drop eyes_patch smile snout tail|FFFFFF 8D6E63 3E2723|Cachorro Manchas|Spotty Pup
bear|ears_point eyes smile whiskers tail|FFB74D FFE0B2 E53935|Gatito Lana|Yarn Kitten
blob|beak wings eyes smile|FFEB3B FFF59D FF9800|Canario Feliz|Happy Canary
ball|ears_round eyes smile cheeks snout|FFCC80 FFF3E0 8D6E63|Cobaya Bola|Ball Guinea Pig
ball|shellmark eyes smile|AED581 F1F8E9 558B2F|Caracol Verde|Green Snail
blob|beak wings eyes smile|FFEE58 FFF9C4 FB8C00|Pollito Dorado|Golden Chick
fish|eyes smile fins stripes|FF7043 FFFFFF 212121|Pez Payaso|Clownfish
blob|beak wings tail eyes smile|29B6F6 FFF59D 0277BD|Periquito Azul|Blue Budgie
bear|ears_round eyes smile tail cheeks|A1887F FFE0B2 5D4037|Ardilla Nuez|Nut Squirrel
bear|ears_drop eyes smile snout tail|A1662F D7A86E 4E342E|Perro Salchicha|Sausage Dog
bear|ears_point eyes smile whiskers glow halo|5C6BC0 C5CAE9 FFEB3B|Gato Estelar|Star Cat
bear|ears_drop eyes smile snout tail glow halo|FFD54F FFF8E1 FF8F00|Perro Dorado|Golden Dog
""",
"festive": """
box|ribbon bow|43A047 C8E6C9 FFD54F|Regalo Verde|Green Gift|
blob|beak wings eyes smile cheeks|37474F FFFFFF FF9800|Pingüino Navideño|Christmas Penguin|xmas
bear|ears_point eyes smile whiskers tail|37474F B0BEC5 FF9800|Gato Negro|Black Cat|halloween
ball|gloss star_mark|FFD54F FFF59D E53935|Cascabel Navideño|Jingle Bell|xmas
heart|eyes smile cheeks|6D4C41 BCAAA4 FF4081|Corazón de Chocolate|Chocolate Heart|valentine
bear|ears_long eyes smile cheeks bow|FFFFFF F8BBD0 81D4FA|Conejo de Pascua|Easter Bunny|spring
drop|gloss eyes smile|FF4081 FFC1E3 FFFFFF|Globo Fiesta|Party Balloon|
cone|gloss eyes smile|FFD54F FFF8E1 FF8F00|Campana Dorada|Golden Bell|
star|eyes smile spots|FF9800 FFEB3B 7C4DFF|Piñata Alegre|Happy Piñata|
rocket|flame star_mark|E91E63 FFEB3B 00E5FF|Cohete de Fiesta|Party Rocket|
bear|wings halo eyes smile cheeks|FFFFFF FFF59D FFD54F|Ángel de Navidad|Christmas Angel|xmas
car|bed gloss crown|C62828 FFD54F 2E7D32|Trineo Mágico|Magic Sleigh|xmas
""",
# ------------------------------------------------------------------ colecciones nuevas (25 cada una)
"sweets": """
drop|gloss eyes smile cheeks|FF4081 FFC1E3 FFFFFF|Caramelo Fresa|Strawberry Candy
disc|swirl stick|7C4DFF FFFFFF FF4081|Piruleta Arcoíris|Rainbow Lollipop
bear|ears_round eyes smile cheeks gloss|FF5252 FFCDD2 B71C1C|Gominola Osito|Gummy Bear
box|bite eyes smile cheeks|6D4C41 A1887F FFD54F|Chocolatina|Chocolate Bar
cone|eyes smile cheeks sprinkles|E0B070 FFF3D6 8D5A2B|Barquillo Crujiente|Crispy Wafer
ball|gloss eyes smile cheeks|8E24AA E1BEE7 FFD54F|Bombón Brillante|Shiny Bonbon
cup|eyes smile cheeks sprinkles|FFE0B2 FFFFFF E91E63|Magdalena Vainilla|Vanilla Muffin
ball|gloss eyes smile cheeks|F48FB1 FCE4EC AD1457|Chicle Globo|Bubble Gum
cloud|eyes smile cheeks|F8BBD0 B3E5FC FF80AB|Algodón de Azúcar|Cotton Candy
disc|swirl eyes smile|FFFFFF 69F0AE 00C853|Caramelo Menta|Mint Candy
box|eyes smile cheeks|FFC107 FFE082 8D5A2B|Gofre Dorado|Golden Waffle
cone|eyes smile cheeks|FFD180 FFF3E0 6D4C41|Flan Tembloroso|Wobbly Flan
capsule|stripes eyes smile cheeks|D9A066 FFE0B2 8D5A2B|Churro Feliz|Happy Churro
cone|sprinkles eyes smile cheeks|FF8FA3 FFE0B2 6D4C41|Helado Triple|Triple Scoop
tri|eyes smile cheeks|FFE082 FFF8E1 E53935|Tarta de Queso|Cheesecake Slice
star|gloss eyes smile|FFD54F FFF59D FF6F00|Caramelo Estrella|Star Candy
disc|eyes smile gloss|F8BBD0 FFFFFF F48FB1|Macaron Rosa|Pink Macaron
cup|rainbow eyes smile cheeks|FFF59D FFFFFF FF5252|Bizcocho Arcoíris|Rainbow Sponge
cup|candles crown eyes smile cheeks|FFFFFF F8BBD0 FFD54F|Pastel de Boda|Wedding Cake
drop|bubbles gloss eyes smile|5D4037 A1887F FFD54F|Fuente de Chocolate|Chocolate Fountain
dino|wings horns eyes smile tail spikes|FF4081 FFC1E3 FFEB3B|Dragón de Caramelo|Candy Dragon
cloud|stars gloss eyes smile|E1BEE7 B3E5FC FFD54F|Nube de Azúcar Real|Royal Sugar Cloud
drop|crown gloss glow eyes smile|FFD54F FFF8E1 FF8F00|Caramelo Dorado|Golden Candy
bear|halo glow ears_round eyes smile cheeks|FF4081 FFC1E3 FFD54F|Gominola Celestial|Celestial Gummy
gem|gloss glow|7C4DFF FF80AB 00E5FF|Dulce Misterioso|Mystery Sweet
""",
"farm": """
blob|beak wings eyes smile|FFEB3B FFF59D FF9800|Pollito Pío|Peeping Chick
bear|ears_drop eyes_patch smile snout|FFFFFF 212121 F8BBD0|Vaquita Manchas|Spotted Cow
bear|ears_point eyes smile snout cheeks|F8A5C2 FFD1DC E91E63|Cerdito Rosa|Pink Piglet
bear|horns ears_drop eyes smile snout|F5F5F5 BCAAA4 5D4037|Cabrita Saltarina|Jumping Kid
blob|beak wings eyes smile cheeks|FFF176 FFFDE7 FF8F00|Patito Feliz|Happy Duckling
blob|beak wings tail eyes smile|E57373 FFCDD2 FFB300|Gallina Roja|Red Hen
bear|mane ears_point eyes smile snout tail|A1662F D7A86E 4E342E|Caballito Trote|Trotting Pony
cone|eyes smile cheeks|FF9800 FFE0B2 4CAF50|Zanahoria Alegre|Happy Carrot
capsule|stripes eyes smile|FFD54F FFF59D 7CB342|Maíz Dorado|Golden Corn
drop|spots eyes smile|FFF3E0 FFE0B2 A1887F|Huevo de Granja|Farm Egg
bear|ears_long eyes smile snout|9E9E9E E0E0E0 424242|Burro Orejón|Big-eared Donkey
blob|beak wings crown tail eyes smile|FF7043 FFCCBC FFD600|Gallo Madrugador|Early Rooster
cone|eyes smile cheeks spots|D7A86E FFE082 6D4C41|Espantapájaros Risueño|Cheerful Scarecrow
car|wheels windows|E53935 FFCDD2 263238|Tractor Rojo|Red Tractor
bear|ears_long eyes smile cheeks|BCAAA4 FFFFFF 5D4037|Conejo Granjero|Farm Rabbit
cloud|eyes smile cheeks|455A64 CFD8DC FF80AB|Oveja Negra|Black Sheep
disc|eyes smile gloss|FFB300 FFE082 8D5A2B|Panal Dulce|Sweet Honeycomb
ball|shellmark eyes smile|A1887F FFE0B2 558B2F|Caracol del Huerto|Garden Snail
box|panels eyes_big smile|C62828 FFEBEE FFFFFF|Granero Mágico|Magic Barn
bear|wings ears_drop eyes_patch smile snout|FFFFFF 212121 90CAF9|Vaca Voladora|Flying Cow
bear|halo glow ears_point eyes smile snout cheeks|F48FB1 FFD1DC FFD54F|Cerdo Real|Royal Pig
blob|beak tail wings eyes smile crown|00ACC1 80DEEA 7C4DFF|Pavo Real|Peacock
blob|beak wings crown gloss eyes smile|FFD54F FFF8E1 FF8F00|Gallina de Huevos de Oro|Golden Egg Hen
bear|horns mane ears_point eyes smile rainbow|FFFFFF FFC1E3 FFEB3B|Poni Arcoíris|Rainbow Pony
blob|eyes smile glow gloss|B0BEC5 ECEFF1 7C4DFF|Espantapájaros Fantasma|Ghost Scarecrow
""",
"safari": """
dino|longneck eyes smile|FFCA28 FFF8E1 8D5A2B|Jirafa Manchas|Spotted Giraffe
bear|mane ears_round eyes smile snout stripes|FFFFFF 212121 90A4AE|Cebra Rayas|Striped Zebra
bear|ears_round eyes smile snout cheeks|B0BEC5 ECEFF1 607D8B|Elefante Trompita|Trunk Elephant
bear|ears_round eyes smile snout tail cheeks|A1662F FFE0B2 5D4037|Mono Travieso|Naughty Monkey
ball|ears_round eyes smile snout cheeks|B39DDB EDE7F6 7E57C2|Hipopótamo Bebé|Baby Hippo
bear|horns ears_round eyes smile snout|9E9E9E E0E0E0 424242|Rinoceronte Mini|Mini Rhino
bear|ears_round eyes_patch smile snout tail|D7B58A FFF3E0 5D4037|Suricata Vigía|Lookout Meerkat
dino|eyes smile tail spikes|66BB6A C8E6C9 33691E|Cocodrilo Sonriente|Smiling Croc
blob|beak wings eyes smile tail|F48FB1 FFE0EC E91E63|Flamenco Rosa|Pink Flamingo
blob|beak wings eyes smile|263238 FFFFFF FF9800|Tucán Pico|Toucan
bear|ears_round eyes smile snout whiskers tail|F2B84B FFE9B0 5D4037|Leopardo Manchas|Leopard
bear|ears_round eyes smile snout tail stripes|FFC107 FFF3C4 5D4037|Guepardo Veloz|Swift Cheetah
bear|ears_round eyes smile snout cheeks|546E7A B0BEC5 263238|Gorila Amable|Gentle Gorilla
bear|ears_round eyes smile snout tail|D2A66B F2D9A7 8D5A2B|Camello Dromedario|Dromedary Camel
blob|beak wings tail eyes smile|E53935 FFEB3B 1976D2|Guacamayo Selvático|Jungle Macaw
capsule|stripes eyes smile|9CCC65 DCEDC8 558B2F|Serpiente Cascabel|Rattlesnake
dino|eyes smile tail spikes|26C6DA B2EBF2 FFEB3B|Camaleón Turquesa|Turquoise Chameleon
bear|ears_point eyes smile whiskers tail glow|37474F 78909C 7C4DFF|Pantera Noche|Night Panther
bear|mane eyes smile snout halo|FFB300 FFE082 E65100|León Rey|Lion King
bear|ears_round eyes smile snout glow halo|7986CB C5CAE9 FFEB3B|Elefante Estelar|Star Elephant
dino|crown eyes smile tail spikes|8D6E63 D7CCC8 FFD54F|Komodo Real|Royal Komodo
bear|mane ears_round eyes smile stripes rainbow|FFFFFF FF80AB 40C4FF|Cebra Arcoíris|Rainbow Zebra
bear|ears_round eyes smile snout whiskers tail stripes gloss|FFB300 FFE0B2 4E342E|Tigre Dorado|Golden Tiger
dino|longneck wings eyes smile gloss|FFF59D FFFFFF FFB300|Jirafa Celestial|Celestial Giraffe
bear|ears_round eyes smile snout glow|CFD8DC ECEFF1 7C4DFF|Elefante Fantasma|Ghost Elephant
""",
"bugs": """
drop|spots eyes smile|E53935 FF8A80 212121|Mariquita Puntos|Dotted Ladybug
ball|stripes eyes smile cheeks|FFD600 FFF59D 212121|Abejita Zumbona|Buzzing Bee
blob|wings eyes smile cheeks antenna|42A5F5 BBDEFB 1565C0|Mariposa Azul|Blue Butterfly
capsule|stripes eyes smile cheeks antenna|8BC34A DCEDC8 33691E|Oruga Golosa|Hungry Caterpillar
blob|antenna eyes_big smile|5D4037 BCAAA4 FF8F00|Hormiga Obrera|Worker Ant
blob|antenna eyes smile wings|9CCC65 DCEDC8 33691E|Saltamontes Verde|Green Grasshopper
blob|antenna glow eyes smile wings|FFEB3B FFF9C4 FF6F00|Luciérnaga Chispa|Spark Firefly
blob|wings antenna eyes smile|4DD0E1 E0F7FA 0097A7|Libélula Cristal|Crystal Dragonfly
ball|gloss shellmark eyes smile|26A69A B2DFDB 004D40|Escarabajo Brillo|Shiny Beetle
ball|note eyes smile|7CB342 DCEDC8 33691E|Grillo Cantor|Singing Cricket
blob|wings antenna eyes smile cheeks|FF8F00 FFE0B2 212121|Mariposa Monarca|Monarch Butterfly
bear|horns ears_round eyes smile|5D4037 BCAAA4 212121|Escarabajo Rinoceronte|Rhino Beetle
ball|spikes eyes_big smile|5E35B1 D1C4E9 212121|Araña Peluche|Plush Spider
ball|stripes eyes smile cheeks|FF8F00 FFE0B2 212121|Avispa Naranja|Orange Wasp
dino|eyes smile tail|7CB342 DCEDC8 33691E|Mantis Orante|Praying Mantis
capsule|stripes eyes smile cheeks|FF7043 FFCCBC 3E2723|Ciempiés Alegre|Happy Centipede
blob|wings antenna eyes smile glow|E1F5FE FFFFFF 7C4DFF|Polilla Lunar|Moon Moth
blob|claws tail eyes smile|D84315 FFCCBC 6D4C41|Escorpión Dulce|Sweet Scorpion
blob|wings antenna eyes smile glow|E040FB F8BBD0 40C4FF|Mariposa Arcoíris|Rainbow Butterfly
drop|crown stripes eyes smile|FFB300 FFE082 8D5A2B|Colmena Real|Royal Hive
blob|wings antenna glow crown eyes smile|FFD54F FFF8E1 FF6F00|Luciérnaga Dorada|Golden Firefly
blob|wings antenna gloss glow eyes_big|1E88E5 BBDEFB 0D47A1|Libélula Zafiro|Sapphire Dragonfly
blob|crown antenna eyes_big smile wings|8D6E63 D7CCC8 FFD54F|Reina de las Hormigas|Ant Queen
blob|wings antenna gloss glow eyes smile|B3E5FC FFFFFF 40C4FF|Mariposa de Cristal|Crystal Butterfly
blob|antenna eyes_big glow gloss|B0BEC5 ECEFF1 7C4DFF|Insecto Fantasma|Ghost Bug
""",
"sports": """
ball|gloss eyes smile|FFFFFF 263238 90A4AE|Balón de Fútbol|Soccer Ball
ball|stripes eyes smile|FF7043 FFAB91 3E2723|Pelota de Baloncesto|Basketball
ball|stripes eyes smile|C6FF00 F4FF81 33691E|Pelota de Tenis|Tennis Ball
disc|stick eyes smile|F44336 FFCDD2 263238|Raqueta Feliz|Happy Racket
capsule|stripes eyes smile|EEEEEE 29B6F6 263238|Zapatilla Veloz|Fast Sneaker
ball|eyes smile cheeks|E53935 FFCDD2 FFFFFF|Guante de Boxeo|Boxing Glove
capsule|stripes eyes smile|8D5A2B D7A86E FFFFFF|Pelota de Rugby|Rugby Ball
capsule|stripes eyes smile cheeks|FFFFFF EF5350 FFFFFF|Bolo Alegre|Happy Bowling Pin
ball|visor stripes|FFEB3B FFF59D FF5722|Casco Ciclista|Cyclist Helmet
disc|swirl eyes smile|E53935 FFFFFF 263238|Diana Certera|Bullseye
ball|stripes eyes smile|FFFFFF FFCDD2 E53935|Pelota de Béisbol|Baseball
ball|stripes eyes smile|FFEB3B FFF9C4 1976D2|Pelota de Voleibol|Volleyball
car|wheels windows|EC407A F8BBD0 263238|Patín de Ruedas|Roller Skate
car|wheels two|2979FF BBDEFB 263238|Bici de Carreras|Racing Bike
disc|eyes smile|263238 607D8B FFFFFF|Disco de Hockey|Hockey Puck
disc|gloss eyes smile|CFD8DC FFFFFF 1976D2|Medalla de Plata|Silver Medal
ball|gloss eyes smile|FFFFFF E0E0E0 90A4AE|Pelota de Golf|Golf Ball
capsule|stripes eyes smile|FF7043 FFCCBC 1565C0|Kayak Veloz|Fast Kayak
cup|crown gloss eyes smile|FFD54F FFF8E1 FF8F00|Copa Campeona|Champion Cup
cone|gloss eyes smile stars|FFD54F FF7043 FFEB3B|Antorcha Olímpica|Olympic Torch
bear|ears_round eyes smile cheeks halo|42A5F5 E3F2FD FFD54F|Mascota Campeona|Champion Mascot
disc|lights dome|43A047 C8E6C9 FFFFFF|Estadio Mini|Mini Stadium
star|gloss glow eyes smile|FFD54F FFF59D FF6F00|Estrella Olímpica|Olympic Star
ball|gloss glow eyes smile|FFD54F FFF59D FF8F00|Balón de Oro|Golden Ball
ball|glow gloss eyes smile|ECEFF1 B3E5FC 7C4DFF|Balón Fantasma|Ghost Ball
""",
"monsters": """
blob|eyes_big smile spikes|76FF03 CCFF90 33691E|Monstruo Moco|Slimy Monster
ball|eyes_big gloss|FFFFFF FF5252 7C4DFF|Ojo Gigante|Giant Eye
blob|eyes_big smile spikes cheeks|42A5F5 BBDEFB 1565C0|Peludo Azul|Blue Furry
bear|horns eyes smile ears_point|E53935 FFCDD2 B71C1C|Cornudo Rojo|Red Horned
blob|tentacles eyes_big smile|F06292 F8BBD0 AD1457|Tentáculo Rosa|Pink Tentacle
ball|spikes eyes_big smile|8D6E63 D7CCC8 3E2723|Bola de Pelos|Fuzzball
blob|eyes_big smile|FFB74D FFE0B2 E65100|Bicho Bizco|Cross-eyed Critter
blob|eyes smile cheeks gloss|F8BBD0 FFFFFF F06292|Fantasmita Chicle|Gum Ghost
box|eyes_big smile bite|9CCC65 DCEDC8 5D4037|Zombi Tierno|Cute Zombie
blob|wings eyes smile cheeks|5E35B1 D1C4E9 E53935|Vampiro Mini|Mini Vampire
bear|ears_round eyes smile snout cheeks|E3F2FD FFFFFF 90CAF9|Yeti Peludo|Fluffy Yeti
box|eyes_big smile bite|78909C CFD8DC 455A64|Troll de Piedra|Rock Troll
bear|horns tail eyes smile ears_point|FF7043 FFCCBC 6A1B9A|Duende Travieso|Naughty Imp
capsule|stripes eyes_big smile|ECEFF1 BCAAA4 5D4037|Momia Vendas|Bandage Mummy
bear|ears_point eyes smile snout tail mane|78909C CFD8DC 37474F|Hombre Lobo Mini|Mini Werewolf
capsule|stripes eyes_big smile|FFB74D FFE0B2 E65100|Gusano Gigante|Giant Worm
blob|eyes_big smile gloss|00E5FF B2EBF2 0097A7|Slime Doble|Double Slime
bear|wings horns eyes smile ears_point|78909C CFD8DC 455A64|Gárgola Mini|Mini Gargoyle
blob|crown eyes_big smile spikes|FF7043 FFCCBC FFD54F|Cíclope Rey|Cyclops King
dino|wings horns eyes smile tail spikes gloss|4A148C CE93D8 FF4081|Dragón Sombra|Shadow Dragon
blob|tentacles spikes eyes_big|2E7D32 A5D6A7 FFEB3B|Hidra Verde|Green Hydra
blob|eyes_big smile gloss glow cheeks|E0F7FA FFFFFF 7C4DFF|Fantasma Gigante|Giant Ghost
blob|crown eyes_big smile gloss glow spikes|FFD54F FFF8E1 FF8F00|Monstruo Dorado|Golden Monster
blob|crown eyes smile glow gloss|B39DDB EDE7F6 FFD54F|Rey Fantasma|Ghost King
blob|eyes_big glow spikes tentacles|1A1033 7C4DFF FF4081|Monstruo del Armario|Closet Monster
""",
"garden": """
ball|eyes smile cheeks gloss|E53935 FFCDD2 2E7D32|Manzana Feliz|Happy Apple
drop|leaf eyes smile cheeks|C0CA33 F0F4C3 33691E|Pera Dulce|Sweet Pear
capsule|eyes smile cheeks|FFEB3B FFF9C4 8D6E63|Plátano Risueño|Cheerful Banana
drop|spots leaf eyes smile cheeks|E53935 FF8A80 2E7D32|Fresa Pecosa|Freckled Strawberry
ball|gloss eyes smile cheeks|7B1FA2 CE93D8 33691E|Uvas Moradas|Purple Grapes
ball|eyes smile cheeks gloss|FF9800 FFE0B2 33691E|Naranja Zumosa|Juicy Orange
ball|stripes eyes smile|AED581 F1F8E9 558B2F|Melón Miel|Honeydew
ball|rays eyes smile cheeks|FFC107 8D5A2B FFEB3B|Girasol Sol|Sunflower
cone|spots eyes smile cheeks|A1887F EFEBE9 5D4037|Champiñón Marrón|Brown Mushroom
cone|eyes smile cheeks|F06292 F8BBD0 33691E|Tulipán Rosa|Pink Tulip
ball|spikes eyes smile cheeks|66BB6A C8E6C9 E91E63|Cactus Pincho|Prickly Cactus
drop|leaf eyes smile cheeks|D32F2F FF8A80 2E7D32|Rosa Roja|Red Rose
ball|eyes smile cheeks gloss|C62828 FF8A80 2E7D32|Cereza Doble|Double Cherry
drop|leaf crown eyes smile|FFCA28 FFF59D 33691E|Piña Tropical|Tropical Pineapple
drop|gloss eyes smile cheeks|FFEB3B FFF9C4 33691E|Limón Chispa|Spark Lemon
ball|eyes smile cheeks|6D4C41 D7CCC8 3E2723|Coco Peludo|Hairy Coconut
star|eyes smile cheeks gloss|F48FB1 FCE4EC 7CB342|Flor de Loto|Lotus Flower
cup|eyes smile cheeks|D2691E FFAB91 4CAF50|Maceta Alegre|Happy Flowerpot
tri|ornaments eyes smile cheeks|2E7D32 66BB6A FFD54F|Árbol de la Vida|Tree of Life
star|glow eyes smile gloss|E040FB F8BBD0 FFEB3B|Flor Estelar|Star Flower
ball|eyes smile cheeks|558B2F AED581 6D4C41|Bonsái Zen|Zen Bonsai
drop|spots leaf eyes smile|E91E63 F8BBD0 33691E|Fruta del Dragón|Dragon Fruit
ball|gloss glow eyes smile cheeks|FFD54F FFF8E1 FF8F00|Manzana Dorada|Golden Apple
star|burst gloss eyes smile|FF4081 FFEB3B 00E5FF|Flor Arcoíris|Rainbow Flower
drop|glow gloss eyes smile|7C4DFF B388FF 00E5FF|Semilla Misteriosa|Mystery Seed
""",
"tech": """
robot|screen eyes_big|263238 90CAF9 69F0AE|Móvil Sonriente|Smiling Phone
ball|headphones eyes smile|FFFFFF FF4081 263238|Auriculares Fiesta|Party Earbuds
box|eyes_big smile gloss|37474F B0BEC5 29B6F6|Cámara Foto|Snap Camera
disc|eyes smile gloss|EF5350 FFCDD2 FFEB3B|Reloj Despertador|Alarm Clock
drop|gloss glow eyes smile|FFEB3B FFF9C4 FF8F00|Bombilla Idea|Idea Bulb
box|knobs pads eyes smile|5C6BC0 C5CAE9 FF5252|Mando de Consola|Gamepad
capsule|stripes eyes smile|66BB6A C8E6C9 FFEB3B|Pila Cargada|Charged Battery
disc|hole stick eyes smile|90CAF9 E3F2FD 1565C0|Lupa Curiosa|Curious Magnifier
disc|eyes_big gloss|FFD54F FFF8E1 5D4037|Brújula Viajera|Travel Compass
box|slots eyes smile|37474F 26C6DA FFFFFF|Memoria USB|USB Stick
box|keys eyes_big|B0BEC5 E3F2FD 37474F|Portátil Mini|Mini Laptop
capsule|eyes smile cheeks stripes|42A5F5 BBDEFB 0D47A1|Altavoz Bluetooth|Bluetooth Speaker
disc|propellers eyes_big lights|ECEFF1 FF5252 263238|Dron Fotógrafo|Photo Drone
box|eyes smile gloss|263238 69F0AE 29B6F6|Reloj Inteligente|Smartwatch
box|knobs eyes_big smile|8D6E63 B0BEC5 29B6F6|Televisor Retro|Retro TV
box|knobs slots eyes smile|FFB74D FFE0B2 5D4037|Radio Vintage|Vintage Radio
robot|visor antenna|7E57C2 D1C4E9 FFEB3B|Proyector Mágico|Magic Projector
robot|visor|263238 7C4DFF 00E5FF|Gafas de Realidad Virtual|VR Goggles
box|knobs pads eyes smile gloss|EC407A F8BBD0 FFEB3B|Consola Portátil|Handheld Console
box|knobs pads crown eyes smile|7C4DFF D1C4FF FF4081|Mini Recreativa|Mini Arcade
robot|gears screen halo eyes_big|7986CB C5CAE9 69F0AE|Cerebro Digital|Digital Brain
disc|dome lights glow eyes_big|00E5FF E0F7FA 7C4DFF|Holograma|Hologram
box|panels slots gloss crown|FFD54F FFF8E1 FF8F00|Chip Dorado|Golden Chip
robot|crown visor gears antenna gloss|90A4AE ECEFF1 FFD54F|Mecánico Supremo|Supreme Mechanic
robot|glitch screen eyes_big halo|1A1033 00E5FF FF4081|IA Fantasma|Ghost AI
""",
}

# Retro 8 bits: sprites hechos a mano para que cada nombre se corresponda con su dibujo.
RETRO = [
    ("E53935 FFF3E0 263238", "..1111../.112211./11222211/11111111/..2222../..2222../..2222../........", "Champiñón Pixel", "Pixel Mushroom", ""),
    ("263238 90A4AE FFAB00", "......3./.....3../..1111../.111111./11211111/11211111/.111111./..1111..", "Bomba Pixel", "Pixel Bomb", ""),
    ("E53935 FFCDD2 2E7D32", "....3.../...33.../.11.111./11211111/12111111/11111111/.111111./..1..1..", "Manzana Pixel", "Pixel Apple", ""),
    ("FFB74D FFF3E0 263238", "1......1/11....11/11111111/11111111/11311311/11111111/11222211/.111111.", "Gato Pixel", "Pixel Cat", ""),
    ("1565C0 90CAF9 FFD600", "11111111/12222221/12333321/12333321/12233221/.122221./..1221../...11...", "Escudo Pixel", "Pixel Shield", ""),
    ("E0E6F0 4FC3F7 FF7043", "...11.../..1221../..1221../..1221../.112211./11122111/1.1331.1/..3..3..", "Cohete Pixel", "Pixel Rocket", ""),
    ("ECEFF1 B0BEC5 263238", ".111111./11111111/13311331/13311331/11111111/.111111./.1.11.1./.1.11.1.", "Calavera Pixel", "Pixel Skull", ""),
    ("00E5FF E0F7FA 0097A7", "..1111../.122221./12222221/11111111/.111111./..1111../...11.../........", "Gema Pixel", "Pixel Gem", ""),
    ("FF4081 FFEB3B 43A047", "..1111../.112211./11222211/11222211/.112211./...33.../..3333../...33...", "Flor Pixel", "Pixel Flower", ""),
    ("43A047 C8E6C9 FFEB3B", "1..11..1/11111111/13111131/11111111/.112211./..1221../.11..11./11....11", "Dragón Pixel", "Pixel Dragon", ""),
    ("8D6E63 FFD54F 3E2723", ".111111./12222221/11111111/11133111/11133111/12222221/12222221/11111111", "Cofre Pixel", "Pixel Chest", ""),
    ("FFC107 FFF59D 8D6E63", "11111111/12222221/12222221/.122221./..1221../...11.../..3333../.333333.", "Trofeo Pixel", "Pixel Trophy", ""),
]

THEME = {"plush": ("los abrazos", "hugs"), "space": ("las estrellas", "the stars"), "ocean": ("el mar", "the sea"),
         "kawaii": ("los postres", "desserts"), "robots": ("los engranajes", "gears"), "dino": ("la prehistoria", "prehistory"),
         "music": ("la música", "music"), "retro": ("los videojuegos", "video games"), "fantasy": ("la magia", "magic"),
         "vehicles": ("la carretera", "the road"), "pets": ("jugar en casa", "playing at home"), "festive": ("las fiestas", "parties"),
         "sweets": ("los dulces", "sweets"), "farm": ("la granja", "the farm"), "safari": ("la sabana", "the savanna"),
         "bugs": ("el jardín", "the garden"), "sports": ("el deporte", "sports"), "monsters": ("las sombras", "the shadows"),
         "garden": ("las flores", "flowers"), "tech": ("la tecnología", "technology")}
LINES_ES = ["Su mundo gira en torno a {t}.", "Siempre aparece cuando hay {t}.", "Un clásico de {t} que no te puedes perder.",
            "Dicen que trae suerte si lo tuyo es {t}.", "Es el favorito de quienes viven por {t}.",
            "Nadie sabe de dónde viene, pero todo apunta a {t}.", "Compañero ideal para hablar de {t}.", "Aparece en cualquier historia sobre {t}."]
LINES_EN = ["Its world revolves around {t}.", "Always shows up when there is {t}.", "A classic of {t} you can't miss.",
            "They say it brings luck if you're into {t}.", "A favorite of anyone who lives for {t}.",
            "Nobody knows where it comes from, but it points to {t}.", "The perfect companion for talking about {t}.",
            "Shows up in every story about {t}."]

SHAPES = {"bear", "blob", "ball", "pixel", "box", "dino", "drop", "disc", "robot", "capsule", "car", "star", "cup", "fish", "tri",
          "cone", "cloud", "rocket", "gem", "moon", "heart"}




def generate(prizes=None):
    out = []
    items = {k: [l for l in v.strip().split("\n") if l.strip()] for k, v in DATA.items()}
    for coll, lines in items.items():
        rar = RARITY12 if len(lines) == 12 else RARITY25
        assert len(lines) == len(rar), (coll, len(lines))
        start = 14 if len(lines) == 12 else 1
        te, tn = THEME[coll]
        for k, line in enumerate(lines):
            f = line.split("|")
            shape, feats, cols, nes, nen = f[:5]
            season = f[5] if len(f) > 5 else ""
            assert shape in SHAPES, (coll, k, shape)
            r = rar[k]
            d = {"id": "%s_%02d" % (coll, start + k), "c": coll, "r": r, "shape": shape, "col": ["#" + c for c in cols.split()],
                 "f": feats.split(), "size": round(1.0 + 0.09 * r + ((k * 7) % 5 - 2) * 0.02, 2),
                 "w": round([0.85, 1.0, 1.15, 1.25, 0.9][r] + ((k * 3) % 4) * 0.04, 2),
                 "name_es": nes, "name_en": nen,
                 "desc_es": LINES_ES[k % 8].format(t=te), "desc_en": LINES_EN[k % 8].format(t=tn)}
            if season:
                d["season"] = season
            out.append(d)
    te, tn = THEME["retro"]
    for k, (cols, px, nes, nen, season) in enumerate(RETRO):
        r = RARITY12[k]
        out.append({"id": "retro_%02d" % (14 + k), "c": "retro", "r": r, "shape": "pixel", "col": ["#" + c for c in cols.split()], "f": [],
                    "size": round(1.0 + 0.09 * r, 2), "w": round([0.85, 1.0, 1.15, 1.25, 0.9][r], 2), "name_es": nes, "name_en": nen,
                    "desc_es": LINES_ES[k % 8].format(t=te), "desc_en": LINES_EN[k % 8].format(t=tn), "px": px})
    return out
