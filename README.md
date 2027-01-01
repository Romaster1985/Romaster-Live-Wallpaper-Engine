# Romaster LiveWall Engine

<p align="center">
  <img src="pictures/imagen_10.png" alt="Romaster LiveWall Engine" width="360"/>
</p>

**Motor y editor de live wallpapers para Android** con video de fondo, video overlay, capas de imagen, **widgets con fórmulas (estilo KLWP)**, **widgets de progreso**, **efectos por capa** (saturación, matiz, tinte, máscara de recorte…), **sistema de animaciones** (reacciones + acciones), reloj avanzado (cristal, reflejo, fuentes variables, multicolor), reproducción reactiva al bloqueo, detección de **música en reproducción**, **variables globales compartidas con Romaster Launcher**, galerías online y proyectos importables/exportables.

> Crea fondos animados con varias capas, chroma key, audio independiente, ping-pong, crossfade de loops, soft start, widgets de hora/batería/clima y comportamientos distintos cuando el teléfono está bloqueado o desbloqueado. Combinado con **Romaster Launcher**, un interruptor del escritorio puede activar o desactivar animaciones y efectos del wallpaper en tiempo real.

**Versión actual:** `1.0.0-beta9` (versionCode 13)

<p align="center">
  <img src="pictures/imagen_1.png" alt="Editor con preview en vivo" width="280"/>
  &nbsp;
  <img src="pictures/imagen_2.png" alt="Live wallpaper en el home / lock screen" width="280"/>
</p>

---

## Características

### Capas de composición (OpenGL ES 2)

| Capa | Descripción |
|------|-------------|
| **Video de fondo (Video-BG)** | Video principal a pantalla completa. Stretch / Fit / Fill / Free, escala, posición, audio. Importar **video**, **GIF** (→ MP4) o **pantalla negra**; reset a valores de fábrica. |
| **Video overlay (Video-OL)** | Segunda capa de video: posición, escala, rotación, opacidad, **chroma key**, audio, opción de ocultar en pantalla de bloqueo. Mismas opciones de carga/GIF/negro/reset. |
| **Reloj / fecha (Clock-OL)** | Reloj y fecha con tipografías (fijas y **variables**), **multicolor**, bordes, formatos (incluido **HH/MM vertical**), mayúsculas/capitalizar/sin diacríticos en fecha, cristal, textura, reflejo, relieve, desenfoque de fondo y soft start. |
| **Imágenes (Pics-OL)** | Capas de imagen/GIF independientes: transparencia, posición, zoom, rotación, orden Z respecto a Video-BG, Video-OL y Clock-OL, soft start y visibilidad en lock screen. |

<p align="center">
  <img src="pictures/imagen_3.png" alt="Composición de capas" width="320"/>
</p>

### Variables globales compartidas (Romaster Launcher ↔ LiveWall)

LiveWall y **Romaster Launcher** comparten las **mismas variables booleanas** en tiempo real. Creás un bool en una app y aparece en la otra; el valor se puede cambiar desde cualquiera de las dos.

| | |
|---|---|
| **Transporte** | ContentProvider del Launcher (`content://com.romaster.launcher.sharedglobals/bools`) + ContentObserver |
| **Permiso** | `com.romaster.permission.SHARED_GLOBALS` (mismo certificado de firma) |
| **Tab Globals** | Lista unificada, switch on/off, fórmula de asignación opcional, crear / renombrar / eliminar |
| **Fórmulas** | Lectura `$gv(Nombre)$` → `1`/`0`; asignación `$gv(Nombre)<-1$` / `<-0$` |

Uso típico: un widget del Launcher actúa como interruptor en el escritorio; una animación o efecto del wallpaper reacciona con `$gv(Wallpaper SW)$`.

<p align="center">
  <img src="pictures/20270101_153546.jpg" alt="Launcher + LiveWall" width="480"/>
</p>

<p align="center">
  <img src="pictures/20270101_145534.jpg" alt="Global creada en Launcher aparece en LiveWall" width="480"/>
</p>

<p align="center">
  <img src="pictures/20270101_151702.jpg" alt="Fórmula gv en animaciones" width="480"/>
</p>

<p align="center">
  <img src="pictures/20270101_143100.jpg" alt="Wallpaper ANIM ON vs OFF" width="480"/>
