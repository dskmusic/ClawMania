<div align="center">

# 🕹️ Claw Mania by DSK

### La máquina de garra definitiva, en tu bolsillo.

**500 premios, 13 máquinas, 4 modos de juego, poderes, misiones y tus propias creaciones.**
**Sin conexión. Sin anuncios. Sin compras. Sin cuentas.**


[🇬🇧 English](README.md) · [🇪🇸 Español](README.es.md)


<br>

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white)
![Android](https://img.shields.io/badge/Android%208%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Room](https://img.shields.io/badge/Room-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)

[![Licencia](https://img.shields.io/badge/Licencia-Apache%202.0-D22128?style=for-the-badge&logo=apache&logoColor=white)](LICENSE)


![Stars](https://img.shields.io/github/stars/dskmusic/ClawMania?style=social)
![Última versión](https://img.shields.io/github/v/release/dskmusic/ClawMania?label=versi%C3%B3n&color=brightgreen)
![Último commit](https://img.shields.io/github/last-commit/dskmusic/ClawMania)

**[⬇️ Descargar el último APK](https://github.com/dskmusic/ClawMania/releases/latest/download/ClawMania.apk)**

</div>

---

<p align="center">
  <img src="docs/screenshots/claw01.jpg" width="23%" alt="Jugando en la máquina Plush Park">
  <img src="docs/screenshots/claw02.jpg" width="23%" alt="Inicio con nivel, monedas y racha">
  <img src="docs/screenshots/claw03.jpg" width="23%" alt="Elegir máquina y modo de juego">
  <img src="docs/screenshots/claw04.jpg" width="23%" alt="Misiones diarias y semanales">
</p>

## ✨ ¿Qué es Claw Mania?
**Claw Mania** es un juego de máquina de garra nativo para Android: alinea la garra, pulsa **DROP** y gana peluches,
mascotas, robots y bichos del espacio. Funciona totalmente **sin conexión**, sin anuncios, sin compras y sin cuentas.
Todos los gráficos, sonidos y música se **generan por código**, así que el proyecto no lleva recursos binarios.

- 🎯 **Justa y clara**: el porcentaje de agarre que ves sobre la máquina es el real. Depende de lo centrada que esté la garra, de su fuerza y del peso del premio. Un bonus de compasión ayuda tras varios fallos.
- 🔒 **Privada**: sin permiso de Internet y sin analítica. El progreso y las fotos se quedan en tu dispositivo.
- ♿ **Para todos**: modo daltónico, reducir movimiento, tamaño de texto, controles para zurdos y ahorro de batería.
- 🌍 **Tu idioma**: español e inglés.

## 📊 Claw Mania en números
| 🧸 Premios | 📚 Colecciones | 🎰 Máquinas | 🕹️ Modos de juego | ⚡ Poderes | 🦾 Tipos de garra |
|:-:|:-:|:-:|:-:|:-:|:-:|
| **500** | **20** | **13** | **4** | **4** | **3** |

Además: 5 rarezas (común, raro, épico, legendario, secreto) con variantes brillantes, misiones diarias y semanales, logros y eventos de temporada.

## 🧰 Lo más destacado
| | |
|---|---|
| **🕹️ Modos de juego** | **Clásico** (intentos ilimitados, cada uno con su temporizador), **Contrarreloj**, **Desafío** (5 intentos, gana 3 para un bonus) y **Zen** (sin temporizador). |
| **🎰 Máquinas** | 13 máquinas, cada una con sus premios, dificultad, música y física (desde la clásica Plush Park hasta la Orbit Arcade, de baja gravedad). Probabilidades por rareza visibles antes de jugar. |
| **🦾 Garras y poderes** | Garras de 2, 3 o 4 dedos, mejorables en fuerza, velocidad y precisión hasta el nivel 5. Poderes: Tiempo extra, Súper agarre, Imán y Sacudida. |
| **🧸 Colección** | Álbum con 500 premios, variantes brillantes, favoritos, orden y filtros. Vende repetidos o fusiona 5 de una rareza para obtener 1 de la siguiente. |
| **🏆 Progreso** | Niveles y experiencia, bonus diario y rachas, misiones diarias y semanales, logros, estadísticas y vitrina. |
| **🎨 Creaciones** | Diseña tus propias máquinas (colores, música, dificultad, premios) y crea premios con tus fotos. Compártelos como archivos `.claw`. |
| **🎉 Eventos** | Eventos de temporada: Halloween, Navidad, San Valentín, Primavera y Verano. |
| **🛟 Copia** | Exporta e importa todo tu progreso en un archivo `.clawbackup`. Recordatorio diario opcional. |

## 🚀 Compilar y ejecutar
**Requisitos:** Android Studio reciente (AGP 9.0.1, Gradle 9.1), **JDK 17** (sirve el incluido) y **Android SDK 36**. Dispositivo con Android 8+.

```bash
git clone https://github.com/dskmusic/ClawMania.git
cd ClawMania
```

1. Abre la carpeta **raíz** (la que tiene `settings.gradle.kts`) en Android Studio.
2. Copia [`local.properties.example`](local.properties.example) a `local.properties` y apunta a tu SDK.
3. Pulsa **Run ▶**.

```bash
./gradlew :app:assembleDebug     # APK de depuración (com.dskmusic.clawmania.debug)
./gradlew :app:assembleRelease   # APK de release (firmado si defines las variables KEYSTORE_*)
./gradlew :app:bundleRelease     # AAB para Play Store
```

La firma de release usa las variables de entorno `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`. Sin ellas se usa la clave de depuración.

### 🎼 Contenido y audio
`tools/make_content.py` genera `app/src/main/assets/content/*.json`. `tools/clawpack.py` valida y empaqueta paquetes de contenido extra, que la app fusiona desde `files/packs/<nombre>/`. Audio propio opcional con alternativa por defecto: ver [MANUAL_AUDIO.md](MANUAL_AUDIO.md).

### 🤖 Versiones con GitHub Actions
*Actions → Build release APK → Run workflow* compila el APK firmado y lo publica como `ClawMania.apk`.
La versión sale de [`version.properties`](version.properties) o del formulario. Necesita los secretos del repositorio
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`.

## 🏗️ Por dentro
Kotlin · Jetpack Compose (Material 3) · MVVM · Room · DataStore · kotlinx.serialization · corrutinas.
Estructura: `content/` catálogo · `data/` Room, ajustes, repositorio, copia · `game/` motor y ViewModel ·
`art/` dibujo de premios · `audio/` síntesis · `ui/` pantallas.

## 🔒 Privacidad
Claw Mania funciona sin conexión y **no tiene permiso `INTERNET`**. Permisos: vibración, notificaciones (recordatorio diario opcional) y arranque del sistema (para reprogramarlo). Las fotos de los premios propios se eligen con el selector del sistema y se copian al almacenamiento privado de la app; solo salen del móvil si exportas una copia o compartes una creación.

## 📄 Licencia
[Apache License 2.0](LICENSE). Si redistribuyes Claw Mania o un fork, conserva el [`NOTICE`](NOTICE) y menciona a
**"Claw Mania by DSK"** con un enlace a <https://www.dskmusic.com/dsk_dev_redirect.php>.


<div align="center">

Hecho con ❤️ por [DSK](https://www.dskmusic.com/dsk_dev_redirect.php)

</div>
