# Changelog

## 1.0 Beta 1 · 29 Nov 2026
- **Renamed to TRUE/NORTH** with a new logo and launcher icon in the SKIrF style (adaptive icon on Android 8+).
- **Install & update page** (`web/`): download, QR code to open it on a phone, install and update steps, a "newer build on GitHub" notice, and the web version under `app/`. Every build attaches it to the release as `TRUE-NORTH-web.zip`.
- **Settings › Updates**: shows the installed version and build, and opens the install page.
- **Build numbers**: each GitHub build gets its own number, so Android treats new APKs as updates.
- **Permanent signing** once the release key is added to the repository secrets: updates install over the old app.
- README with screenshots of every theme and tab.
- **Licensed under GPL v3**, like the other SKIrF projects; third-party notices in `THIRD_PARTY_NOTICES.md`.

## 27 Nov 2026
- **Themes**: Classic, Nautical (32-point rose, compass-point readout), Aviation (heading indicator, heading bug, magenta course needle, B612) and Space (sky dome with live sun and moon). Moon direction and height on the Sun & Moon card.
- **Voice guidance** for waypoint navigation: start, distance milestones, off-course turn cues, arrival; ducks music; tap the heading to hear it.
- First release: compass, GPS in five coordinate formats, satellite sky view, waypoints, trip computer, sun and moon, night mode.
