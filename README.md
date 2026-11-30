<div align="center">

<img src="docs/images/true_north_logo.png" alt="TRUE/NORTH by SKIrF" width="460">

**Free compass &amp; GPS for Android: heading, fix, and the way back**

![Status](https://img.shields.io/badge/status-Beta%201-ff6a1f)
![Android](https://img.shields.io/badge/Android-7.0%2B-3ddc84)
![Build](https://github.com/SKIrf26/TRUE-NORTH/actions/workflows/build-apk.yml/badge.svg)
![Licence](https://img.shields.io/badge/licence-GPL%20v3-green)
![Price](https://img.shields.io/badge/free-no%20ads%20%C2%B7%20no%20account%20%C2%B7%20offline-f4f4f4)

**Get it:** [Install page](https://skirf-labs.tech/TRUE-NORTH/) · [Download APK](https://github.com/SKIrf26/TRUE-NORTH/releases/latest/download/TrueNorth.apk) · [Releases](https://github.com/SKIrf26/TRUE-NORTH/releases/latest) · [Changelog](CHANGELOG.md)

<img src="docs/screenshots/compass-classic.png" width="190" alt="Classic"> <img src="docs/screenshots/compass-nautical.png" width="190" alt="Nautical"> <img src="docs/screenshots/compass-aviation.png" width="190" alt="Aviation"> <img src="docs/screenshots/compass-space.png" width="190" alt="Space">

<sub>The four themes: Classic, Nautical, Aviation, Space. Screens are rendered in a browser with demo data, not photographs of a phone.</sub>

</div>

## What it is

TRUE/NORTH is a full compass and GPS app that costs nothing, shows no ads, needs no account and works with no internet. Nothing leaves your phone: the app doesn't even ask for internet access.

## Features

- **Compass**: smoothed heading, true or magnetic north (declination worked out automatically from the World Magnetic Model), bearing lock with a deviation arc, level bubble, calibration warning, field strength, and the sun's direction and your GPS course marked on the dial.
- **GPS**: coordinates in DD, DDM, DMS, UTM or MGRS; copy, share or open in maps; GPS and barometric altitude, speed, course and accuracy.
- **Sun & moon**: first light, sunrise, golden hour, solar noon, sunset, last light, a day-length curve, moon phase, and where the moon is in the sky.
- **Satellites**: every GPS, GLONASS, Galileo, BeiDou, QZSS, SBAS and NavIC satellite the phone sees, on a sky plot with signal bars.
- **Waypoints**: mark where you are or type coordinates (decimal or degrees-minutes-seconds), then navigate back with distance, bearing, ETA and a turn cue.
- **Voice guidance**: spoken start, distance milestones, "off course, turn left 60 degrees, at 10 o'clock" while you're moving, and arrival. Music gets quieter while it talks. Tap the heading to hear it.
- **Trip computer**: speedometer, distance, moving time, average and max speed, climb and descent, live track drawing.
- **Themes** (Settings › Theme), each with its own dial:
  - **Classic**: field-instrument look, compass rose with built-in level.
  - **Nautical**: navy and brass, 32-point mariner's rose, heading also read in compass points ("W by S").
  - **Aviation**: glass-cockpit heading indicator, heading bug, magenta course needle, DIST / BRG / ETE, Airbus's B612 typeface.
  - **Space**: starfield and a sky dome in the dial showing where the sun and moon are right now.
- **Night mode** (red only, with any theme), keep-screen-on, metric / imperial / nautical units.

## Screens

<div align="center">

<img src="docs/screenshots/gps.png" width="190" alt="GPS"> <img src="docs/screenshots/sky.png" width="190" alt="Satellites"> <img src="docs/screenshots/points.png" width="190" alt="Waypoints"> <img src="docs/screenshots/trip.png" width="190" alt="Trip">

<img src="docs/screenshots/themes.png" width="190" alt="Theme picker"> <img src="docs/screenshots/night.png" width="190" alt="Night mode">

<sub>GPS with sun and moon · satellite sky view · waypoints · trip computer · theme picker · night mode</sub>

</div>

## Install

1. On your phone, open the **[install page](https://skirf-labs.tech/TRUE-NORTH/)** or **[download the APK](https://github.com/SKIrf26/TRUE-NORTH/releases/latest/download/TrueNorth.apk)** directly.
2. Open the download and allow your browser to install unknown apps if asked. Play Protect may ask: **More details › Install anyway**.
3. Open TRUE/NORTH and allow location. Android 7.0 or newer.

**Updating:** in the app, **Settings › Updates › Check for updates** opens the install page and shows your installed build. Download the newer APK and open it; it installs over the old one and keeps your points and settings.

**No install:** the same app runs in Chrome from the install page's *Open web version* link (⋮ › Install app adds it to the home screen). Browsers can't read satellite or barometer data, so the Sky tab and barometric altitude need the Android app.

## How releases work

Every push to `main` runs [`build-apk.yml`](.github/workflows/build-apk.yml), which:

- builds the APK, numbered with the build number (shown in the app and on the install page);
- signs it with the release key from the repository secrets `TN_KEYSTORE_B64` and `TN_KEYSTORE_PASSWORD` (if they're missing it falls back to a throwaway key and says so);
- publishes **Releases › latest** with `TrueNorth.apk` and **`TRUE-NORTH-web.zip`**: the install page with that APK already inside, ready to upload as-is to `skirf-labs.tech/TRUE-NORTH/` (HTTPS);
- also publishes the same page to GitHub Pages when Pages is turned on (Settings › Pages › Source: GitHub Actions).

## Folders

```
android/        native Android app (Java, no libraries): sensors, GNSS satellites, barometer, voice
www/index.html  the app's interface (python3 build.py <fonts-dir> regenerates the outputs below)
dist/web/       the interface as an installable web app
web/            the install & update page (the build adds the APK, version.json and the web app)
art/            logo and icon sources
docs/           logo and screenshots
```

Building yourself: open `android/` in Android Studio and press Run, or with an Android SDK run `ANDROID_HOME=~/Android/Sdk android/build-apk.sh`.

## Licence

TRUE/NORTH is free software released under the **GNU General Public License v3.0**; see [LICENSE](LICENSE). It comes with **no warranty**. Copyright (C) 2026 SKIrf Labs.

It is built with third-party components under their own licences (BSD, MIT, SIL OFL): see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Credits
- **Created by [SKIrf26](https://github.com/SKIrf26)**: concept, feature direction and design (voice guidance, themes, branding, and what the app should be).
- Built with Claude (Anthropic) from SKIrf26's prompts. Feel free to customize at will, I just needed a compass app for testing and couldn't find a good free one.
- Fonts: Rajdhani, JetBrains Mono, B612 / B612 Mono (Airbus), Orbitron, Cinzel, Unbounded, all under the SIL Open Font License. Sun and moon math adapted from SunCalc by Vladimir Agafonkin (BSD). QR codes by qrcode-generator, Kazuhiko Arase (MIT).
