"""Reasigna la forma/rasgos de premios concretos (se aplica en make_content.py). id: (forma, "rasgos nuevos").
Se conservan los rasgos originales que la forma nueva no dibuja ella misma (KEEP). Las formas nuevas se dibujan en
tools/prize_shapes/ y salen a app/.../art/ShapeData.kt."""
from pixel_sprites import PIXELS
KEEP = {"crown", "halo", "glow", "burst", "stars"}
OVERRIDES = {
    # bichitos
    "bugs_01": ("beetle", "x_spots"), "bugs_02": ("bee", ""), "bugs_14": ("bee", "x_wasp"),
    "bugs_03": ("butterfly", ""), "bugs_11": ("butterfly", "x_monarch"), "bugs_17": ("butterfly", "x_moth"),
    "bugs_19": ("butterfly", "x_rain"), "bugs_24": ("butterfly", "x_glass"),
    "bugs_04": ("worm", ""), "bugs_16": ("worm", "x_centipede"),
    "bugs_05": ("ant", ""), "bugs_23": ("ant", ""),
    "bugs_06": ("hopper", ""), "bugs_10": ("hopper", "x_note"), "bugs_15": ("mantis", ""),
    "bugs_07": ("beetle", "x_firefly"), "bugs_21": ("beetle", "x_firefly"),
    "bugs_09": ("beetle", ""), "bugs_12": ("beetle", "x_horn"),
    "bugs_08": ("dragonfly", ""), "bugs_22": ("dragonfly", ""),
    "bugs_13": ("spider", ""), "bugs_18": ("scorpion", ""),
}

OVERRIDES.update({
    # granja / safari / mascotas / peluches: cuadrupedos de perfil
    "farm_02": ("beast", "x_cow"), "farm_03": ("beast", "x_pig"), "farm_04": ("beast", "x_goat"), "farm_07": ("beast", "x_horse x_curls"),
    "farm_11": ("beast", "x_donkey"), "farm_20": ("beast", "x_cow x_wings"), "farm_21": ("beast", "x_pig crown"), "farm_24": ("beast", "x_horse x_rain"),
    "safari_01": ("beast", "x_giraffe"), "safari_02": ("beast", "x_horse x_zebra"), "safari_03": ("beast", "x_elephant"), "safari_05": ("beast", "x_hippo"),
    "safari_06": ("beast", "x_rhino"), "safari_14": ("beast", "x_camel"), "safari_20": ("beast", "x_elephant"), "safari_22": ("beast", "x_horse x_zebra"),
    "safari_24": ("beast", "x_giraffe x_wings"), "safari_25": ("beast", "x_elephant"), "safari_08": ("beast", "x_croc"), "safari_17": ("beast", "x_cham"),
    "safari_21": ("beast", "x_croc x_lizard"),
    "pets_01": ("beast", "x_dog"), "pets_14": ("beast", "x_dog x_spots"), "pets_23": ("sausagedog", ""), "pets_25": ("beast", "x_dog"),
    "plush_07": ("beast", "x_elephant"), "plush_10": ("beast", "x_horse x_unicorn x_curls"), "plush_23": ("beast", "x_horse x_unicorn x_pastel"),
    "fantasy_01": ("beast", "x_horse x_unicorn x_rain"), "fantasy_20": ("beast", "x_horse x_wings x_curls"),
    # dinosaurios
    "dino_01": ("dino", "x_trex"), "dino_02": ("dino", "x_tri"), "dino_03": ("dino", "x_bront"), "dino_05": ("dino", "x_raptor"),
    "dino_06": ("dino", "x_anky"), "dino_07": ("dino", "x_ptero"), "dino_08": ("dino", "x_spino"), "dino_09": ("dino", "x_baby"),
    "dino_10": ("dino", "x_trex"), "dino_11": ("dino", "x_stego"), "dino_12": ("dino", "x_trex x_bones"), "dino_13": ("dino", "x_stego"),
    "dino_14": ("dino", "x_trex"), "dino_15": ("dino", "x_tri"), "dino_16": ("dino", "x_stego"), "dino_17": ("dino", "x_raptor"),
    "dino_19": ("dino", "x_bront"), "dino_20": ("dino", "x_ptero"), "dino_21": ("dino", "x_anky"), "dino_22": ("dino", "x_trex x_bones"),
    "dino_23": ("dino", "x_spino"), "dino_24": ("dino", "x_trex"), "dino_25": ("dino", "x_stego"),
    "fantasy_10": ("dino", "x_dragon"), "fantasy_23": ("dino", "x_dragon"), "plush_24": ("dino", "x_dragon"), "sweets_21": ("dino", "x_dragon"), "monsters_20": ("dino", "x_dragon"),
    # aves
    "farm_01": ("bird", "x_chick"), "farm_05": ("bird", "x_duck"), "farm_06": ("bird", "x_hen"), "farm_12": ("bird", "x_rooster"),
    "farm_22": ("bird", "x_peacock"), "farm_23": ("bird", "x_hen"),
    "pets_04": ("bird", ""), "pets_08": ("bird", "x_parrot"), "pets_16": ("bird", ""), "pets_19": ("bird", "x_chick"), "pets_21": ("bird", "x_parrot"),
    "pets_11": ("bird", "x_duck"), "safari_10": ("toucan", ""), "safari_15": ("bird", "x_parrot"),
    "festive_15": ("bird", "x_penguin x_santa"), "fantasy_12": ("bird", "x_phoenix"), "fantasy_19": ("bird", "x_phoenix"), "festive_09": ("bird", "x_bat"),
    # marinos
    "ocean_09": ("sea", "x_dolphin"), "ocean_19": ("sea", "x_dolphin"), "ocean_10": ("sea", "x_whale"), "ocean_21": ("sea", "x_whale"),
    "ocean_22": ("sea", "x_shark"), "ocean_23": ("mermaid", ""), "ocean_11": ("sea", "x_seahorse"), "ocean_16": ("sea", "x_seahorse"),
    "ocean_07": ("sea", "x_turtle"), "ocean_20": ("sea", "x_turtle"), "pets_06": ("sea", "x_turtle"),
    "ocean_05": ("sea", "x_crab"), "ocean_17": ("sea", "x_crab x_lobster"), "pets_18": ("sea", "x_snail"), "farm_18": ("sea", "x_snail"),
})

