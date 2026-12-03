# Roadbook Navigator

An Android app to follow a rally roadbook on a tablet or phone mounted on a motorbike or car: a
scrollable roadbook, a GPS odometer with partial and total distances, and an offline map that
follows you.

> **For leisure, not for competition.** Roadbook Navigator is made for riding roadbooks for fun:
> trips, training, and routes shared with friends. It is not certified or approved by any rally
> organizer, it has none of the controls an official event requires, and its GPS odometer is not
> calibrated, so its distances can drift a little from a car's or a rally's. Do not use it in an
> official rally.

## Features

- **Roadbook**
  - Imports roadbooks made with [Rally Navigator](https://www.rallynavigator.com) (`.rn2` files).
  - Shows the waypoints as a scrollable roadbook: distance, tulip, notes and symbols, in the app's
    colors or in the classic black-on-white FIA style.
  - A header before the first waypoint with the roadbook's name, description, start and end (or
    their GPS positions) and length.
  - Long-press a waypoint's distance to set the partial to it.
  - Keeps your place in the roadbook across restarts.
- **Odometer**
  - Partial and total distances from the GPS, ignoring jitter while stopped.
  - Set the partial with a keypad, adjust it up or down, or reset it, and reset everything when a
    new roadbook is loaded.
- **Offline map**
  - Draws [mapsforge](https://github.com/mapsforge/mapsforge) maps with
    [VTM](https://github.com/mapsforge/vtm), centered on you and turned to your heading, with
    adjustable zoom and tilt, and light or dark map themes.
  - Downloads and updates maps from the mapsforge server, and manages the installed ones.
- **Made for riding**
  - Large digits and text, big touch targets and long presses for anything hard to undo, readable
    in direct sunlight.
  - Remote controls: DND2 and Terra Pirata presets, or your own keys for any other remote.
  - Actions that need attention (importing, settings) are only offered while stopped.
  - Light and dark themes, screen orientation, full screen, keeps the screen on, and an
    adjustable dashboard layout.
- English and Spanish.

## Limitations

- **One roadbook format.** Only Rally Navigator's cross-country roadbooks are supported. Other
  formats (and other apps' files) cannot be imported.
- **Not every symbol.** Only the symbols I use are drawn: dangers 1 to 3, fuel zone, reset of the
  partial, bridge (above and under), church, fort or castle, house, traffic light, tree, tunnel,
  alert, do not enter, roundabout, stop, speed limits from 10 to 150 and river or water. Any
  other symbol is shown by its name from the file.
- **Android 13 or later**, with precise location.
- **Not on Google Play.** Releases are published on this repository's
  [Releases](https://github.com/giste/roadbook-navigator/releases) page as an APK.

## Why this app exists

I made Roadbook Navigator to learn Android programming as it is done today (Kotlin, Jetpack
Compose, Hilt, coroutines and flows, clean architecture with modules), and to learn how to use AI
in the whole process: design, code, tests, documentation, reviews and Git.

Most of the code was written with [Claude Code](https://claude.com/claude-code), following the
rules in [AGENTS.md](AGENTS.md): module boundaries, error handling, strings, documentation and
exhaustive tests. I decided what to build and how it should behave, tried it on the tablet, and
reviewed and approved every commit and pull request.

## Installing

Download the APK of the latest release from the
[Releases](https://github.com/giste/roadbook-navigator/releases) page and open it on the device
(Android asks you to allow installing apps from that source). To be told about new versions, you
can add this repository to [Obtainium](https://github.com/ImranR98/Obtainium).

Maps are downloaded from the app itself: open the map manager from the map's button.

## Building

Open the project in a recent Android Studio, or build from the command line:

```sh
./gradlew assembleDebug        # build the debug APK
./gradlew testDebugUnitTest    # run the unit tests
./gradlew lint                 # run lint
```

`./gradlew assembleRelease` builds the release APK. It is signed only when a `keystore.properties`
file in the project root names the signing key:

```properties
storeFile=/absolute/path/to/release.jks
storePassword=…
keyAlias=…
keyPassword=…
```

Without it, the release APK is left unsigned. The file and the keystore are secrets: they are
ignored by Git and must never be committed.

The project is split into modules. Each one has a README with its responsibility, public API,
design decisions and tests:

| Module | What it does |
|---|---|
| [`:app`](app/README.md) | The app: dashboard, navigation, About screen, and the wiring between modules |
| [`:roadbook`](roadbook/README.md) | Imports `.rn2` files and draws the roadbook |
| [`:odometer`](odometer/README.md) | Measures trip and total distance from location fixes |
| [`:location`](location/README.md) | Provides the device location |
| [`:map`](map/README.md) | Offline map, map manager and downloader |
| [`:settings`](settings/README.md) | Settings screen and storage |
| [`:core`](core/README.md) | Logging, theme, common components, permissions |
| [`:geo`](geo/README.md) | Geographic value objects: positions, distances, speeds, bearings |

## Credits

- Map data © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors.
- Maps by [mapsforge](https://github.com/mapsforge/mapsforge), drawn with
  [VTM](https://github.com/mapsforge/vtm) (LGPL v3).
- The wordmark's letters are [Roboto](https://fonts.google.com/specimen/Roboto) Black (SIL Open
  Font License 1.1). Icons are [Material Icons](https://fonts.google.com/icons) (Apache License
  2.0).
- The other open-source libraries and their licences are listed in the app's About screen.

Roadbook Navigator is not affiliated with Rally Navigator or with any rally organizer.

## License

Copyright (C) 2026 Giste

This program is free software: you can redistribute it and/or modify it under the terms of the GNU
General Public License as published by the Free Software Foundation, either version 3 of the
License, or (at your option) any later version. See [LICENSE](LICENSE).
