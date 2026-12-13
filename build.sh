#!/usr/bin/env bash
# Build all GlobalCalc deliverables:
#   - web app (static files; no build step)
#   - Android debug APK
#   - desktop executables (linux binary, windows .exe, macos binary)
set -e
ROOT="$(cd "$(dirname "$0")" && pwd)"
DIST="$ROOT/dist"
mkdir -p "$DIST"

# 1) Desktop executables (cross-compiled with Go)
echo "== Building desktop executables (Go) =="
(cd "$ROOT/desktop" && \
  GOOS=linux GOARCH=amd64 go build -o "$DIST/globalcalc" . && \
  GOOS=windows GOARCH=amd64 go build -o "$DIST/globalcalc.exe" . && \
  GOOS=darwin GOARCH=amd64 go build -o "$DIST/globalcalc-darwin" .)

# 2) Android APK (requires Gradle + Android SDK)
echo "== Building Android APK (Gradle) =="
GRADLE_BIN=""
if command -v gradle >/dev/null 2>&1; then
  GRADLE_BIN="$(command -v gradle)"
elif [ -x /opt/gradle-8.7/bin/gradle ]; then
  GRADLE_BIN=/opt/gradle-8.7/bin/gradle
fi
if [ -n "$GRADLE_BIN" ]; then
  (cd "$ROOT/android" && "$GRADLE_BIN" --no-daemon :app:assembleDebug)
else
  echo "gradle not found; skipping Android build" >&2
fi

# 3) Copy the Android APK into dist/ if it was built
if [ -f "$ROOT/android/app/build/outputs/apk/debug/app-debug.apk" ]; then
  cp -f "$ROOT/android/app/build/outputs/apk/debug/app-debug.apk" "$DIST/app-debug.apk"
fi

echo
echo "Build complete. Artifacts in $DIST:"
ls -la "$DIST"
