# Romaster LiveWall Engine

<p align="center">
  <img src="pictures/imagen_10.png" alt="Romaster LiveWall Engine" width="360"/>
</p>

**Live wallpaper engine and editor for Android** with background video, video overlay, image layers, **formula widgets (KLWP-style)**, **progress widgets**, **per-layer effects** (saturation, hue, tint, clip mask…), **animation system** (reactions + actions), advanced clock (glass, reflection, variable fonts, multicolor), lock-screen-reactive playback, **now-playing music** detection, **shared global bools with Romaster Launcher**, online galleries, and importable/exportable projects.

> Build multi-layer animated wallpapers with chroma key, independent audio, ping-pong, loop crossfade, soft start, time/battery/weather widgets, and different behaviour when the phone is locked or unlocked. Together with **Romaster Launcher**, a home-screen switch can drive wallpaper animations and effects in real time.

**Current version:** `1.0.0-beta9` (versionCode 13)

<p align="center">
  <img src="pictures/imagen_1.png" alt="Editor with live preview" width="280"/>
  &nbsp;
  <img src="pictures/imagen_2.png" alt="Live wallpaper on home / lock screen" width="280"/>
</p>

---

## Features

### Composition layers (OpenGL ES 2)

| Layer | Description |
|------|-------------|
| **Background video (Video-BG)** | Full-screen main video. Stretch / Fit / Fill / Free, scale, position, audio. Import **video**, **GIF** (→ MP4) or **black screen**; factory reset for the tab. |
| **Video overlay (Video-OL)** | Second video layer: position, scale, rotation, opacity, **chroma key**, audio, hide on lock screen. Same load/GIF/black/reset options. |
| **Clock / date (Clock-OL)** | Clock and date with fonts (fixed and **variable**), **multicolor**, outlines, formats (including **vertical HH/MM**), uppercase/capitalize/strip diacritics on date, glass mode, texture, reflection, light emboss, background blur inside glyphs, soft start. |
| **Images (Pics-OL)** | Independent image/GIF layers: transparency, position, zoom, rotation, Z-order vs Video-BG, Video-OL and Clock-OL, soft start and lock-screen visibility. |

<p align="center">
  <img src="pictures/imagen_3.png" alt="Layer composition" width="320"/>
</p>

### Shared global variables (Romaster Launcher ↔ LiveWall)

LiveWall and **Romaster Launcher** share the **same boolean variables** in real time. Create a bool in one app and it appears in the other; either side can change the value.

| | |
|---|---|
| **Transport** | Launcher ContentProvider (`content://com.romaster.launcher.sharedglobals/bools`) + ContentObserver |
| **Permission** | `com.romaster.permission.SHARED_GLOBALS` (same signing certificate) |
| **Globals tab** | Unified list, on/off switch, optional assignment formula, create / rename / delete |
| **Formulas** | Read `$gv(Name)$` → `1`/`0`; assign `$gv(Name)<-1$` / `<-0$` |

Typical use: a Launcher widget acts as a home-screen switch; a wallpaper animation or effect reacts with `$gv(Wallpaper SW)$`.

<p align="center">
  <img src="pictures/20270101_153546.jpg" alt="Launcher + LiveWall" width="480"/>
</p>

<p align="center">
  <img src="pictures/20270101_145534.jpg" alt="Global created in Launcher appears in LiveWall" width="480"/>
</p>

<p align="center">
  <img src="pictures/20270101_151702.jpg" alt="gv formula in animations" width="480"/>
</p>

<p align="center">
  <img src="pictures/20270101_143100.jpg" alt="Wallpaper ANIM ON vs OFF" width="480"/>
</p>

**Requirements:** Romaster Launcher ≥ 1.9.279, same signing key, install the Launcher first.

### Reactive playback (Playback)

**Smart Overlay Loop** makes the overlay video behave differently depending on device state:

- **Cue Locked** — time point and mode (LOOP / PAUSE) when **locked**
- **Cue Unlocked** — time point and mode when **unlocked**
- **Ping-Pong** — smooth back-and-forth with a preprocessed reverse clip (included in the project ZIP)
- **Smooth loop transition** — dual MediaPlayer with role swap:
  - **Normal** — simultaneous fade-out + fade-in (compatible with older projects)
  - **Altern** — back layer at 100% opacity while the top video fades out (no mid-transition transparency)