OVERRIDES.update({
    # vehiculos
    "vehicles_01": ("auto", ""), "vehicles_02": ("dumper", ""), "vehicles_03": ("moto", ""), "vehicles_04": ("paperplane", ""),
    "vehicles_05": ("duckboat", ""), "vehicles_06": ("train", ""), "vehicles_07": ("submarine", ""), "vehicles_08": ("balloon", ""),
    "vehicles_09": ("heli", ""), "vehicles_10": ("racer", ""), "vehicles_11": ("shuttle", ""), "vehicles_12": ("limo", ""),
    "vehicles_13": ("saucer", ""), "vehicles_14": ("auto", "x_rack"), "vehicles_15": ("scooter", ""), "vehicles_16": ("bus", ""),
    "vehicles_17": ("tractor", ""), "vehicles_18": ("tram", ""), "vehicles_19": ("propplane", ""), "vehicles_20": ("sailboat", ""),
    "vehicles_21": ("icetruck", ""), "vehicles_22": ("auto", "x_taxi"), "vehicles_23": ("racer", "x_comet"), "vehicles_24": ("starship", ""),
    "vehicles_25": ("zeppelin", ""),
    # deportes (21 mascota y 23 estrella se quedan con su forma)
    "sports_01": ("soccer", ""), "sports_02": ("basket", ""), "sports_03": ("tennis", ""), "sports_04": ("racket", ""),
    "sports_05": ("sneaker", ""), "sports_06": ("glove", ""), "sports_07": ("rugby", ""), "sports_08": ("pin", ""),
    "sports_09": ("helmet", ""), "sports_10": ("target", ""), "sports_11": ("baseball", ""), "sports_12": ("volley", ""),
    "sports_13": ("rollerskate", ""), "sports_14": ("bike", ""), "sports_15": ("puck", ""), "sports_16": ("medal", ""),
    "sports_17": ("golf", ""), "sports_18": ("kayak", ""), "sports_19": ("trophy", ""), "sports_20": ("torch", ""),
    "sports_22": ("stadium", ""), "sports_24": ("soccer", "x_c2"), "sports_25": ("soccer", "x_c2"),
})