</p>

**Requisitos:** Romaster Launcher ≥ 1.9.279, misma firma, instalar el Launcher primero.

### Reproducción reactiva (Playback)

El **Overlay Loop Inteligente** permite que el video overlay se comporte distinto según el estado del dispositivo:

- **Cue Locked** — punto de tiempo y modo (LOOP / PAUSE) al **bloquear**
- **Cue Unlocked** — punto de tiempo y modo al **desbloquear**
- **Ping-Pong** — ida y vuelta fluida con clip de reversa preprocesado (exportable en el ZIP)
- **Transición suave de loops** — dual MediaPlayer con intercambio de roles:
  - **Normal** — fade-out + fade-in simultáneos (compatible con proyectos anteriores)
  - **Altern** — capa de atrás al 100 % y fade-out del video de encima (sin transparencia intermedia)
- **Soft Start** — fade-in configurable al volver a ser visible (video BG, OL, reloj, capas de imagen y widgets)
- **Delay Start** — retrasos por módulo; con desenfoque del reloj, el reloj espera a que el resto termine su soft start
- **Simulación de bloqueo** en el editor (mismo comportamiento que el dispositivo real)

Ideal para personajes o escenas que “duermen” en la pantalla de bloqueo y “despiertan” al desbloquear.

<p align="center">
  <img src="pictures/imagen_4.png" alt="Pestaña Playback" width="320"/>
</p>

### Reloj avanzado (Clock-OL)

- Formatos de hora: `HH:MM`, **`HH/MM (Vertical)`** con separación ajustable, `HH:MM:SS`, `HH:MM AM/PM`
- Formatos de fecha, intercambiar hora/fecha, superposición y alineación
- **Fuentes** locales + **Galería de Fuentes** (repo de temas) + limpiar fuentes no usadas
- **Fuentes variables** (Roboto Flex, SF Pro variables, etc.): weight, width, optical size, grade y ejes extendidos (GRAD, XOPQ, XTRA, YOPQ, …)
- Tamaños hasta 1000, deformación vertical, colores con alfa, **bordes** solo hacia afuera
- **Modo cristal** + textura PNG dentro del glifo
- **Reflejo** (intensidad, separación, cantidad de degradado)
- **Relieve** de luz
- **Desenfoque de fondo** dentro de los glifos (Off / Soft / Med / Strong), procesado en segundo plano
- Soft start y “habilitar en pantalla de bloqueo”
- Cards expandibles (mostrar [+] / ocultar [-])

<p align="center">
  <img src="pictures/imagen_5.png" alt="Reloj formato vertical" width="240"/>
  &nbsp;
  <img src="pictures/imagen_6.png" alt="Reloj con cristal y reflejo" width="240"/>
</p>

### Capas de imagen (Pics-OL)

- Añadir capas con el botón **+**
- Carga de PNG, JPEG, WebP, GIF, etc.
- Transparencia, X/Y, zoom, rotación
- Orden de apilado respecto a Video-BG, Video-OL, Clock-OL y otras imágenes (diálogo subir/bajar)
- Soft start, **Deshabilitar en pantalla de bloqueo** y **Deshabilitar en Launcher (Desbloqueado)**
- Reset de sliders a valores por defecto

<p align="center">
  <img src="pictures/imagen_7.png" alt="Pestaña Pics-OL" width="320"/>
</p>

### Widgets con fórmulas (Widgets-OL)

Capa de texto/fórmulas inspirada en KLWP/KWGT:

- Fórmulas entre `$ ... $` con funciones `df`, `bi`, `wi`, `mi`, `gv`, `if`, `tc`, operadores matemáticos y lógicos
- Editor de fórmulas **centralizado por categorías** (estilo KLWP)
- Fuentes de texto + **fuentes de íconos** (TTF+JSON estilo IcoMoon), galería online y reasignación de nombres climáticos
- Tamaño, color, borde, rotación, opacidad, **alineación 3×3** (LEFT/CENTER/RIGHT × TOP/MIDDLE/BOTTOM)
- Orden Z respecto a Video-BG, Video-OL, Clock-OL, imágenes y otros widgets
- Soft start, delay, deshabilitar en lock screen y en launcher
- Variaciones de fuente variable (mismos ejes que Clock-OL)
- **Tipo Progreso**: barra lineal/circular, segmentada, gradiente, límites y nivel por fórmula (p. ej. `$bi(level)$`)
- **Música en reproducción** (`mi`): título, artista, álbum, estado, posición, carátula; imagen de capa puede usar fórmula de carátula y actualizarse al cambiar de tema
- Limpiar fuentes de texto e íconos no usadas (conserva las del reloj y widgets en uso)

