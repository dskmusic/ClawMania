# Manual: personalizar audio y música

La app lleva **todo sintetizado por código** (no hace falta ningún fichero). Si dejas ficheros tuyos en
`app/src/main/assets/sounds/`, se usan en su lugar; lo que falte cae al sonido sintetizado (*fallback*).
Tras añadir, quitar o cambiar ficheros hay que **recompilar** la app.

Formatos: `.ogg` (recomendado), `.mp3`, `.wav`, `.m4a`. Nombres en minúsculas, sin espacios.

```
assets/sounds/
├── music/       canciones (una sola lista para menú y juego, sin subcarpetas)
├── sfx/         efectos de sonido
└── cry/         gritos de las mascotas
```

## Música de fondo (una sola lista)

- Mete **todas las canciones que quieras directamente en `music/`** (sin subcarpetas). No hace falta registrarlas ni nombrarlas de forma especial.
- Hay **una única música para el menú, el inicio y las partidas**: se reproduce en **orden aleatorio y sin repetirse hasta que han sonado todas**;
  entonces se vuelve a barajar (la última nunca coincide con la primera de la nueva tanda).
- **Entrar y salir de una partida no corta ni reinicia la música**: sigue sonando la misma pista.
- Si `music/` está vacía, suena la canción sintetizada (32 compases con acordes, arpegio, bajo, batería suave y melodía).
- **Máquinas propias:** en el editor de máquinas se puede elegir un audio para esa máquina, bien **del dispositivo** o bien **de los de `music/`**.
  Ese audio suena en bucle durante su partida y sustituye a la lista general; al salir vuelve la lista. Los audios del dispositivo se
  copian dentro de la app y viajan dentro de los `.claw` al exportar la máquina.
- Los volúmenes de Ajustes (música / efectos) se aplican también a tus ficheros.

## Efectos (`sfx/<nombre>.ogg`)

| Nombre | Cuándo suena |
|---|---|
| `motor` | zumbido mientras se mueve la garra (**bucle**: corto y enlazable) |
| `descend` | la garra baja |
| `close` | cierra los dedos |
| `grab` | agarra un premio |
| `slip` | el premio se resbala |
| `release` | suelta sobre el hueco |
| `fall` | el premio cae al cajón |
| `miss` | no agarra nada |
| `button` | pulsar botones |
| `coin` | monedas / recompensa |
| `refill` | la máquina se rellena |
| `shake` | poder de sacudida |
| `win0` … `win4` | premio según rareza (común, raro, épico, legendario, secreto) |
| `levelup` | subida de nivel |

## Gritos de mascotas (`cry/<id>.ogg`)

Suenan al tocar un premio ya conseguido en su ficha. Cada premio tiene un grito sintetizado propio (según su id).
El id es el de `assets/content/prizes.json` (ej. `plush_01`); si el id lleva `:` se sustituye por `_`.
Con `cry/<id>.ogg` sustituyes solo ese premio.

## Consejos

- Música en `.ogg` a ~128 kbps; efectos cortos (< 2 s) y normalizados.
- Si un fichero está corrupto o no abre, se ignora sin romper la app (esa pista se salta; si es un efecto, queda mudo).
- Para volver al sonido original, borra tus ficheros y recompila.