- **Soft Start** — configurable fade-in when becoming visible (BG, OL, clock, image layers and widgets)
- **Delay Start** — per-module delays; with clock blur enabled, the clock waits until other modules finish soft start
- **Lock simulation** in the editor (same behaviour as a real device)

Ideal for characters or scenes that “sleep” on the lock screen and “wake up” on unlock.

<p align="center">
  <img src="pictures/imagen_4.png" alt="Playback tab" width="320"/>
</p>

### Advanced clock (Clock-OL)

- Time formats: `HH:MM`, **`HH/MM (Vertical)`** with adjustable spacing, `HH:MM:SS`, `HH:MM AM/PM`
- Date formats, swap time/date, overlap and alignment
- Local **fonts** + **Font Gallery** (themes repo) + clear unused fonts
- **Variable fonts** (Roboto Flex, SF Pro variables, etc.): weight, width, optical size, grade and extended axes (GRAD, XOPQ, XTRA, YOPQ, …)
- Sizes up to 1000, vertical deformation, colors with alpha, **outlines** growing outward only
- **Glass mode** + PNG texture inside the glyph
- **Reflection** (intensity, separation, fade amount)
- **Light emboss**
- **Background blur** inside glyphs (Off / Soft / Med / Strong), processed off the main thread
- Soft start and “enable on lock screen”
- Expandable cards (show [+] / hide [-])

<p align="center">
  <img src="pictures/imagen_5.png" alt="Vertical clock format" width="240"/>
  &nbsp;
  <img src="pictures/imagen_6.png" alt="Clock with glass and reflection" width="240"/>
</p>

### Image layers (Pics-OL)

- Add layers with the **+** button
- PNG, JPEG, WebP, GIF, etc.
- Transparency, X/Y, zoom, rotation
- Z-order vs Video-BG, Video-OL, Clock-OL and other images (move up/down dialog)
- Soft start, **Disable on lock screen** and **Disable on Launcher (Unlocked)**
- Slider reset buttons to defaults

<p align="center">
  <img src="pictures/imagen_7.png" alt="Pics-OL tab" width="320"/>
</p>

### Formula widgets (Widgets-OL)

Text/formula layer inspired by KLWP/KWGT:

- Formulas between `$ ... $` with `df`, `bi`, `wi`, `mi`, `gv`, `if`, `tc`, math and logic operators
- **Category-based formula editor** (KLWP-style)
- Text fonts + **icon fonts** (TTF+JSON IcoMoon-style), online gallery and weather icon name remapping
- Size, color, outline, rotation, opacity, **3×3 alignment** (LEFT/CENTER/RIGHT × TOP/MIDDLE/BOTTOM)
- Z-order vs Video-BG, Video-OL, Clock-OL, images and other widgets
- Soft start, delay, disable on lock screen and on launcher
- Variable font axes (same as Clock-OL)
- **Progress type**: linear/circular bar, segmented, gradient, min/max/level from formulas (e.g. `$bi(level)$`)
- **Now playing** (`mi`): title, artist, album, state, position, cover art; image layers can use a cover formula and refresh when the track changes
- Clear unused text and icon fonts (keeps fonts in use by clock and widgets)

See the full formula table below.

### Animations

Theme-engine style animations per layer (reactions + actions):

| Concept | Description |
|----------|-------------|
| **Target layer** | Video-BG, Video-OL, Clock-OL, any image or widget |
| **Reactions** | Unlock, Loop, Loop with reverse, Launcher scroll (page N), Gyroscope (angle), Wallpaper visibility, **Formula** (`$if(..., 1, 0)$` or `$gv(Name)$`) |
| **Actions** | Translate, Inverse translate, Zoom in, Zoom out, Appear, Disappear, Rotate |
| **Physics** | Speed and accel/decel with a triangular profile (peak speed at mid-travel) |
| **Return** | Optional reverse-return checkbox (not used for loop / loop-with-reverse) |
| **Clock hands** | Loop + rotate: hour / minute / second hands, step or continuous |
| **Reaction formulas** | Dialog with **Functions** (`df`, `wi`, `bi`, `if`, `gv`) and **Global variables** (date, battery, weather, icons, **`locked`**, shared bools) |
| **Instant gyro rotation** | **Direct instant rotation**: layer follows the inclinometer live. **Invert rotation** to stay aligned with the real ground (compass-like). **Precision degrees** (0–10°) with hysteresis. Speed/accel use the same triangular profile as manual rotation. |