Ver tabla completa de fórmulas más abajo.

### Animaciones (Animaciones)

Sistema de animaciones por capa inspirado en motores de themes (reacciones + acciones):

| Concepto | Descripción |
|----------|-------------|
| **Capa objetivo** | Video-BG, Video-OL, Clock-OL, cualquier imagen o widget |
| **Reacciones** | Desbloquear, Bucle, Bucle con reversa, Desplazamiento del launcher (pantalla N), Giroscopio (ángulo), Visibilidad del wallpaper, **Fórmula** (`$if(..., 1, 0)$` o `$gv(Nombre)$`) |
| **Acciones** | Desplazamiento, Desplazamiento invertido, Acercar, Alejar, Aparecer, Desaparecer, Rotación |
| **Física** | Velocidad y aceleración/desaceleración en perfil triangular (pico de velocidad a mitad de recorrido) |
| **Retorno** | Checkbox opcional de retorno con animación invertida (no aplica a bucle / bucle con reversa) |
| **Rotación de reloj** | En bucle + rotación: manecillas de hora / minutos / segundos, paso a paso o continuo |
| **Fórmulas de reacción** | Diálogo con **Funciones** (`df`, `wi`, `bi`, `if`, `gv`) y **Variables globales** (fecha, batería, clima, íconos, **`locked`**, bools compartidos) |
| **Rotación instantánea (giroscopio)** | Checkbox **Rotación instantánea directa**: la capa sigue el inclinómetro en tiempo real. **Invertir rotación** para alinear al suelo real (efecto brújula). **Grados de precisión** (0–10°) con histéresis. Velocidad y aceleración con el mismo perfil triangular que la rotación manual. |

El desplazamiento, zoom y fade del **reloj** se interpolan a **~60 FPS** (el bitmap del reloj sigue regenerándose ~1 vez por segundo). Video-BG, Video-OL, imágenes y widgets también reciben transformaciones de animación en el pipeline OpenGL.

**Nombres personalizados** en cards de imagen, widget y animación (tocar el título): se reflejan en diálogos de orden Z y en el selector de capa a animar. Diálogo de posición de capa con altura fija, scroll y botones subir/bajar siempre visibles.

Posiciones unificadas en **X/Y de −300 a +300** (centro = 0) para videos, reloj, imágenes y widgets, con migración automática de proyectos antiguos.

### Efectos (Efectos)

Post-procesado por capa (OpenGL), aplicable a **Video-BG**, **Video-OL**, **Clock-OL**, imágenes y widgets:

| Efecto | Controles |
|--------|-----------|
| **Saturación** | 0 (B&N) … 200 (hiper) |
| **Invertir** | RGB o tono preservando luminancia |
| **Solarizar** | Umbral de luminancia |
| **Tinte** | Color + intensidad + modo mezcla/multiplicar |
| **Matiz (Hue)** | Desplazamiento −180…+180, o **automático** en bucle con velocidad configurable |
| **Máscara de recorte** | PNG blanco/transparente; escala, posición, rotación, invertir; **Ajustar a capa** o conservar aspect ratio |

**Reacciones de efecto** (instantáneas, sin fade):

- **Siempre** — activo permanentemente (default)
- **Desbloquear** — solo con el dispositivo desbloqueado
- **Desplazamiento Bg** — solo en la pantalla N del launcher
- **Fórmula** — solo si la expresión evalúa a `1` / `true` (incluye `$gv(...)$`)

Las texturas de máscara persisten al cambiar de app / recrear el contexto GL. El aspect de la máscara en videos respeta el modo Stretch/Fit/Fill/Original del video.

### Visibilidad de videos (Video-BG / Video-OL)

Además del checkbox de “capa activa” en el título de cada card:

