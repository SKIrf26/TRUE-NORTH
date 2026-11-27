# True North — free compass & GPS for Android

Compass · GPS position · satellite sky view · waypoints with navigation · trip computer · sun & moon.
No ads, no accounts, no internet needed, nothing leaves your phone.

## Features
- **Compass**: smoothed needle, true/magnetic north (automatic declination from the World Magnetic Model in the Android app), bearing lock with deviation arc, level bubble, calibration warning, field strength, sun direction and GPS course marked on the dial, haptic ticks at N/E/S/W.
- **GPS**: coordinates in DD, DDM, DMS, UTM or MGRS; copy / share / open in maps; GPS & barometric altitude; speed; course; accuracy.
- **Sun & moon**: sunrise, sunset, first/last light, golden hour, solar noon, live sun azimuth & altitude, day-length curve, moon phase.
- **Sky** (Android app): every GNSS satellite (GPS, GLONASS, Galileo, BeiDou, QZSS, SBAS, NavIC) on a polar plot, used vs visible, signal-strength bars.
- **Points**: mark your spot or type coordinates (decimal or DMS), then navigate: distance, bearing, ETA and a turn cue, with a cyan marker on the compass. **Voice guidance** speaks distance milestones, off-course turn cues ("turn left 60 degrees, at 10 o'clock") and arrival, ducking your music while it talks. Tap the heading number to hear your heading.
- **Trip**: speedometer, distance, moving time, average/max speed, climb/descent, live track drawing.
- **Themes** (Settings → Theme), each with its own dial:
  - **Classic**: field-instrument look, compass rose with built-in level.
  - **Nautical**: navy and brass, 32-point mariner's rose, heading also read in compass points ("W by S"), offers knots and nautical miles.
  - **Aviation**: glass-cockpit heading indicator (N 3 6 E 12…), fixed 45° index marks and aircraft symbol, cyan heading bug for a locked bearing, magenta course needle to your waypoint, labels DIST / BRG / ETE, B612 cockpit typeface.
  - **Space**: starfield with a sky dome in the dial showing where the sun and moon are right now (centre = straight overhead), moon on the bearing ring.
- **Night mode** (red-only, works with every theme), keep-screen-on, metric / imperial / nautical units.

## Folders
- `dist/web/` — the finished app as an installable web app (open over https, then Chrome menu → *Install app*).
- `android/` — native Android project (Java, no libraries). Reads the rotation-vector sensor, magnetometer, barometer and GNSS satellite status, and shows the same UI.
- `www/index.html` — UI source; `python3 build.py <fonts-dir>` regenerates `dist/web` and the Android assets.

## Getting the APK
1. **GitHub (free, no installs):** every push to `main` builds the APK and publishes it under **Releases → latest** as `TrueNorth.apk`. Open that page on your phone and tap the file.
2. **Android Studio:** open the `android/` folder and press Run, or *Build → Build APK(s)*.
3. **Command line with an SDK:** `ANDROID_HOME=~/Android/Sdk android/build-apk.sh`.

Installing: copy `TrueNorth.apk` to the phone, open it, and allow "Install unknown apps" for your file manager when asked.

## Credits
- **Created by [SKIrf26](https://github.com/SKIrf26)**: concept, feature direction and design (voice guidance, themes, and what the app should be).
- Built with Claude (Anthropic) from SKIrf26's prompts. Feel free to customize at will, I just needed a compass app for testing and couldn't find a good free one.
- Fonts: Rajdhani, JetBrains Mono, B612 / B612 Mono (Airbus), Orbitron, Cinzel, all under the SIL Open Font License. Sun and moon math adapted from SunCalc by Vladimir Agafonkin (BSD).