Clock translate/zoom/fade interpolate at **~60 FPS** (clock bitmap still regenerates about once per second). Video-BG, Video-OL, images and widgets also receive animation transforms in the OpenGL pipeline.

**Custom names** on image, widget and animation cards (tap the title): reflected in Z-order dialogs and the “layer to animate” picker. Layer-position dialog with fixed height, scroll, and always-visible up/down buttons.

Unified positions **X/Y from −300 to +300** (center = 0) for videos, clock, images and widgets, with automatic migration of older projects.

### Effects

Per-layer OpenGL post-process, applicable to **Video-BG**, **Video-OL**, **Clock-OL**, images and widgets:

| Effect | Controls |
|--------|-----------|
| **Saturation** | 0 (B&W) … 200 (hyper) |
| **Invert** | RGB or hue-preserving luminance flip |
| **Solarize** | Luminance threshold |
| **Tint** | Color + strength + mix/multiply |
| **Hue** | Shift −180…+180, or **automatic** loop with configurable speed |
| **Clip mask** | White/transparent PNG; scale, position, rotation, invert; **Fit to layer** or keep mask aspect ratio |

**Effect reactions** (instant, no fade):

- **Always** — permanently on (default)
- **Unlock** — only while the device is unlocked
- **Home scroll** — only on launcher page N
- **Formula** — only when the expression evaluates to `1` / `true` (including `$gv(...)$`)

Mask textures survive app switches / GL context recreation. Video mask aspect respects Stretch/Fit/Fill/Original.

### Video visibility (Video-BG / Video-OL)

In addition to the “layer active” checkbox on each card title:

- **Disable on lock screen** — hides the layer; player seeks to 0 and pauses (no audio)
- **Disable on Launcher** — hides when unlocked; optional **fade-out** using Playback Soft Start duration
- Soft start / fade-out aligned between preview and wallpaper service
- Effective volume applied before every `start()` to avoid audio pops on visibility changes

### Video-BG / Video-OL — enable or disable layer

Checkbox on each card title (**on by default**). When off, that layer is **not rendered** and its player is paused (less CPU/GPU load). Useful instead of loading an empty black video.

### Audio

- Video audio or **external track** per layer (background and overlay)
- Independent volume and mute
- **Unlock sound** (Playback tab): plays once when the device unlocks

### Projects and galleries

- **Save** current configuration
- **Import / Export** ZIP (`project.json` + videos + reverses + audio + fonts + images + preview)
- **New project** (factory reset)
- **Wallpaper Gallery** — previews from the themes repo; download and apply
- **Font Gallery** — online typefaces with preview and name filter
- Ping-pong reverse videos included in export/import
- Optional re-encode on video import (lighter MP4, smoother loops)
- **GIF → MP4** import (optional chroma fill for transparency)

<p align="center">
  <img src="pictures/imagen_8.png" alt="Wallpaper gallery" width="280"/>
  &nbsp;
  <img src="pictures/imagen_9.png" alt="Font gallery" width="280"/>
</p>

### Live preview and splash

- OpenGL preview using the **same engine** as the live wallpaper (metrics aligned to the real screen)
- **Splash screen** on app launch (`res/drawable/splash.png`)

---

## Requirements

| | |
|---|---|
| **minSdk** | 26 (Android 8.0) |
| **targetSdk** | 36 |
| **Kotlin** | 2.x |
| **Graphics** | OpenGL ES 2.0 + EGL |
| **Video / audio** | AndroidX Media3 (ExoPlayer) + MediaPlayer |
| **Globals (optional)** | Romaster Launcher ≥ 1.9.279, same signature |

---

## Setup (developers)

```bash
git clone https://github.com/Romaster1985/Romaster-Live-Wallpaper-Engine.git
cd Romaster-Live-Wallpaper-Engine
./gradlew assembleDebug
```

Open the project in **Android Studio** (Ladybug or newer) and run on a device or emulator with OpenGL ES 2.

