# :roadbook

Imports a Rally Navigator roadbook definition file (`.rn2`) and turns its waypoints and moderators into a scrollable on-screen roadbook used to navigate the route. `:roadbook` depends only on `:core` and `:geo`.

`:roadbook` is a **reusable module** (AGENTS.md §4.1): its package is `dev.giste.roadbook`, and it contains nothing specific to Roadbook Navigator, so other rally apps can depend on it too. Its domain is the roadbook, so it uses rally terms (*roadbook, waypoint, moderator, partial, total, auto-advance, tulip, CAP/heading*). It must not get app-specific defaults or concepts from outside that domain: the app decides what to do with its events (e.g. how to change the odometer).

> **Status:** being migrated from the previous project step by step. The public API contract, the domain model, the `.rn2` parser the import (reading the file, parsing it and saving the roadbook), the persisted position and the `RoadbookController` implementation are in place. The roadbook viewer is in place too, from its symbols and styles to `RoadbookViewer`. `:app` shows `RoadbookViewer` below the odometer with the default settings, applies its `RoadbookEvent`s to the odometer, and shows the import button only while stopped. Auto-advance is not implemented. Every section below is updated as each part lands.

## Responsibility

- Import `.rn2` files into a `Roadbook` aggregate that owns its waypoints and their moderators.
- Draw the waypoints and moderators as a scrollable roadbook, and persist its position.
- Emit `RoadbookEvent`s for `:app` to react to.
- Let `:app` move the roadbook one waypoint forward or back (e.g. from a handlebar remote control).
- Later, once the whole project is migrated: auto-advance through the waypoints from a `Flow` of partial distances that `:app` feeds from the `:odometer` trip distance (AGENTS.md §4.2). This is new logic, not in the previous project.

## Package layout

```
dev/giste/roadbook/
├── RoadbookController, RoadbookEvent, ImportRoadbookResult,
│   RoadbookViewer, RoadbookSettings, RoadbookSettingsSource,
│   RoadbookStyle, ShortDistanceThreshold                 ← public API
├── domain/
│   ├── roadbook/   Roadbook (aggregate root), Waypoint, WaypointNumber, RoadbookPosition,
│   │               DangerLevel,
│   │               RoutePoint + toWaypoints, RoadbookParser + ParseRoadbookResult,
│   │               RoadbookSource, RoadbookRepository + SavedRoadbook, ImportRoadbookUseCase,
│   │               RoadbookPositionRepository, MoveRoadbookUseCase + MoveDirection,
│   │               RoadbookEvents (the channel every event goes through)
│   └── drawing/    Element, Track, Road, RoadType, Icon, IconType, Text, CanvasPoint,
│                   tulipExitPoint (drawn in the tulip and notes columns)
├── data/           DefaultRoadbookController
│   ├── rn2/        Rn2Dto (file DTOs), Rn2IconTypes, Rn2ElementMapper, Rn2RoadbookParser
│   ├── source/     ContentResolverRoadbookSource, RoadbookSourceFactory +
│   │               ContentResolverRoadbookSourceFactory
│   └── persistence/ StoredRoadbookDto (saved format), StoredRoadbookMapper,
│                   RoadbookFileSerializer, DataStoreRoadbookRepository,
│                   RoadbookStateDataStore, DataStoreRoadbookPositionRepository
├── ui/
│   ├── viewer/     RoadbookViewModel, RoadbookUiState, RoadbookViewerContent, RoadbookHeader,
│   │               RoadbookViewerContentPreview
│   ├── theme/      RoadbookColors, FIA_ROADBOOK_COLORS, roadbookColors, RoadbookTheme
│   ├── drawing/    CanvasGeometry (pure), ElementDrawing, TulipCanvas + NotesCanvas,
│   │               ElementCanvasPreview
│   ├── waypoint/   WaypointItem, DistanceSection, formatKilometers,
│   │               WaypointItemPreview
│   └── icon/       IconColors + FixedIconColors, IconType.toImageVector + rememberIconVector,
│       │           IconGalleryPreview
│       └── cross/, landmark/, sign/, speed/, terrain/   One vector per symbol
└── di/             RoadbookModule
```

## Public API

