# Nepoli Android — test project

This is source, not a compiled APK. The Android wrapper loads the existing HTTPS game in online mode, and packages a local AI version based on the latest Pick Options 85% client and existing authoritative game engine for offline play. The website is not modified. App ID: com.nepoli.callshow (chosen for this prototype). Android 8+; compile/target SDK 35. Online game and browser share the same rooms; the app has its own browser storage, so use your recovery PIN when moving an existing seat from browser to app. Offline games run locally and end when leaving the offline mode; online-only menus and idle timer are hidden/disabled in offline mode. Online voice requires microphone permission and network support.

## Build with GitHub Actions (no local Android Studio needed)
1. Extract this ZIP and create a NEW GitHub repository, e.g. Nepoli-Android. Do not overwrite your existing Render game repo.
2. Upload everything at the root, including the hidden `.github` directory and its workflow. If uploading via web UI, create `.github/workflows/build-apk.yml` manually from the included file if the hidden folder is omitted. GitHub's Actions must be enabled.
3. Open Actions > Build Nepoli test APK > Run workflow. After successful completion, open the run and download the Nepoli-test-APK artifact. Extract it to obtain app-debug.apk.
4. Transfer the APK to your Android phone, open it, and allow installing from the specific file-manager/browser source if Android asks. Disable that source permission afterwards. Only share a build from your own trusted repo.

## Build locally
Install Android Studio (JDK 17), SDK platform 35, build tools 35.0.0. Open the extracted project. If Studio asks for Gradle, use Gradle 8.9 (local installation; no wrapper bundled). Build > Generate App Bundles or APKs > Generate APKs (debug), or run `gradle :app:assembleDebug`. Output: app/build/outputs/apk/debug/app-debug.apk.

## Test before distributing
Online: create room, join from browser, discard/draw, check animations, Smart Help, recovery PIN, inactivity, microphone and invitation copying. Offline: airplane mode, start a match, play through SHOW and next round, rotate phone. Test Android back button and reconnect. The native wrapper and APK have not been built or tested on an Android device here. Debug signing is for testing: CI builds can use different debug signing keys, requiring uninstall before installing a subsequent build. Use a stable private release key for ongoing distribution; never commit signing secrets. A signed Android App Bundle and Play policy/privacy disclosures are needed before Play Store publication. Retain card art credits and license files. Android online functionality depends on the live Render version and service availability.
