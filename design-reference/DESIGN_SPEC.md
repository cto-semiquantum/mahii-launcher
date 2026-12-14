# MAHII Launcher — Visual Design Specification

## 1. Design Identity & Color System
- **Brand:** MAHII Launcher
- **Aesthetic:** Premium futuristic Android OS layer with refined glassmorphism, subtle ambient lighting, and zero visual clutter.
- **Core Palette:**
  - **Midnight Black (Background):** `#08050D`
  - **Deep Purple (Glassmorphic Surface):** `#21152F` (typically `70%–85%` alpha with `1dp` border)
  - **Neon Violet (Primary Accent / Active State):** `#8B5CF6`
  - **Lavender Highlights (Secondary Accent / Borders):** `#D8A5FF`
  - **Primary Text:** `#F5F0FF`
  - **Secondary Text:** `#B8A6D9`
  - **Glass Border:** `#D8A5FF` at `14%–20%` opacity (`1.dp`)

## 2. Shape, Spacing & Typography
- **Corner Radii:**
  - Large cards / Widgets / Quick Settings tiles: `24.dp`
  - Search bars / Category pills: `28.dp` (pill)
  - App icons / Folder containers: `16.dp`–`18.dp`
  - Bottom floating dock: `28.dp`
- **Spacing Scale:** `4.dp`, `8.dp`, `12.dp`, `16.dp`, `20.dp`, `24.dp`
- **Typography:** Clean geometric sans-serif with light/regular display weights for clock (`64.sp`, `-2.sp` tracking), medium section headers (`18.sp`–`20.sp`), and crisp `12.sp`–`14.sp` labels.

## 3. Screen-by-Screen Architecture

### 01. Home Screen (`01_home_screen.png`)
- **Top:** Large digital clock, date, and compact weather pill.
- **Middle:** Organized glassmorphic app folders (Social, Work, Media) and pinned shortcuts.
- **Search:** Floating glassmorphic search bar above the dock.
- **Dock:** Floating 4–5 icon glassmorphic dock with subtle violet top highlight.

### 02. App Drawer (`02_app_drawer.png`)
- **Search:** Top glassmorphic search bar with `#8B5CF6` focus ring.
- **Categories:** Horizontal scrollable category pills (`All`, `Productivity`, `Media`, `Games`, `Utilities`) with `#8B5CF6` active indicator.
- **Grid:** 4-column modern app icon grid with consistent `16.dp` rounded-square icons and subtle A–Z index rail on the right.

### 03. Settings (`03_settings.png`)
- **Dashboard:** Grouped `#21152F` glassmorphic cards for Theme & Appearance, Icon Pack & Grid (`4x6`, icon size slider), Animations & Gestures, Wallpaper Customization, and Default Launcher status.

### 04. Widgets (`04_widgets.png`)
- **Unified Widget Language:** All widgets share `#21152F` glassmorphic surfaces, `24.dp` corners, and `#8B5CF6` / `#D8A5FF` accents:
  - Clock (digital + analog-ring hybrid)
  - Weather (current temp + 4-hour forecast)
  - Music Player (compact art, controls, violet progress)
  - Battery (circular `#8B5CF6` ring for phone + accessories)
  - Calendar (date + upcoming events)

### 05. Quick Settings & Custom Notification Panel (`05_quick_settings.png`)
- **Toggles:** Pill-shaped Wi-Fi & Bluetooth tiles (`#8B5CF6` active) + compact utility tiles.
- **Sliders:** Brightness & Volume sliders with `#8B5CF6` fill.
- **Notifications:** Clean glassmorphic notification cards below sliders, powered by `NotificationListenerService` (no root required) for custom swipe-down notification shade styling, with quick reply/clear actions.

### 06. Music Player (`06_music_player.png`)
- **Layout:** Top `MAHII` branding, centered rounded-square album art over subtle `#21152F` radial glow, track/artist metadata, `#8B5CF6` / `#D8A5FF` audio waveform visualization, and glassmorphic playback controls.

## 4. Ultra-Low Battery Consumption Architecture
- **Event-Driven Updates (Zero Polling):** Replace timer loops with Android system broadcasts (`ACTION_TIME_TICK` for clock, `ACTION_BATTERY_CHANGED` for battery, `ACTION_PACKAGE_ADDED/REMOVED` for app list).
- **Lightweight Glassmorphism:** Use translucent `#21152F` surfaces + `1.dp` `#D8A5FF` borders instead of heavy per-frame real-time blur shaders.
- **Icon & Bitmap Caching:** Cache app icon `ImageBitmap`s in memory (`LruCache`) so scrolling the App Drawer uses minimal CPU/GPU.
- **OLED-Friendly Midnight Black:** `#08050D` base minimizes display power draw.