# Resto del catalogo: "coleccion: numero forma rasgos; ..."
REST = """
plush: 01 critter x_round x_snout x_nose a_bow; 02 critter x_long a_heart; 03 critter x_point x_stripes x_whisk x_tail a_nightcap; 04 critter x_round x_panda x_nose a_leaf; 05 critter x_point x_fox x_nose x_bushy; 06 critter x_koala x_bignose; 08 critter x_mane x_snout x_nose x_tail; 09 sheep a_bell; 11 critter x_horns x_batw x_dtail x_unibelly; 12 critter x_round x_snout x_nose x_rainbow; 13 ghost g_plush; 14 critter x_round x_snout x_nose a_honey; 15 critter x_long a_strawb; 16 critter x_point x_whisk x_tail a_moon; 17 critter x_drop x_snout x_nose x_tail a_churro; 18 critter x_round x_panda x_nose a_heart; 19 critter x_point x_fox x_nose x_bushy a_scarf; 20 critter x_koala x_bignose a_leaf; 21 critter x_mane x_snout x_nose x_tail a_bow; 22 sheep a_bow; 25 critter x_round x_dark x_snout x_nose a_star
space: 01 rocket2 x_mini; 02 moon2; 03 star2 x_trail; 04 planet x_bands; 05 satellite; 06 alien; 07 astronaut; 08 comet; 09 nebula; 10 mothership; 11 blackhole; 12 sun; 13 constel; 14 rocket2 x_turbo; 15 moon2 x_sleepy; 16 planet x_craters; 17 comet; 18 satellite; 19 alien x_gel; 20 astronaut x_flag; 21 star2 x_dance; 22 sun x_sleepy; 23 planet x_gum; 24 saucer; 25 galaxy
ocean: 01 fishy x_belly x_scales; 02 jelly x_neon; 03 starfish; 04 clam; 06 octo; 08 puffer; 12 octo x_kraken x_dark; 13 pearl x_abyss; 14 fishy x_belly x_dots x_bub; 15 jelly x_moon; 18 octo x_ink x_dark; 24 octo x_kraken x_spike x_dark; 25 pearl
kawaii: 01 onigiri; 02 donut; 03 cupcake2 x_straw; 04 toast; 05 juicedrop; 06 sushi x_roll; 07 icecream; 08 boba; 09 pizza; 10 dumpling; 11 cake x_rainbow x_cherry; 12 ramen; 13 avocado; 14 donut x_choc; 15 sushi x_cat; 16 icecream; 17 cupcake2 x_star; 18 nacho; 19 mug; 20 cookie; 21 cake x_layer x_straw; 22 boba; 23 egg2; 24 melonslice; 25 bento
robots: 01 bot b_ant; 02 botcapsule b_ant; 03 drone; 04 toaster; 05 vacuum; 06 robopet; 07 robopet b_cat; 08 bot b_ant b_visor b_gear; 09 bot b_bolt b_ant2; 10 bot b_heavy b_horn b_visor b_gear b_jet; 11 bot b_round b_heart; 12 bot b_gold b_heavy b_visor b_gear; 13 bot b_edge b_ant b_glitch; 14 bot b_gear b_ant2; 15 botcube b_ant; 16 drone b_light; 17 botcan; 18 bot b_ant2 b_ant; 19 bot b_tracks b_visor b_gear b_ant; 20 chip x_line; 21 bot b_round b_cloud; 22 botcube b_mail; 23 bot b_heavy b_horn b_visor b_gear; 24 bot b_heavy b_visor b_bolt b_ant b_jet; 25 bot b_round b_edge b_eclipse
dino: 04 egg g_spots; 18 egg g_zig
music: 01 noteface; 02 drum; 03 maracas; 04 synth; 05 phones; 06 eguitar; 07 synth x_rain x_legs; 08 vinyl; 09 drumbox; 10 synth x_mod; 11 octo x_dj; 12 synth x_legs; 13 soundwave; 14 noteface x_double; 15 drumface; 16 phones; 17 synth; 18 tambourine; 19 ukulele; 20 vinyl x_sleeve; 21 synth x_neon; 22 trumpet; 23 speaker; 24 violin; 25 piano
fantasy: 02 potion; 03 wand x_star; 04 egg g_scales; 05 shroom x_magic; 06 gem2; 07 shield; 08 critter x_wings x_point x_beak x_tail; 09 spellbook; 11 fairy x_bun; 13 royalcrown; 14 fairy x_blond x_flower; 15 mage x_gnome; 16 potion x_elixir; 17 wand x_ice; 18 critter x_elf a_hatgreen a_clover; 21 gem2 x_cluster; 22 mage x_witch; 24 fairy x_blond; 25 mage x_wizard
pets: 02 critter x_point x_whisk x_tail a_bow; 03 critter x_round x_wheel x_nose; 05 fishy x_belly x_scales x_bub; 07 critter x_long a_carrot; 09 hedgehog; 10 critter x_round x_bandit x_nose x_ringtail; 12 bone; 13 critter x_point x_whisk x_tail a_moon; 15 critter x_point x_whisk x_tail x_stripes a_yarn; 17 critter x_round x_snout x_nose a_carrot; 20 fishy x_clown; 22 critter x_round x_curl x_nose a_acorn; 24 critter x_point x_whisk x_tail x_dark a_star
festive: 01 pumpkin; 02 ghost; 03 xmastree; 04 snowman; 05 gift x_dots; 06 cupid; 07 egg g_easter; 08 lolly; 10 cake x_layer x_candles; 11 star2 x_holly; 12 partyhat; 13 fireworks; 14 gift x_tree; 16 critter x_point x_whisk x_tail x_dark a_bow; 17 jinglebell; 18 chocoheart; 19 critter x_long a_eggs; 20 partyballoon; 21 bell; 22 pinata; 23 fireworkrocket; 24 critter x_wings x_round x_nose a_star; 25 sleigh
sweets: 01 candyface x_strawb; 02 lolly x_rain; 03 critter x_round x_gummy x_nose; 04 chocobar; 05 wafers; 06 bonbon; 07 cupcake2 x_cherry; 08 bubblegum; 09 cottoncandy; 10 candyface x_swirl; 11 waffle; 12 flan; 13 churro; 14 icecream x_triple; 15 cheesecake; 16 star2 x_wrap; 17 macaron; 18 cake x_rainbow x_straw; 19 cake x_tall x_couple; 20 chocofount; 22 cottoncandy crown; 23 candyface x_bands; 24 critter x_round x_gummy x_nose a_star; 25 candy x_mystery
farm: 08 carrot; 09 corn; 10 egg g_nest; 13 scarecrow; 14 tractor; 15 critter x_long a_vest a_carrot; 16 sheep a_bow; 17 honeycomb; 19 barn; 25 ghost g_straw
safari: 04 critter x_side x_facemask x_nose x_tail a_banana; 07 critter x_side x_snout x_bandit x_nose x_tail; 09 flamingo; 11 critter x_round x_snout x_nose x_whisk x_tail x_spots; 12 critter x_round x_snout x_nose x_tail x_spots x_tears; 13 critter x_side x_facemask x_brow x_nose; 16 snake; 18 critter x_point x_whisk x_tail x_dark x_nose; 19 critter x_mane x_snout x_nose x_tail crown; 23 critter x_round x_snout x_nose x_whisk x_tail x_stripes
bugs: 20 hive; 25 ghost g_ant g_wing
sports: 21 critter x_round x_snout x_nose a_medal; 23 star2 x_rings
monsters: 01 slime; 02 eyeball; 03 furry m_horns m_belly; 04 critter x_point x_horns x_fangs x_devil; 05 tentac; 06 furry; 07 crosseye; 08 ghost g_gum; 09 zombie; 10 vampire; 11 critter x_fur x_round x_facemask x_fangs; 12 rocktroll; 13 critter x_elf x_horns x_devil x_fangs; 14 mummy; 15 critter x_fur x_point x_snout x_nose x_fangs x_bushy; 16 bigworm; 17 slime2; 18 critter x_batw x_horns x_point x_fangs x_brow; 19 furry m_horns m_one; 21 hydra; 22 ghost g_big; 23 furry m_horns m_belly; 24 ghost g_cape; 25 closet
garden: 01 apple; 02 pear; 03 banana; 04 strawberry; 05 grapes; 06 citrus; 07 melon; 08 bloom x_sun; 09 shroom; 10 tulip; 11 cactus; 12 rose; 13 cherries; 14 pineapple; 15 citrus x_lemon; 16 coconut; 17 lotus; 18 pottery; 19 lifetree; 20 bloom x_starf; 21 bonsai; 22 dragonfruit; 23 apple; 24 bloom x_rain; 25 seed
tech: 01 phone; 02 phones; 03 camera; 04 alarm; 05 bulb; 06 gamepad; 07 battery; 08 magnifier; 09 compass; 10 usb; 11 laptop; 12 speaker x_blue; 13 drone b_cam; 14 smartwatch; 15 tv; 16 radio; 17 projector; 18 vr; 19 handheld; 20 arcade; 21 brain; 22 hologram; 23 chip x_gold; 24 bot b_heavy b_gold b_visor b_gear b_ant2; 25 bot b_round b_edge b_glitch
"""
for _ln in REST.strip().splitlines():
    _c, _items = _ln.split(": ", 1)
    for _i in _items.split("; "):
        _n, _s, *_f = _i.split()
        OVERRIDES["%s_%s" % (_c, _n)] = (_s, " ".join(_f))

def apply(p):
    """aplica la reasignacion a un premio (dict de make_content)"""
    o = OVERRIDES.get(p["id"])
    if o:
        p.setdefault("base", p["shape"])   # forma original: el motor calcula con ella lo facil que es agarrarlo
        p["shape"] = o[0]
        new = o[1].split()
        p["f"] = [f for f in p["f"] if f in KEEP and f not in new and not (f == "halo" and "crown" in new)] + new
    p["px"] = PIXELS[p["id"]] if p["id"] in PIXELS else p.get("px", "")
    if not p["px"]: del p["px"]
