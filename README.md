# NextPVR Guide – native Android app

Your NextPVR PWA wrapped in a native Android app that talks to the server directly by IP.

## Build (Android Studio)
1. Open this folder in Android Studio (latest) and let Gradle sync.
2. Run on a device/emulator, or Build > Build APK(s). Release APK ends up in app/build/outputs/apk/release/.

## Build (no Android Studio)
Push this folder to a GitHub repo. The included workflow (.github/workflows/build.yml)
builds the APK; download it from the Actions run's "Artifacts".

## First run
Server defaults to 192.168.0.218 (change it in Setup if yours differs; enter e.g. 192.168.0.218 or 192.168.0.218:8866;
port defaults to 8866) and your NextPVR PIN, then Save & Sync. Use http://... or https://... to be explicit.

## How it works
- app/src/main/assets/index.html is your web app (service worker / install bits removed, server field added).
- MainActivity intercepts the app's /service?... requests and forwards them natively to http://<ip>:<port>/service?...
- Cleartext HTTP is enabled for LAN servers. Self-signed HTTPS certificates are not supported.
