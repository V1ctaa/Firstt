# GlobalCalc — International Calculator

A fully functional international calculator with three targets:

- **Web app** — static HTML/CSS/JS (also servable via a small Node server)
- **Android app** — native APK (Kotlin-free Java, built with Gradle + AGP)
- **Desktop executables** — Linux binary, Windows `.exe`, and macOS binary (built with Go)

All targets share the same international features:

- **Multi-language UI**: English, Español, Français, Deutsch, हिन्दी, العربية
- **Locale number formatting**: per-language decimal separator (e.g. `.` for en/hi, `,` for es/fr/de, `٫` for ar) and grouping separator (e.g. `,` for en/es/de, ` ` for fr, `٬` for ar)
- **Currency selection**: USD (`$`), EUR (`€`), GBP (`£`), INR (`₹`), JPY (`¥`), BRL (`R$`)
- **Full calculator operations**: `+`, `-`, `×`, `÷`, `=`, `%`, `±`, backspace (⌫), and AC/Clear
- Division by zero shows a localized error message

## Project structure

```
.
├── web/                  # Web calculator (static files + Node server)
│   ├── index.html
│   ├── css/style.css
│   ├── js/i18n.js       # language / currency resources
│   ├── js/engine.js     # locale-aware calculator engine
│   ├── js/main.js       # UI wiring
│   ├── server.js        # minimal static file server
│   └── tests/           # engine + UI tests (Node)
├── android/              # Android app (Gradle + AGP, Java sources)
│   └── app/src/main/...
├── desktop/              # Desktop CLI (Go)
│   ├── main.go
│   ├── engine.go
│   └── engine_test.go
├── dist/                 # Built artifacts (APK, executables)
└── build.sh              # builds everything into dist/
```

## Prerequisites

- Node.js (for the web app server and tests)
- Go (for the desktop executables)
- JDK 17+ and the Android SDK (for the Android APK)
- Git and `gh` (to publish to GitHub)

## Build everything

```bash
./build.sh
```

This produces in `dist/`:

- `app-debug.apk` — Android debug APK (signed with the debug key)
- `globalcalc` — Linux executable
- `globalcalc.exe` — Windows executable (real PE file)
- `globalcalc-darwin` — macOS executable

## Web app and marketing site

A marketing landing page is served at the site root (`index.html`). The web calculator is at `web/index.html`, and build artifacts are under `dist/`.

Open `web/index.html` directly in a browser, or serve the whole project with the included Node static server:

```bash
node web/server.js
# then open http://localhost:8080/ (marketing site)
# or http://localhost:8080/web/index.html (the web calculator)
```

Use the language selector to switch between English, Español, Français, Deutsch, हिन्दी and العربية; the decimal separator and number formatting follow the selected language. The currency selector changes the symbol shown before the result.

## Android app

The app source lives in `android/`. To build manually:

```bash
cd android
gradle :app:assembleDebug        # or /opt/gradle-8.7/bin/gradle :app:assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

The app supports the same language buttons (English, Español, Français, Deutsch, हिन्दी, العربية) and currency buttons ($, €, £, ₹, ¥, R$).

## Desktop CLI

```bash
./dist/globalcalc "2+3*4"
./dist/globalcalc --lang=de "1234.5+0"
echo "1/0" | ./dist/globalcalc --lang=es
```

Options: `--lang=<en|es|fr|de|hi|ar>`, `--currency=<USD|EUR|GBP|INR|JPY|BRL>`. Expressions support `+`, `-`, `*`, `/`, unary `-`, and parentheses with standard precedence. Results are printed with the chosen currency symbol and locale number formatting.

## Tests

```bash
node web/tests/engine.test.js
node web/tests/ui.test.js
cd desktop && go test ./...
```

## Publishing to GitHub

The repository is published by pushing this branch:

```bash
git push origin <branch>
```

Artifacts are also stored in the `dist/` folder of the repository.

## Live hosting

The repository is public, so the files are also served via the jsDelivr GitHub CDN:

- Marketing site: https://cdn.jsdelivr.net/gh/V1ctaa/Firstt@kilo/late-crane-602/index.html
- Web calculator: https://cdn.jsdelivr.net/gh/V1ctaa/Firstt@kilo/late-crane-602/web/index.html
- Android APK: https://cdn.jsdelivr.net/gh/V1ctaa/Firstt@kilo/late-crane-602/dist/app-debug.apk
- Linux binary: https://cdn.jsdelivr.net/gh/V1ctaa/Firstt@kilo/late-crane-602/dist/globalcalc
- Windows .exe: https://cdn.jsdelivr.net/gh/V1ctaa/Firstt@kilo/late-crane-602/dist/globalcalc.exe
- macOS binary: https://cdn.jsdelivr.net/gh/V1ctaa/Firstt@kilo/late-crane-602/dist/globalcalc-darwin
