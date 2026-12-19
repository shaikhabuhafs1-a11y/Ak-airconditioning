#!/usr/bin/env bash
set -euo pipefail

# Builds a signed release APK using your private upload keystore,
# copies it into hosting/public/downloads/, updates release-info.json
# with exact version, byte size, SHA-256 checksum, and release date,
# and optionally deploys Firebase Hosting + Firestore Security Rules.
#
# Usage:
#   export KEYSTORE_PATH="$PWD/my-upload-key.jks"
#   export STORE_PASSWORD="your-store-password"
#   export KEY_PASSWORD="your-key-password"
#   ./scripts/publish-release.sh [--deploy]

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

KEYSTORE_FILE="${KEYSTORE_PATH:-$ROOT_DIR/my-upload-key.jks}"

if [[ ! -f "$KEYSTORE_FILE" ]]; then
  echo "ERROR: Release keystore not found at $KEYSTORE_FILE"
  echo "Create one with:"
  echo "  keytool -genkeypair -v -keystore my-upload-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload"
  exit 1
fi

if [[ -z "${STORE_PASSWORD:-}" || -z "${KEY_PASSWORD:-}" ]]; then
  echo "ERROR: STORE_PASSWORD and KEY_PASSWORD environment variables must be set."
  exit 1
fi

export KEYSTORE_PATH="$KEYSTORE_FILE"

echo "==> Building signed release APK..."
./gradlew :app:assembleRelease

APK_SRC="$ROOT_DIR/app/build/outputs/apk/release/app-release.apk"
if [[ ! -f "$APK_SRC" ]]; then
  echo "ERROR: Expected signed APK not found at $APK_SRC"
  exit 1
fi

DEST_DIR="$ROOT_DIR/hosting/public/downloads"
mkdir -p "$DEST_DIR"
APK_DEST="$DEST_DIR/ak-airconditioning-release.apk"
cp "$APK_SRC" "$APK_DEST"

VERSION_NAME="$(grep -E 'versionName\s*=' app/build.gradle.kts | head -n1 | sed -E 's/.*"([^"]+)".*/\1/')"
VERSION_CODE="$(grep -E 'versionCode\s*=' app/build.gradle.kts | head -n1 | sed -E 's/[^0-9]//g')"
FILE_BYTES="$(wc -c < "$APK_DEST" | tr -d ' ')"
FILE_MB="$(python3 -c "print(f'{int($FILE_BYTES)/1048576:.1f} MB')")"
RELEASE_DATE="$(date +%Y-%m-%d)"
SHA256="$(sha256sum "$APK_DEST" | awk '{print $1}')"

cat <<JSON > "$DEST_DIR/release-info.json"
{
  "appName": "AK Airconditioning",
  "packageName": "com.aistudio.akairconditioner.pnqvzx",
  "versionName": "${VERSION_NAME}",
  "versionCode": ${VERSION_CODE},
  "minAndroidVersion": "Android 7.0 (API 24)",
  "releaseDate": "${RELEASE_DATE}",
  "fileSizeBytes": ${FILE_BYTES},
  "fileSizeDisplay": "${FILE_MB}",
  "apkUrl": "/downloads/ak-airconditioning-release.apk",
  "apkAvailable": true,
  "signed": true,
  "sha256": "${SHA256}",
  "releaseNotes": [
    "15+ residential and commercial HVAC services with live INR pricing",
    "Book certified Pune AC technicians with mandatory email confirmation",
    "Real-time Track My Booking with 5-stage progress visualizer",
    "AI AC Service Assistant with safe basic troubleshooting steps",
    "Secure Google Sign-In & Admin Dashboard for live pricing and dispatch"
  ]
}
JSON

echo "==> Packaged signed APK:"
echo "    Path:    $APK_DEST"
echo "    Version: $VERSION_NAME ($VERSION_CODE)"
echo "    Size:    $FILE_MB ($FILE_BYTES bytes)"
echo "    SHA-256: $SHA256"

if [[ "${1:-}" == "--deploy" ]]; then
  echo "==> Deploying Firestore rules & Firebase Hosting..."
  firebase deploy --only firestore:rules,hosting
else
  echo "==> Ready! Deploy with:"
  echo "    firebase deploy --only firestore:rules,hosting"
fi