| Type | What it is |
|---|---|
| `RoadbookController` | Singleton facade for the app, independent of the viewer. `events: SharedFlow<RoadbookEvent>` (hot, no replay, never completes), `suspend` `importRoadbook(uri: Uri): ImportRoadbookResult`, and `suspend` `moveToNextWaypoint()` / `moveToPreviousWaypoint()`. Moving goes between the header and the first waypoint too, does nothing at either end (the header, the last waypoint) or without a roadbook, and persists the new position. Implemented by `DefaultRoadbookController`, bound as a singleton. |
| `ImportRoadbookResult` | Sealed. `Success`, or `Failure(reason: ImportRoadbookFailure)`: `UNREADABLE` (the file cannot be opened or read), `MALFORMED`, `NO_WAYPOINTS`, or `NOT_SAVED` (valid, but it could not be written to storage). A failed import keeps the previous roadbook. |
| `RoadbookEvent` | Sealed. `Loaded`: a new roadbook was imported. `SetPartialRequested(partial: Distance)`: the user long-pressed a waypoint's distance to set the partial. |
| `RoadbookSettings` | Immutable settings: `shortDistanceThreshold`, default `ShortDistanceThreshold.DEFAULT`, and `style`, default `RoadbookStyle.APP_THEME`. |
| `RoadbookStyle` | How the roadbook is colored: `APP_THEME` (the app's colors, light or dark) or `FIA` (the colors of FIA paper roadbooks in both modes). Only a roadbook changes: the rest of the app keeps its theme, and so does the viewer while there is no roadbook to show. |
| `RoadbookSettingsSource` | Input port for the settings flow, implemented by the app (in Roadbook Navigator, `:settings`). |
| `ShortDistanceThreshold` | Value object over a `:geo` `Distance`, always within `RANGE` (50 m – 1 km), default 250 m. `of()` requires a value in range, `coerce()` clamps one that may not be. |

| `RoadbookViewer(showImportButton, modifier, headerLogo)` | The roadbook viewer, a whole screen or part of one, with its state from Hilt: the roadbook's header (the app's `headerLogo` across its top, an optional composable slot, `null` by default, then the roadbook's information) and waypoints at the saved position, and importing (one floating button with an icon, the same with or without a roadbook, shown when `showImportButton`, and the reasons of failed imports). |

## Inputs and outputs

- **Inputs:** `RoadbookSettingsSource` (settings), `RoadbookViewer`'s `showImportButton` (whether the app lets the user import from the roadbook, e.g. only when stopped), and `RoadbookController.importRoadbook()` (a `content://` or `file://` URI, usually from the system file picker) and `moveToNextWaypoint()` / `moveToPreviousWaypoint()` (commands). The partial distance input for auto-advance comes later.
- **Outputs:** `RoadbookController.events`. In Roadbook Navigator, `:app` reacts to them:
  - `Loaded` → reset both the partial and the total (`OdometerController.resetAll()`), as the previous app did.
  - `SetPartialRequested` → set the partial to `partial` (`OdometerController.setTrip()`).

## Settings

| Setting | Type | Default | Range |
|---|---|---|---|
| `shortDistanceThreshold` | `ShortDistanceThreshold` | 250 m | 50 m – 1 km |
| `style` | `RoadbookStyle` | `APP_THEME` | `APP_THEME`, `FIA` |

A waypoint whose distance from the previous one is shorter than the threshold is highlighted, to warn that it comes soon.

## Persisted state

| File | Content | Written by |
|---|---|---|
| `roadbook_route.json` (typed DataStore, in the app's `files/datastore/`) | The current roadbook, as versioned JSON (`{"version": 1, "roadbook": {…}}`). Empty or missing when no roadbook was imported. | Every successful import replaces it. |
| `roadbook_state` (Preferences DataStore) | `top_position` (`Int`): the position, what is shown at the top: `0` for the header, or the number of the waypoint. Missing means the header. | Every change of position, at once. |

## Design decisions

- **Events come from a singleton, not from the screen.** In the previous project they came from the ViewModel and were collected in the dashboard composable, so they only existed while the roadbook was shown. A singleton `RoadbookController` lets a coordinator in `:app` collect them in the application scope (AGENTS.md §4.3).
- **Events say what was asked, not which gesture asked it.** `SetPartialRequested` (previously `DistanceSectionLongPressed`) keeps `:app` independent of the UI. Which partial a waypoint gives (its distance, or zero at a waypoint that resets the partial) is decided in `:roadbook`.
- **`Loaded` is only emitted after an import**, not when the persisted roadbook is restored after a restart, so the odometer is not reset at every app start.
- **The threshold range lives in `:roadbook`.** Unlike `:odometer`, which leaves ranges to each app, 50 m – 1 km is a property of roadbooks, so `ShortDistanceThreshold` enforces it and `:settings` uses its `RANGE` for its slider. `coerce()` keeps out-of-range stored values from crashing.
- **Distances are `:geo` `Distance`s**, not raw `Double`/`Long` meters as in the previous project.
- **No module-specific logger:** `:roadbook` uses the `:core` `Logger` instead of the previous `RoadbookLogger`.
- **Colors and dimensions are not public API.** The previous `RoadbookColors` and `RoadbookDimensions` were public but never customized by the app. They become internal and use `:core` theme tokens when the UI is migrated.
- **The roadbook's information is not exposed.** The header shows its name, description, start and end inside `:roadbook`, so `:app` does not need them.
- **The logo is a slot.** `:roadbook` is reusable and has no branding, so the app passes its logo to `RoadbookViewer` as a composable (`headerLogo`); without one, the header shows only the roadbook's information. The logo gets the header's whole width and sets its own height, so an app can pass a wide wordmark as well as a square icon.

### Domain model

- **`Roadbook` is the aggregate root** (previously `Route`, renamed to the ubiquitous language). It is immutable and checks its invariants on creation: at least one waypoint, numbered 1…n in order with no gaps, and the first one has no distance from a previous one. The distances are not checked against each other, because waypoints that are not shown still add distance.
- **An empty roadbook is invalid.** A file without waypoints is reported as an import failure instead of producing an empty roadbook.
- **`Waypoint.partial` is the partial**, the distance since the last waypoint that resets it (or since the start). The previous `distance` field held the same value, but its documentation called it the total from the start. `distanceFromPrevious` counts from the previous waypoint shown, including waypoints that are not shown.
- **`partialToSet` is domain logic.** The partial the odometer should show at a waypoint (`partial`, or zero when it `resetsPartial`) used to be computed in the long-press handler of a composable. It now lives in the model, so the UI only emits it.
- **Typed values instead of raw ones:** `WaypointNumber` (at least 1), `GeoPoint` and `Altitude` from `:geo` (previously a local `Coordinates` with `elevation`), and `Distance` from `:geo` (previously a local `Distance` in whole meters). The altitude is `null` when the file does not give one.
- **Drawing elements describe the tulip and notes, not the file.** `Element` is a sealed interface, so the previous `elementType` field, which repeated the subtype, is gone. Each column has its own element type: a tulip holds `TulipElement`s (tracks, roads, icons and texts) and a notes column `NoteElement`s (only icons and texts), so a road in the notes cannot be represented. The previous app used one element list for both. The `.rn2` numeric road type ids (4, 12, 15, …) belong to the parser, not to `RoadType`. Canvas positions are `CanvasPoint`s (previously `Point`), so they are never confused with a `GeoPoint`. As in `.rn2` files, road and track points are relative to the junction of the tulip (100, 85 on its 200 by 135 canvas), while icon and text centers are measured from the top-left corner of the canvas. The values are kept as in the file, and the drawing applies the junction offset to roads only, as the previous app did.
- **Icon sizes keep their fractions.** The previous `Icon` stored `width` and `height` as `Int`s, but `.rn2` files have fractional sizes (e.g. 35.67), so they are `Double`s now. Sizes must be positive and scales non-zero (a negative scale mirrors the symbol). Values the domain rejects must be handled by the parser.

### `.rn2` parsing

- **Format details stay in `data/rn2`, route logic in the domain.** The parser (`Rn2RoadbookParser`, bound as `RoadbookParser`) decodes the JSON with kotlinx.serialization and maps it to `RoutePoint`s: every point of the file, shown or not. The previous `WaypointProcessor` logic that turns a route into waypoints (partials, resets, hidden points, numbering) is `toWaypoints()` in the domain. Rally Navigator's symbol ids and names, road type ids and drawing defaults are only known to `data/rn2`.
- **Distances use `GeoPoint.distanceTo`** (WGS84, Vincenty), and the exit road of a tulip uses `GeoPoint.bearingTo`. The previous app used the spherical haversine formula, so distances differ by up to about 0.5 %. They are no longer rounded to whole meters: rounding is a matter of display.
- **Failures are typed, never thrown.** A file that is not valid JSON, lacks required fields (a point's `lat`, `lon` or `show`) or has an impossible position is `MALFORMED`. A file with no shown point is `NO_WAYPOINTS`. Decoding errors are caught at the data boundary, as kotlinx.serialization reports them all as `IllegalArgumentException`s.
- **One odd element does not reject a roadbook.** Elements of unknown type (e.g. from a newer Rally Navigator) and elements whose values cannot be drawn (e.g. an icon of zero width) are skipped with a warning. The previous app rejected the whole file for an unknown element type, and drew invalid values as they came.
- **One icon DTO.** The previous app had a DTO class per symbol (37 identical classes) to tell them apart. Now one `Rn2Icon` DTO is looked up by id, then by name, then falls back to `UNKNOWN`. Speed limits are matched by name only: the previous app's speed limit ids were placeholders that were never used.
- **Behavior kept from the previous app:**
  - A point resets the partial when its notes column has the reset symbol, even if it is not shown. A shown point's danger level is that of the first danger symbol in its notes.
  - A track's road out aims at the next point of the route (shown or not). It goes straight on (0, -55) when there is no next point.
  - Roads of a track without a kind inherit it: the road in takes the kind the last shown tulip left on, and the road out takes the road in's.
  - Defaults: the road in ends at (0, 35) and the road out starts at the center, a text's line height is 1, and its box may grow to 180 by 100. A symbol is 50 units wide.
- **Small changes from the previous app:**
  - Icon angles are rounded instead of truncated.
  - Roads and tracks in a notes column are skipped with a warning, instead of being drawn there.
  - A missing `ele` gives no altitude, instead of 0 m.
  - A text without a `fontSize` uses 18, instead of rejecting the file.
  - An icon with a scale on only one axis keeps its square size `w`, and both scales are 1. The drawn size is the same as before.

### Import and persistence

- **The public API takes a `Uri`, the domain a `RoadbookSource`.** The app gets a `Uri` from the file picker anyway, and opening it is where most failures happen (a file that is gone, a lost permission). Taking the `Uri` keeps those failures inside `:roadbook`, at the data boundary, with the parsing failures: the app gets one `ImportRoadbookResult`. The domain does not see the `Uri`: `ImportRoadbookUseCase` reads a `RoadbookSource`, a `fun interface` that returns the file's text, so it has no Android types and tests pass a lambda. `ContentResolverRoadbookSource` implements it in `data`. Kotlin has no URI type, and `java.net.URI` rejects some content URIs, so no URI type is converted.
- **The roadbook is saved, not the file.** As in the previous app, the parsed roadbook is saved as JSON and read back at start, instead of saving the `.rn2` text and parsing it again. Reading it is faster (only the shown waypoints, already measured), and above all the restored roadbook is always the one the user was navigating: a later version that maps `.rn2` files differently cannot renumber the waypoints or change the partials in the middle of a rally. The cost is that a fix in the `.rn2` mapping only applies after importing the file again.
- **The saved format is separate from the domain.** `StoredRoadbookDto` mirrors the domain, so the domain has no serialization annotations and a domain refactor does not change the format by accident. Every field is written, null included, and required on read. Enum values are stored by the name of their domain entry. `RoadbookFileSerializerTest` compares the written JSON with `src/test/resources/stored_roadbook_v1.json`, so a change of format fails a test.
- **The format is versioned.** A file of a version the serializer does not know, damaged JSON, or values that break a domain invariant are read as `SavedRoadbook.Unreadable`, never thrown: the serializer does not throw `CorruptionException`, which would make DataStore silently replace the file. The file is kept until the next import replaces it. A change of format must raise `CURRENT_VERSION` and either migrate the previous version or let it be read as unreadable.
- **A roadbook that cannot be saved is not imported** (`NOT_SAVED`), instead of being kept only in memory, so the user knows it would be lost on the next start.
- **The position is the item at the top, nothing more.** A `RoadbookPosition` is `HEADER` (0, the information about the roadbook, which is not a waypoint and has no number) or the number of a waypoint, in roadbook order, so moving is ±1. That the viewer draws the header as list item 0, so a position is also its list index, is a UI detail kept in two private functions of `RoadbookViewerContent`. The header is a position of its own, rather than decoration above waypoint 1, so an import opens at it, "previous" reaches it from the first waypoint, and it is restored after a restart. The previous app saved the index of the first visible list item and its scroll offset in pixels. The offset depends on the screen (size, density, font size, orientation), so it is transient UI state, not roadbook state (AGENTS.md §7): after a restart, the roadbook shows the saved header or waypoint at the top. The screen may keep its exact scroll in `SavedStateHandle`.
- **The position has its own file.** It changes often, so it is a small Preferences DataStore (`roadbook_state`) instead of a field of `roadbook_route.json`, which would be rewritten on every move. Both files are not written atomically together, so the position may not belong to the roadbook (e.g. a crash between saving an imported roadbook and resetting the position): whoever uses the position keeps it within the roadbook's waypoints.
- **The position repository does not know the roadbook.** It only stores a valid `RoadbookPosition`: a negative stored value is read as the header with a warning. Keeping it within the waypoints of the current roadbook is not its job.
- **Losing a position is not worth failing for.** `DataStoreRoadbookPositionRepository` keeps the position in memory, so a failed write is logged and the next change writes it again, and a failed read starts from the header. A corrupted file is replaced with an empty one. It is a singleton, because it holds the position.
- **The typed DataStore comes with `androidx-datastore-preferences`,** which depends on it. The catalog has no separate entry for it.

### Controller

- **`DefaultRoadbookController` lives in `data`.** The public API takes an Android `Uri`, and the domain must not, so the controller adapts one to the other: it creates a `RoadbookSource` with `RoadbookSourceFactory` and calls the use cases. Its only other job is the events. (`:odometer`'s controller lives in its domain because its API has no Android types.)
- **Importing resets the position.** `ImportRoadbookUseCase` saves the position at the header after saving the roadbook, so a new roadbook is always shown from its start. A failed import changes neither.
- **The aggregate keeps a position within the roadbook.** `Roadbook.coercePosition`, `positionAfter` and `positionBefore` are domain rules, so `MoveRoadbookUseCase` only reads, decides through the aggregate and saves. A stored position past the last waypoint (e.g. after a crash between saving a shorter roadbook and resetting the position) is read as the last waypoint, so moving back from it goes to the one before the last.
- **Commands run one at a time** (a `Mutex`). An import and a move both read and write the roadbook and the position, so a move running during an import could move the new roadbook from the old position.
- **Events are emitted after the command, outside the lock.** Collectors see the result of the command (when `Loaded` arrives, the position is already the header). `events` has no replay and no buffer, so emitting waits until every collector has taken the event. Doing it outside the lock means a collector still busy with an earlier event can give a command without blocking the emitter. With no collector, the event is dropped and the command completes.

### Symbols

- **Each symbol is a hand-made `ImageVector`,** one file per symbol, grouped as in the previous app (cross, landmark, sign, speed, terrain). The path data was carried over unchanged. Every symbol is a function of its `IconColors`, and is named after its `IconType` (`resetPartialIcon`, not the previous `resetDistance`).
- **Theme colors and real-world colors are kept apart.** Lines, cut-outs, danger marks and secondary shapes come from the theme through `IconColors` (`onSurface`, `surface`, `error`, `outline`), so symbols work in the dark theme. Secondary shapes use `outline` rather than `onSurfaceVariant` for a bit more contrast. Colors that copy real signs and features (the red ring and gray face of a speed limit, the blue of a roundabout or of water) are named in `FixedIconColors` and do not change with the theme, so the rider recognizes them from the road. Compared with the previous app, the danger red and the gray of buildings now follow the theme, and the slightly different red of the stop sign is the same red as the other signs.
- **The surface is a parameter.** Some symbols are filled with the background color to cut shapes out of others, so `RoadbookColors.iconColors(background)` takes the color of whatever is behind the symbol (e.g. a highlighted waypoint), not always the roadbook's surface.
- **Vectors are built once.** The previous app rebuilt a vector on every call (except the danger marks, which kept one in a global variable whatever the colors). `rememberIconVector` keeps each vector in the composition for as long as its type and colors stay the same.
- **`UNKNOWN` has no symbol** (`toImageVector` returns `null`): the screen shows its name or id from the file instead.

### Styles

- **The style colors only the roadbook.** The FIA standard describes roadbook content (tulips, notes, distances, danger marks), not the rest of an app, so `RoadbookStyle.FIA` does not change the app theme. A rider can keep a dark app with a FIA roadbook. The previous app had FIA as one of its app themes instead.
- **No roadbook, no roadbook style.** While loading, empty or unreadable, the viewer is in the app theme's colors (background, message and import button) whatever the style, so it matches the app's other empty areas. Before, the FIA paper was a white block in dark mode with nothing on it. While importing over a loaded roadbook, that roadbook keeps its style.
- **One internal palette, two sources.** Everything in the roadbook is drawn with `RoadbookColors`, which `RoadbookTheme(style)` provides. `APP_THEME` takes them from the Material color scheme: `surface` and `onSurface` (paper and ink), `primary` (the track), `onPrimary` (the center line of a dual carriageway on the track, drawn over it, so it contrasts with the track whatever the theme's hues), `error` (danger) and `outline` (secondary shapes of symbols). `FIA` uses `FIA_ROADBOOK_COLORS`, the same in light and dark modes: white paper, black ink, a blue track (`#0000FF`), a `#535F70` center line, red danger (`#FF0000`) and `#74777F` secondary shapes. These are the FIA values of the previous app, not checked against the FIA regulations.
- **Choosing the palette is pure.** `roadbookColors(style, colorScheme)` is a plain function, so it is tested on the JVM; `RoadbookTheme` only passes it `MaterialTheme.colorScheme`.

### Drawing

- **Coordinates as in the file.** Road and track points are relative to the junction, so the drawing adds `JUNCTION` (100, 85) to them. Icon and text centers are already measured from the top-left corner of the canvas (see `CanvasPoint`).
- **Roads in canvas units, symbols and texts in pixels.** Roads are paths, drawn under a scale transform. Symbols are drawn by vector painters, which render to a bitmap of their drawn size, and texts are laid out at their font size, so both are drawn at their size in pixels to stay sharp, as the previous app did.
- **Geometry apart from drawing.** The road curves, end angles, arrow heads and end bars are computed by pure functions in `CanvasGeometry` (with `RoadSegment`s instead of a `Path`), so they are tested on the JVM. `ElementDrawing` only turns them into `DrawScope` calls. Tarmac roads and dual carriageways are drawn as the outline of a wider stroke, which needs Android's `Paint.getFillPath`.
- **Changes from the previous app:**
  - Symbols are scaled by `scaleX` and `scaleY`, and mirrored by a negative scale. The previous app multiplied the scale into the size in its parser and lost the mirroring.
  - Danger marks are no longer tinted when drawn: their vectors already use the danger color.
  - Texts on the canvas ignore the user's font scale (`toSp()`), so they keep fitting the drawing like the roads around them. The previous app let them grow out of their boxes.
  - A symbol the app cannot draw shows its name from the file in a dashed frame, or `?` (a string resource) when the name does not fit. The previous app could also show the name of a known type without a vector, which can no longer happen.
- **One painter per type of symbol** in a column, built once with `rememberIconVector` and `rememberVectorPainter`.

### Waypoint row

- **Laid out as the previous app's, at its proportions.** `WaypointItem` shows the distance section, the tulip and the notes side by side, `135 + 200 + 200` canvas units wide for `135` high. The distance section shows the partial in large figures, a line under it and `0.00` when the waypoint resets the partial, a red bar for danger level 2, the distance from the previous waypoint in a frame, and the number on the inverse colors.
- **Three layers.** The backgrounds (with the short-distance highlight behind the distances), then the border, then the content, as in the previous app, so the thick red border of danger level 3 does not hide distances or drawings.
- **"Comes soon" is a domain rule.** `Waypoint.comesSoonAfterPrevious(threshold)` is true for a distance from the previous waypoint above zero and below the threshold, so the first waypoint is never highlighted.
- **Distances are formatted for the locale,** with two decimals, no unit and no grouping (`1.25`, `1,25` in Spanish). Halves round up, from the exact decimal value of the meters (`BigDecimal`), so 1,255 m is `1.26` as with the previous app's `%.2f`.
- **Distances and waypoint numbers use `:core`'s `AutoSizeText`**, so they are as large as their box allows, with tabular digits that do not jump. It clears the line height of the Material styles, which would otherwise force the smallest size in small boxes (see the `:core` README).
- **Only a long press does something.** It sets the partial to `Waypoint.partialToSet` (zero at a waypoint that resets it), with haptic feedback; a tap does nothing and shows no ripple, since riders touch the screen by accident. Only the distances react, as in the previous app. It uses a plain gesture detector (`detectTapGestures`) rather than `combinedClickable`, which would add a ripple and click semantics for nothing.
- **No screen-reader semantics.** The roadbook is read in glances while riding, and its instructions are drawings (tulips and notes), so it does not target screen-reader users (AGENTS.md §5.3): no content descriptions or action labels. Tests find the distance section by `WaypointTestTags.DISTANCES` and the figures by their visible text.
- **Fixed sizes:** `ROADBOOK_LINE_WIDTH` (1 dp, the lines of the roadbook) and `HIGH_DANGER_BORDER_WIDTH` (8 dp). Spacing comes from `GisteTheme.dimensions`. The previous app's public `RoadbookDimensions`, with compact and expanded variants, are gone: there is one size, until a larger layout needs another.
- **FIA row colors:** pale green `#D2F8D2` behind waypoints that come soon (as the previous app's FIA theme), and white numbers on black. The app theme uses `tertiaryContainer` and `inverseSurface`.

### Viewer

- **Named after what it is.** `RoadbookViewer` is the public, stateful entry point, and `RoadbookViewerContent` its internal, stateless content (AGENTS.md §5.3). It is not called `Roadbook`, which is the domain aggregate, nor `RoadbookRoute` or `RoadbookScreen`, as the app may show it as part of a screen, next to the odometer.

- **Importing is part of the viewer.** The file picker, the import button and the messages of failed imports are in `:roadbook`, so every app that reuses it gets them, translated, without knowing `ImportRoadbookFailure`. Apps can still import with `RoadbookController.importRoadbook()` (e.g. a `.rn2` opened from a file manager).
- **One import button, always the same.** A standard Material 3 floating action button (default shape) at the bottom end, with only the `file_open` icon (`roadbook_ic_import`) and no text, whether a roadbook is loaded or not, so the rider always finds it in the same place. Without a roadbook, the viewer shows only the message saying why. The button is hidden while the saved roadbook is being read and while importing, and it never takes the focus, so a key of a remote control cannot move onto it or press it.
- **Floating buttons take the style's action colors.** `RoadbookColors.action` and `onAction` are the floating action button's default colors (`primaryContainer` and `onPrimaryContainer`) in `APP_THEME`, like the app's other floating buttons, and dark gray (`#424242`) with white icons in `FIA`. The gray is not a FIA color: it was chosen on a device over the blue of the track, too loud for a button, and over black. It stands out from the white paper in dark mode too. They follow the style of the roadbook shown, not the app theme, because the buttons sit on the roadbook's paper: in `FIA` it stays white in dark mode, where the app's colors would barely show. Without a roadbook they take the app theme's, like the rest of the viewer.
- **The app decides when the import button shows** (`showImportButton`), because hiding it while riding needs the speed, which `:roadbook` does not know: it is a cross-module rule of the app. It applies with or without a roadbook, so nothing can be imported while riding. The previous app always showed a floating button.
- **Import progress and failures use the app theme**: the progress indicator and the snackbar are app controls, not part of the roadbook.
- **One state, typed.** `RoadbookUiState` has the style, the roadbook (`Loading`, `Empty`, `Unreadable` or `Content` with the position kept within the roadbook) and the import (`Idle`, `Importing`, `Failed(reason)`). A failure is shown once in a snackbar, then the ViewModel goes back to `Idle`. Imports go through `RoadbookController`, so they emit `Loaded` and run one at a time with the app's commands.
- **The list follows the position, and the position follows the list.** A new position (a remote control key, an import) scrolls the list to it; when the user stops scrolling, the first visible item (the header or a waypoint) is saved. Saving the item already at the top changes nothing, so they never loop. A new roadbook gets a new list (`key(roadbook)`), which opens at its own position.
- **The list snaps to items.** When the user lets go, the list settles with the header or a waypoint starting exactly at the top (`rememberSnapFlingBehavior` with `SnapPosition.Start`): the nearest one after a slow drag, or one in the direction of a fling. No waypoint is left half hidden, and since the saved position has no offset, the screen always matches what is saved.
- **The header is a cell across the whole width, as high as what it shows**, on the roadbook's paper with its line around it, in the roadbook's style, with every line centered (texts that wrap too, and the stacked coordinates on each other). A fixed height (it was two waypoint rows) left no room for the text under a logo that spans the width. From top to bottom: the logo, across the whole width; the name (or "Untitled roadbook", up to two lines); the description (up to two lines); the start and end, side by side with an arrow icon between them (`roadbook_ic_route_arrow`, Material "arrow_forward"), each taking at most half the room so a long name never pushes the other out. Each end is the location the file gives (up to two lines) or, when it leaves it out, the position of the first waypoint, for the start, or the last, for the end: the latitude above the longitude, in degrees and decimal minutes as rally GPS devices show them, with 3 decimals (about 2 m), minutes padded to two digits and a hemisphere letter instead of a sign, e.g. "40°36.635'N" over "3°42.879'W", which stays clear with a decimal comma. The angle is rounded to the thousandth of a minute before it is split, so a minute that rounds up to 60 carries into the degrees; and the number of waypoints (a plural) and the length in kilometers. An empty or blank description is left out. Long texts end in an ellipsis, except the length, which is never cut: the count gives way to it. Other texts use the Material styles, so they follow the app's typography. Nothing in the header reacts to a touch.
- **The length is a domain rule.** `Roadbook.totalDistance` is the sum of every waypoint's distance from the previous one: from the first waypoint to the last, along the route, whatever resets the partial. It is formatted as the waypoint distances (two decimals, for the locale).
- **Every waypoint can reach the top.** The list has empty space below the last waypoint, the height of the screen minus one row. Without it, moving to one of the last waypoints would stop short, the list would report an earlier waypoint, and the position would be lost: "next" could never reach the end.
- **`SetPartialRequested` comes from the viewer through `RoadbookEvents`,** the internal channel that `RoadbookController.events` exposes, so the app gets it however the roadbook is shown.
- **`hiltViewModel()` comes from `androidx.hilt:hilt-lifecycle-viewmodel-compose`,** which needs no Navigation: placing the viewer is the app's job.

## Testing notes

- `ShortDistanceThreshold` and `RoadbookSettings` defaults are unit-tested in `src/test`.
- The domain model is unit-tested in `src/test`: every `Roadbook` invariant (accepted and broken), `Waypoint.partialToSet` with and without a reset, and the validation of `WaypointNumber`, `CanvasPoint`, `Icon` and `Text`. `testWaypoint()` in `domain/roadbook` builds valid waypoints for other tests. `Track` and `Road` have no logic of their own, so they are not tested.
- `toWaypoints()` is tested on routes along the equator, where each step has an exact expected length. Vincenty's iteration stops within about 6 µm of the exact geodesic, so distance assertions allow 10 µm per step measured.
- `tulipExitPoint()` is tested with the cardinal directions on the equator (straight on, right, left, U-turn) and the cases without a direction.
- `Rn2ElementMapper`, `Rn2IconTypes` and `Rn2RoadbookParser` are unit-tested with DTOs and inline JSON: every default, inheritance rule, skipped element and failure reason. `FakeLogger` records the warnings.
- `Rn2RoadbookParserIntegrationTest` parses `src/test/resources/route_example.rn2`, a real Rally Navigator export with 4 shown waypoints.
- `ImportRoadbookUseCaseTest` covers every step that can fail with `FakeRoadbookParser`, `FakeRoadbookRepository` and lambda `RoadbookSource`s. `ImportRoadbookIntegrationTest` imports `route_example.rn2` with the real parser and a real DataStore file, and reads it back after reopening the file.
- `ContentResolverRoadbookSourceTest` runs on Robolectric (SDK 35, set in `src/test/resources/robolectric.properties`, because Robolectric does not support compileSdk 37 yet). It reads real `file://` URIs from a temporary folder, and registers what `content://` URIs return to simulate failures. Robolectric only returns a `null` stream through a registered provider, so that case uses a test `ContentProvider`.
- `RoadbookFileSerializerTest` round-trips `FULL_ROADBOOK` (every field and kind of element), checks the version 1 fixture both ways, and every way a file is unreadable. `DataStoreRoadbookRepositoryTest` uses `FakeDataStore` for read and write failures. `DataStoreRoadbookRepositoryIntegrationTest` uses a real DataStore file in a temporary folder.
- `RoadbookTest` also covers `totalDistance` (one waypoint, several, a partial reset). `RoadbookHeaderTest` (Compose, Robolectric) covers every piece of the header, the placeholder for an empty or blank name, a missing description, the start, arrow and end side by side (found by `RoadbookViewerTestTags.ROUTE_ARROW`), either or both ends replaced by positions (latitude above longitude, every hemisphere, rounding, minutes carrying into the degrees), long names sharing the room, every line centered, a bare roadbook, the logo (shown, absent, across the width above the name, making the header taller), a long name cut after two lines (with native graphics, to measure text) and the Spanish texts and decimal comma. `RoadbookHeader`'s previews show a full header with a logo and a bare one without, in both styles, light and dark. They were also rendered with Robolectric's native graphics in a throwaway test at 420 dp and 1.25× font scale, the app's `RiderTypography`.
- `RoadbookPositionTest` covers the validation of `RoadbookPosition`, the header and the waypoint at each position. `RoadbookTest` covers keeping a position within the roadbook, and moving from the ends (the header, the last waypoint), between the header and the first waypoint, and from past the last waypoint. `MoveRoadbookUseCaseTest` covers both directions, both ends, the header, a position past the last waypoint and no or an unreadable roadbook, with `FakeRoadbookPositionRepository`.
- `DefaultRoadbookControllerTest` uses the real use cases on fake repositories and a lambda `RoadbookSourceFactory`. It runs on Robolectric only because of `Uri`. It checks that `Loaded` is only emitted on success, after the position is reset, and that a command completes with no collector.
- `IconVectorsTest` checks, on the JVM, that every `IconType` draws its own symbol (by vector name), that `UNKNOWN` has none, and that every symbol changes with the theme colors. `IconGalleryPreview` shows every symbol in both styles, light and dark, for visual review.
- `RoadbookColorsTest` covers the palette of each style in light and dark modes, the contrast of the FIA action colors, and the symbol colors with and without a highlighted background. `CanvasGeometryTest` covers road points from the junction, smooth curves through two, three and four points, end angles, arrow heads and end bars.
- `WaypointItemTest` is a Compose UI test on Robolectric (`isIncludeAndroidResources` is on, so strings resolve): what each state shows, the long press (partial or zero) and the tap, and the Spanish formatting. `DistanceFormatTest` covers the formatting on the JVM, and `WaypointTest` the "comes soon" rule.
- `RoadbookViewModelTest` covers every state (including a position past the last waypoint and failing settings), imports (running, succeeding, failing, the failure being shown), the set partial request, and saving the position on scroll (new, the header, same, past the end, no roadbook), with fakes and `MainDispatcherRule`. It runs on Robolectric only because of `Uri`.
- `RoadbookViewerContentTest` (Compose, Robolectric) covers every viewer state, the import button (shown with and without a roadbook, hidden while loading, while riding and while importing, never focused in key mode, in the primary container color with the app theme, and with FIA dark gray over a roadbook and in the primary container color without one; found by `RoadbookViewerTestTags.IMPORT`, as it has no text), the colors with FIA in dark mode (the app's surface and text while loading, empty or unreadable, the FIA paper with a roadbook), each failure message, the long press, the header (above the first waypoint, scrolled out at a waypoint position, showing the logo it is given; found by `RoadbookViewerTestTags.HEADER`), the list scrolling to a new position (the header and the last waypoint included), reporting where the user stopped, and snapping the header or a waypoint to the top after a slow drag (back or forward, to and from the header) and after a fling.
- The drawing itself (`ElementDrawing`, `TulipCanvas`, `NotesCanvas`) is not unit-tested: there is no screenshot testing in the project. The previews, rows and viewer states were checked by rendering them with Robolectric's native graphics (`captureToImage`) in a throwaway test. `ElementCanvasPreview` shows a sample tulip and notes column with every kind of road and element, in both styles, light and dark, for visual review.
- `DataStoreRoadbookPositionRepositoryTest` covers stored, missing and invalid positions, the header stored as 0, read and write failures, and that a saved position is never overwritten by a later first read, with `FakeDataStore`. `DataStoreRoadbookPositionRepositoryIntegrationTest` reopens a real file.