- **Deshabilitar en pantalla de bloqueo** — oculta la capa; el player va a posición 0 y queda en pausa (sin audio)
- **Deshabilitar en Launcher** — oculta al desbloquear; opción de **fade-out** usando la duración de Soft Start de Playback
- Soft start / fade-out alineados entre preview y servicio de wallpaper
- Volumen efectivo aplicado antes de cada `start()` para evitar “pops” de audio en cambios de visibilidad

### Video-BG / Video-OL — activar o desactivar capa

Checkbox en el título de cada card (**activado por defecto**). Al destildar, esa capa **no se renderiza** y su player se pausa (menos carga de CPU/GPU). Útil en lugar de cargar un video negro vacío.

### Audio

- Audio del propio video o **pista externa** por capa (fondo y overlay)
- Volumen independiente y mute
- **Sonido al desbloquear** (tab Playback): reproduce un audio una sola vez al desbloquear

### Proyectos y galerías

- **Guardar** configuración actual
- **Importar / Exportar** ZIP (`project.json` + videos + reversas + audio + fuentes + imágenes + preview)
- **Nuevo proyecto** (factory reset)
- **Galería de Wallpapers** — previews desde el repo de temas; descargar y aplicar
- **Galería de Fuentes** — tipografías online con preview y filtro por nombre
- Videos de reversa (ping-pong) incluidos en export/import
- Rectificado opcional de videos al importar (MP4 ligero, bucles más suaves)
- Importar **GIF → MP4** (opción de relleno chroma para transparencias)

<p align="center">
  <img src="pictures/imagen_8.png" alt="Galería de wallpapers" width="280"/>
  &nbsp;
  <img src="pictures/imagen_9.png" alt="Galería de fuentes" width="280"/>
</p>

### Preview en vivo y splash

- Preview OpenGL del **mismo motor** que el live wallpaper (métricas alineadas a la pantalla real)
- **Splash screen** al abrir la app (`res/drawable/splash.png`)

---

## Requisitos

| | |
|---|---|
| **minSdk** | 26 (Android 8.0) |
| **targetSdk** | 36 |
| **Kotlin** | 2.x |
| **Motor gráfico** | OpenGL ES 2.0 + EGL |
| **Video / audio** | AndroidX Media3 (ExoPlayer) + MediaPlayer |
| **Globals (opcional)** | Romaster Launcher ≥ 1.9.279, misma firma |

---

## Instalación (desarrolladores)

```bash
git clone https://github.com/Romaster1985/Romaster-Live-Wallpaper-Engine.git
cd Romaster-Live-Wallpaper-Engine
./gradlew assembleDebug
```

Abre el proyecto en **Android Studio** (Ladybug o superior) y ejecuta en un dispositivo o emulador con OpenGL ES 2.

**Temas y fuentes públicos** (galerías de la app):