**Public themes and fonts** (in-app galleries):

- [Romaster-Live-Wallpaper-Themes](https://github.com/Romaster1985/Romaster-Live-Wallpaper-Themes)

To use the live wallpaper:

1. Open the app and configure video / overlay / clock / images  
2. Save the project  
3. System settings → Wallpaper → Live wallpapers → **Romaster LiveWall Engine (GL)**  

For **shared globals** with the Launcher: install Romaster Launcher first (same signature), then LiveWall.

---

## Code structure

```
app/src/main/java/com/romaster/livewallengine/
├── MainActivity.kt / SplashActivity.kt / LiveWallApp.kt
├── model/          # WallpaperProject, layers, clock, cues, formats
├── project/        # ProjectManager, DefaultProject
├── render/         # GL*, ClockRenderer, shaders, blur, image layers
├── video/          # players, cues, transcoder, GIF→MP4, reverse / ping-pong
├── audio/
├── wallpaper/      # GLWallpaperService (+ Video / Canvas)
├── storage/        # ZIP import/export, directories
├── gallery/        # ProjectGallery, FontGallery, IconFontGallery
├── formula/        # FormulaEngine (df, bi, wi, mi, gv, if, tc, math)
├── effect/         # EffectEngine, masks, color FX
├── animation/      # AnimationEngine, reactions and actions
├── globals/        # SharedGlobalsStore (ContentProvider facade)
├── weather/        # WeatherProvider (Open-Meteo)
├── ui/             # WallpaperPreviewView, dialogs
├── font/           # FontStorage, IconFontStorage, FontManager (variables)
└── debug/          # FileLogger

com/romaster/sharedglobals/
└── SharedGlobalsClient.kt   # Client for the Launcher ContentProvider
```

### Editor tabs

| Tab | Content |
|-----|-----------|
| **Video-BG** | Video / GIF / black screen, fit, scale, position, audio, lock/launcher visibility, tab reset |
| **Video-OL** | Overlay, chroma, transforms, lock/launcher visibility, audio, tab reset |
| **Playback** | Cues, ping-pong, smooth transition (Normal/Altern), soft/delay start, unlock sound, lock simulation |
| **Clock-OL** | Formats, fonts, variables, multicolor, glass, reflection, blur, position, outlines |
| **Pics-OL** | Image layers, Z-order, soft start, lock/launcher (+ optional fade-out) |
| **Widgets-OL** | KLWP-like formulas, progress, music (`mi`), text/icon fonts, 3×3 alignment, weather, battery |
| **Animations** | Per-layer reactions + actions (videos, clock, images, widgets), formulas with `locked` and `gv` |
| **Effects** | Saturation, invert, solarize, tint, hue (auto), clip mask; reactions Always / Unlock / Launcher / Formula |
| **Globals** | Shared bools with Romaster Launcher; switch, `gv` formulas, create/delete |
| **Project** | Save, import, export, new, wallpaper gallery |
| **Settings** | Language, clear fonts, device info, About |

---

## Project ZIP format

```
project.zip
├── project.json       # Layers, cues, clock, fades, ping-pong, images, widgets, animations…
├── preview.png        # Design thumbnail
├── videos/            # wallpaper_video, overlay_video, reverses
├── audio/             # External tracks (optional)
├── fonts/             # Text fonts (clock / widgets)
├── icons/             # Icon fonts (TTF+JSON) for widgets
├── images/            # Pics-OL layers (optional)
└── masks/             # Clip masks (Effects)
```

---

## Wallpaper services

| Service | Use |
|----------|-----|
| **GLWallpaperService** | Full OpenGL engine (**recommended**) |
| **VideoWallpaperService** | Simpler video-based variant |
| **CanvasWallpaperService** | Canvas 2D variant |

---

## Formula engine (Widgets-OL)

KLWP-inspired syntax. Text **outside** `$...$` is literal (including line breaks from Enter). **Inside** each `$...$` pair, functions, operators and conditions are evaluated.

### Functions

| Formula | Result / description |
|---------|-------------------------|
| `$df(hh:mm)$` | 24h time, two digits (e.g. `17:05`) |
| `$df(HH:mm)$` | Same as `hh`/`HH` (hour 0–23 padded) |
| `$df(h:m)$` | Hour and minutes without leading zeros |
| `$df(hh:mm:ss)$` / `$df(ss)$` | With seconds |
| `$df(EEEE)$` | Full weekday name |
| `$df(EEE)$` | Short weekday |
| `$df(dd)$` / `$df(d)$` | Day of month (with/without zero) |
| `$df(MMMM)$` / `$df(MMM)$` | Full / short month |
| `$df(yyyy)$` / `$df(yy)$` | Year 4 / 2 digits |
| `$df(EEEE), df(dd) df(MMM) df(yyyy)$` | Several pieces in one block |
| `$df(yyyy)+4$` | Arithmetic on the result (→ year + 4) |
| `$bi(level)$` | Battery level 0–100 |
| `$bi(level)$%` | Level with literal `%` suffix |
| `$bi(charging)$` | `1` if charging/full, else `0` |
| `$bi(temp)$` / `$bi(tempc)$` | Battery temperature (°C, integer) |
| `$bi(volt)$` | Battery voltage (system mV) |
| `$wi(temp)$` / `$wi(tempc)$` | Ambient temperature °C (Open-Meteo) |
| `$wi(tempf)$` | Temperature °F |
| `$wi(icon)$` | KLWP-style icon key (`CLEAR`, `RAIN`, `TSTORM`, …) |
| `$wi(humidity)$` | Relative humidity % |
| `$wi(wind)$` | Wind |
| `$wi(feels)$` / `$wi(feelsc)$` | Feels-like temperature |
| `$mi(...)$` | Now-playing metadata (title, artist, album, state, cover, …) |
| `$gv(Name)$` | Bool shared with Romaster Launcher (`1` / `0`) |
| `$gv(Name)<-1$` | Assign `true` to the shared bool |
| `$gv(Name)<-0$` | Assign `false` to the shared bool |
| `$if(cond, yes, no)$` | Conditional; chosen branch is evaluated again |
| `$"text"$` | Literal: not calculated (e.g. `$"20*2+5"$` → `20*2+5`) |
| `$locked$` / `locked` | `1` if the device (or simulation) is locked, else `0` |

### Operators and conditions

| Operator | Use |
|----------|-----|
| `+` `-` `*` `/` | Arithmetic inside `$...$` |
| `( )` | Grouping |
| `==` `!=` `<` `>` `<=` `>=` | Comparison (numbers or text) |
| `&` / `and` | Logical AND in `if` conditions |
| `\|` / `or` | Logical OR |

**Examples**

```
$df(hh:mm)$
Bat: $bi(level)$%
$if(bi(level)<20, LOW, OK)$
$wi(icon)$   → RAIN  (or the glyph if using an icon font)
$df(yyyy)+4$
$gv(Wallpaper SW)$
$if(gv(Wallpaper SW)=1, ON, OFF)$
$gv(Wallpaper SW)<-1$
```

Weather keys (`$wi(icon)$`) aligned with KLWP:  
`CLEAR`, `PCLOUDY`, `MCLOUDY`, `FOG`, `WINDY`, `RAIN`, `SHOWER`, `SLEET`, `SNOW`, `LSNOW`, `HAIL`, `TSTORM`, `TSHOWER`, `TORNADO`, `UNKNOWN`.

---

### Languages

- Language selector on the **Settings** tab
- Languages: **Deutsch [DE]**, **English [EN]**, **Español [ES]**, **Français [FR]**, **Italiano [IT]**, **日本語 [JP]**, **Português [BR]**, **Русский [RU]**, **中文 [CN]**
- Editor UI, dialogs, toasts, galleries and progress texts are translated
- Hot language switch (Activity recreation)
- Weather condition `$wi(cond)$` localized to the app language (WMO keys + strings)
- Technical labels on the device info panel stay in English

### Chroma key (Video-OL)

- Color picker over overlay video frames
- **Edit HEX** for manual color entry
- Dense frame sampling while scrubbing time

---

## Tech stack

- **Kotlin** + AndroidX (AppCompat, Material 3)  
- **OpenGL ES 2** (EGL, OES textures, video/chroma/glass shaders)  
- **Media3 ExoPlayer** + MediaPlayer  
- **Kotlinx Serialization** (`project.json`)  
- **ColorPickerView** (Skydoves)  
- **ContentProvider / ContentObserver** for shared globals with Romaster Launcher  
- Background clock bitmap buffer and backdrop blur processing  
- Surface lifecycle with **RenderThread** generations  

---

## Version history

### 1.0.0-beta9

- **Shared Globals** with Romaster Launcher via ContentProvider (no Documents files)
- **Globals** tab: unified list, switch, `gv` formulas, create/rename/delete
- `$gv(Name)$` and `$gv(Name)<-value$` in widgets, animations and effects
- ContentObserver for real-time updates between apps
- Simplified globals UI (no listen/write/shared modes)
- Launcher ↔ LiveWall integration docs

### 1.0.0-beta3

- **Effects tab**: saturation, invert, solarize, tint, hue (manual and **auto**), clip mask (PNG)
- Effects on Video-BG, Video-OL, Clock-OL, images and widgets; correct aspect on videos; mask persistence across GL recreation
- **Effect reactions**: Always, Unlock, Home scroll, Formula
- **Progress widgets** (linear/circular, segments, gradient, borders)
- **Music** (`mi`): metadata + cover art refreshable on image layers
- Category-based formula editor; more KLWP-style functions
- Multicolor clock; date uppercase / capitalize / strip diacritics

### 1.0.0-beta2

- **Gyroscope → direct instant rotation**: live inclinometer tracking
- **Invert rotation**: align layer to real ground (floor parallel / arrow to sky)
- **Precision degrees** (0–10°) with hysteresis bands; re-anchor when precision changes
- Gyro accel/decel with the **same kinematics** as manual rotation
- Custom layer names (image / widget / animation) and fixed-scroll Z-order dialog
- Video-BG/OL visibility stability, muted audio at 0, preview vs service

### 1.0.0-beta1

First public **beta**: composition engine and editor treated as feature-complete for the 1.0 cycle; focus on stability and polish.

- **Animations tab**: reactions (unlock, loop, loop+reverse, launcher, gyro, visibility, formula) and actions (translate, inverse, zoom, fade, rotate, clock hands)
- Animations on Video-BG, Video-OL, Clock-OL, images and widgets; clock transforms at **60 FPS**
- Unified X/Y **−300…300** (center 0) with legacy project compatibility
- Advanced Video-BG/OL visibility (lock, launcher, fade-out, pause at 0, silent audio)
- Formulas: **Functions** and **Global variables** pickers; **`locked`** variable
- Soft start / delay / soft-end and lock simulation aligned between preview and service

### 1.0.0-alpha4

- **More languages**: DE, EN, ES, FR, IT, JA, PT-BR, RU, ZH (alphabetically sorted labels)
- Brazilian Portuguese **[BR]** added
- Arabic temporarily removed (RTL / mirrored UI issues)
- **`$wi(cond)$` localized** to the app language (was fixed Spanish)
- Widget render in preview/wallpaper respects app locale (`LocaleHelper.wrap`)
- Weather cache invalidated on language change
- Formula preset buttons less rounded (~6 dp corners) to avoid clipped text

### 1.0.0-alpha3

- **ES/EN localization** of almost the entire UI (tabs, dialogs, galleries, toasts, formula presets)
- **Settings** tab: language, clear fonts, device info, About
- **Chroma color picker** improvements: HEX edit and denser frame scrub
- Variable-font axes dialog with rich text (HTML + scroll)
- Crash fixes in color picker / chroma picker (dialog context, Material Slider)

### 1.0.0-alpha2

- Widgets-OL (formulas, Open-Meteo weather, icon fonts)
- Loop crossfade (Normal / Altern), ping-pong, expanded soft/delay start
- Clock: glass, reflection, blur, variable fonts, vertical HH/MM
- Project, font and icon galleries (themes repo)

---

## License

See [LICENSE](LICENSE).

This project includes **ColorPickerView** (skydoves) under the Apache License 2.0.

```
Copyright 2026 Román Ignacio Romero (Romaster)
Licensed under the Apache License 2.0
```

---

## Author

**Romaster** ([@Romaster1985](https://github.com/Romaster1985))

Ideas, issues and pull requests are welcome.

Versión en español: [README.md](README.md)
