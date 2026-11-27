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
- **Night mode** (red-only), keep-screen-on, metric / imperial / nautical units.

## Folders
- `dist/web/` — the finished app as an installable web app (open over https, then Chrome menu → *Install app*).
- `android/` — native Android project (Java, no libraries). Reads the rotation-vector sensor, magnetometer, barometer and GNSS satellite status, and shows the same UI.
- `www/index.html` — UI source; `python3 build.py <fonts-dir>` regenerates `dist/web` and the Android assets.

## Getting the APK
1. **GitHub (free, no installs):** every push to `main` builds the APK and publishes it under **Releases → latest** as `TrueNorth.apk`. Open that page on your phone and tap the file.
2. **Android Studio:** open the `android/` folder and press Run, or *Build → Build APK(s)*.
3. **Command line with an SDK:** `ANDROID_HOME=~/Android/Sdk android/build-apk.sh`.

Installing: copy `TrueNorth.apk` to the phone, open it, and allow "Install unknown apps" for your file manager when asked.