- [Romaster-Live-Wallpaper-Themes](https://github.com/Romaster1985/Romaster-Live-Wallpaper-Themes)

Para usar el live wallpaper:

1. Abre la app y configura video / overlay / reloj / imágenes  
2. Guarda el proyecto  
3. Ajustes del sistema → Fondo de pantalla → Live wallpapers → **Romaster LiveWall Engine (GL)**  

Para **variables globales** con el Launcher: instalá primero Romaster Launcher (misma firma), luego LiveWall.

---

## Estructura del código

```
app/src/main/java/com/romaster/livewallengine/
├── MainActivity.kt / SplashActivity.kt / LiveWallApp.kt
├── model/          # WallpaperProject, capas, clock, cues, formatos
├── project/        # ProjectManager, DefaultProject
├── render/         # GL*, ClockRenderer, shaders, blur, capas de imagen
├── video/          # players, cues, transcoder, GIF→MP4, reverse / ping-pong
├── audio/
├── wallpaper/      # GLWallpaperService (+ Video / Canvas)
├── storage/        # ZIP import/export, directorios
├── gallery/        # ProjectGallery, FontGallery, IconFontGallery
├── formula/        # FormulaEngine (df, bi, wi, mi, gv, if, tc, math)
├── effect/         # EffectEngine, máscaras, FX de color
├── animation/      # AnimationEngine, reacciones y acciones
├── globals/        # SharedGlobalsStore (fachada ContentProvider)
├── weather/        # WeatherProvider (Open-Meteo)
├── ui/             # WallpaperPreviewView, diálogos
├── font/           # FontStorage, IconFontStorage, FontManager (variables)
└── debug/          # FileLogger

com/romaster/sharedglobals/
└── SharedGlobalsClient.kt   # Cliente del ContentProvider del Launcher
```

### Pestañas del editor

| Tab | Contenido |
|-----|-----------|
| **Video-BG** | Video / GIF / pantalla negra, ajuste, escala, posición, audio, visibilidad lock/launcher, reset de tab |
| **Video-OL** | Overlay, chroma, transformaciones, visibilidad lock/launcher, audio, reset de tab |
| **Playback** | Cues, ping-pong, transición suave (Normal/Altern), soft/delay start, sonido al desbloquear, simulación de bloqueo |
| **Clock-OL** | Formatos, fuentes, variables, multicolor, cristal, reflejo, blur, posición, bordes |
| **Pics-OL** | Capas de imagen, orden Z, soft start, lock/launcher (+ fade-out opcional) |
| **Widgets-OL** | Fórmulas KLWP-like, progreso, música (`mi`), fuentes texto/íconos, alineación 3×3, clima, batería |
| **Animaciones** | Reacciones + acciones por capa (videos, reloj, imágenes, widgets), fórmulas con `locked` y `gv` |
| **Efectos** | Saturación, invertir, solarizar, tinte, matiz (auto), máscara de recorte; reacciones Siempre / Desbloquear / Launcher / Fórmula |
| **Globals** | Variables bool compartidas con Romaster Launcher; switch, fórmulas `gv`, crear/eliminar |
| **Proyecto** | Guardar, importar, exportar, nuevo, galería de wallpapers |
| **Settings** | Idioma, limpiar fuentes, información del dispositivo, Acerca de |

---

## Formato de proyecto (ZIP)

```
proyecto.zip
├── project.json       # Capas, cues, clock, fades, ping-pong, imágenes, widgets, animaciones…
├── preview.png        # Miniatura del diseño
├── videos/            # wallpaper_video, overlay_video, reversas
├── audio/             # Pistas externas (opcional)
├── fonts/             # Tipografías de texto (reloj / widgets)
├── icons/             # Fuentes de íconos (TTF+JSON) de widgets
├── images/            # Capas Pics-OL (opcional)
└── masks/             # Máscaras de recorte (Efectos)
```

---

## Servicios de wallpaper

| Servicio | Uso |
|----------|-----|
| **GLWallpaperService** | Motor completo OpenGL (**recomendado**) |
| **VideoWallpaperService** | Variante más simple basada en video |
| **CanvasWallpaperService** | Variante Canvas 2D |

---

## Motor de fórmulas (Widgets-OL)

Sintaxis inspirada en KLWP. El texto **fuera** de `$...$` es literal (incluye saltos de línea con Enter). **Dentro** de cada par `$...$` se evalúan funciones, operadores y condiciones.

### Funciones

| Fórmula | Resultado / descripción |
|---------|-------------------------|
| `$df(hh:mm)$` | Hora 24 h con dos dígitos (ej. `17:05`) |
| `$df(HH:mm)$` | Igual que `hh`/`HH` (hora 0–23 rellenada) |
| `$df(h:m)$` | Hora y minutos sin ceros a la izquierda |
| `$df(hh:mm:ss)$` / `$df(ss)$` | Con segundos |
| `$df(EEEE)$` | Día de la semana largo (ej. `jueves`) |
| `$df(EEE)$` | Día de la semana corto |
| `$df(dd)$` / `$df(d)$` | Día del mes (con/sin cero) |
| `$df(MMMM)$` / `$df(MMM)$` | Mes largo / corto |
| `$df(yyyy)$` / `$df(yy)$` | Año 4 / 2 dígitos |
| `$df(EEEE), df(dd) df(MMM) df(yyyy)$` | Varias piezas en un solo bloque |
| `$df(yyyy)+4$` | Aritmética sobre el resultado (→ año + 4) |
| `$bi(level)$` | Nivel de batería 0–100 |
| `$bi(level)$%` | Nivel con sufijo literal `%` |
| `$bi(charging)$` | `1` cargando/lleno, `0` si no |
| `$bi(temp)$` / `$bi(tempc)$` | Temperatura de batería (°C, entero) |
| `$bi(volt)$` | Voltaje de batería (mV del sistema) |
| `$wi(temp)$` / `$wi(tempc)$` | Temperatura ambiente °C (Open-Meteo) |
| `$wi(tempf)$` | Temperatura °F |
| `$wi(icon)$` | Clave de ícono KLWP (`CLEAR`, `RAIN`, `TSTORM`, …) |
| `$wi(humidity)$` | Humedad relativa % |
| `$wi(wind)$` | Viento |
| `$wi(feels)$` / `$wi(feelsc)$` | Sensación térmica |
| `$mi(...)$` | Metadatos de música en reproducción (título, artista, álbum, estado, carátula, …) |
| `$gv(Nombre)$` | Bool compartido con Romaster Launcher (`1` / `0`) |
| `$gv(Nombre)<-1$` | Asigna `true` al bool compartido |
| `$gv(Nombre)<-0$` | Asigna `false` al bool compartido |
| `$if(cond, sí, no)$` | Condicional; el branch elegido se evalúa de nuevo |
| `$"texto"$` | Literal: no se calcula (ej. `$"20*2+5"$` → `20*2+5`) |
| `$locked$` / `locked` | `1` si el dispositivo (o la simulación) está bloqueado, `0` si no |

### Operadores y condiciones

| Operador | Uso |
|----------|-----|
| `+` `-` `*` `/` | Aritmética dentro de `$...$` |
| `( )` | Agrupación |
| `==` `!=` `<` `>` `<=` `>=` | Comparación (números o texto) |
| `&` / `and` | AND lógico en condiciones de `if` |
| `\|` / `or` | OR lógico |

**Ejemplos**

```
$df(hh:mm)$
Bat: $bi(level)$%
$if(bi(level)<20, LOW, OK)$
$wi(icon)$   → RAIN  (o el glifo si usás fuente de íconos)
$df(yyyy)+4$
$gv(Wallpaper SW)$
$if(gv(Wallpaper SW)=1, ON, OFF)$
$gv(Wallpaper SW)<-1$
```

Claves de clima (`$wi(icon)$`) alineadas con KLWP:  
`CLEAR`, `PCLOUDY`, `MCLOUDY`, `FOG`, `WINDY`, `RAIN`, `SHOWER`, `SLEET`, `SNOW`, `LSNOW`, `HAIL`, `TSTORM`, `TSHOWER`, `TORNADO`, `UNKNOWN`.

---

### Idiomas

- Selector de idioma en la pestaña **Settings**
- Idiomas: **Deutsch [DE]**, **English [EN]**, **Español [ES]**, **Français [FR]**, **Italiano [IT]**, **日本語 [JP]**, **Português [BR]**, **Русский [RU]**, **中文 [CN]**
- Interfaz del editor, diálogos, toasts, galerías y textos de progreso traducidos
- Cambio de idioma en caliente (recreación de Activity)
- Condición climática `$wi(cond)$` traducida al idioma de la app (claves WMO + strings)
- Etiquetas técnicas del panel de información del dispositivo se mantienen en inglés

### Chroma key (Video-OL)

- Selector de color sobre frames del video overlay
- Botón **Editar HEX** para introducir el color manualmente
- Muestreo denso de frames al mover el slider de tiempo

---

## Stack técnico

- **Kotlin** + AndroidX (AppCompat, Material 3)  
- **OpenGL ES 2** (EGL, texturas OES, shaders de video, croma y cristal)  
- **Media3 ExoPlayer** + MediaPlayer  
- **Kotlinx Serialization** (`project.json`)  
- **ColorPickerView** (Skydoves)  
- **ContentProvider / ContentObserver** para globales compartidas con Romaster Launcher  
- Procesado en segundo plano del reloj (bitmap buffer) y blur de backdrop  
- Ciclo de vida del surface con generaciones de **RenderThread**  

---

## Historial de versiones

### 1.0.0-beta9

- **Shared Globals** con Romaster Launcher vía ContentProvider (sin archivos en Documents)
- Tab **Globals**: lista unificada, switch, fórmulas `gv`, crear/renombrar/eliminar
- `$gv(Nombre)$` y `$gv(Nombre)<-valor$` en widgets, animaciones y efectos
- ContentObserver para actualización en tiempo real entre apps
- UI de globals simplificada (sin modos listen/write/shared)
- Documentación de integración Launcher ↔ LiveWall

### 1.0.0-beta3

- **Tab Efectos**: saturación, invertir, solarizar, tinte, matiz (manual y **automático**), máscara de recorte (PNG)
- Efectos aplicables a Video-BG, Video-OL, Clock-OL, imágenes y widgets; aspect correcto en videos; persistencia de máscaras al recrear GL
- **Reacciones de efecto**: Siempre, Desbloquear, Desplazamiento Bg, Fórmula
- **Widgets de progreso** (lineal/circular, segmentos, gradiente, bordes)
- **Música** (`mi`): metadatos + carátula actualizable en capas de imagen
- Editor de fórmulas centralizado por categorías; más funciones estilo KLWP
- Reloj multicolor; fecha en mayúsculas / capitalizar / sin diacríticos

### 1.0.0-beta2

- **Giroscopio → Rotación instantánea directa**: seguimiento en vivo del inclinómetro
- **Invertir rotación**: alinear capa al suelo real (piso paralelo / flecha al cielo)
- **Grados de precisión** (0–10°) con bandas de histéresis; reanclaje al cambiar la precisión
- Aceleración/desaceleración del gyro con la **misma cinemática** que la rotación manual
- Nombres personalizados de capas (imagen / widget / animación) y diálogo de orden Z con scroll fijo
- Estabilidad de visibilidad Video-BG/OL, audio en 0 y preview vs servicio

### 1.0.0-beta1

Primera **beta** pública: el motor de composición y el editor se consideran feature-complete para el ciclo 1.0; se prioriza estabilidad y pulido frente a features rotas.

- **Tab Animaciones**: reacciones (desbloqueo, bucle, bucle+reversa, launcher, giroscopio, visibilidad, fórmula) y acciones (desplazamiento, inverso, zoom, fade, rotación, manecillas de reloj)
- Animaciones aplicadas a Video-BG, Video-OL, Clock-OL, imágenes y widgets; reloj a **60 FPS** en transformaciones
- Posiciones X/Y unificadas **−300…300** (centro 0) con compatibilidad de proyectos antiguos
- Visibilidad avanzada Video-BG/OL (lock, launcher, fade-out, pause en 0, audio silencioso)
- Fórmulas: selectores de **Funciones** y **Variables globales**; variable **`locked`**
- Soft start / delay / soft-end y simulación de bloqueo alineados entre preview y servicio

### 1.0.0-alpha4

- **Más idiomas**: DE, EN, ES, FR, IT, JA, PT-BR, RU, ZH (selector ordenado alfabéticamente por etiqueta)
- Portugués de Brasil **[BR]** añadido
- Árabe retirado temporalmente (problemas de RTL / espejo de UI)
- **`$wi(cond)$` localizado** según el idioma de la app (antes fijo en español)
- Render de widgets en preview/wallpaper respeta el locale de la app (`LocaleHelper.wrap`)
- Invalidación del cache de clima al cambiar de idioma
- Botones de presets de fórmulas menos redondeados (esquinas ~6 dp) para evitar texto cortado

### 1.0.0-alpha3

- **Localización ES/EN** de casi toda la UI (tabs, diálogos, galerías, toasts, presets de fórmulas)
- Tab **Settings**: idioma, limpiar fuentes, información del dispositivo, Acerca de
- Mejoras en **Chroma color picker**: edición HEX y más frames al scrub del video
- Diálogo de ejes de fuentes variables con texto enriquecido (HTML + scroll)
- Correcciones de crashes en color picker / chroma picker (contexto de diálogos, Material Slider)

### 1.0.0-alpha2

- Widgets-OL (fórmulas, clima Open-Meteo, fuentes de íconos)
- Crossfade de loops (Normal / Altern), ping-pong, soft/delay start ampliado
- Reloj: cristal, reflejo, blur, fuentes variables, formato vertical HH/MM
- Galerías de proyectos, fuentes e íconos (repo de temas)

---

## Licencia

Consulta el archivo [LICENSE](LICENSE).

Este proyecto incluye **ColorPickerView** (skydoves) bajo Apache License 2.0.

```
Copyright 2026 Román Ignacio Romero (Romaster)
Licensed under the Apache License 2.0
```

---

## Autor

**Romaster** ([@Romaster1985](https://github.com/Romaster1985))

Ideas, issues y pull requests son bienvenidos.

English version: [README-EN.md](README-EN.md)
