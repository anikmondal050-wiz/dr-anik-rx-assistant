# Dr. Anik Rx Assistant

Android packaging project for the supplied Dr. Anik Rx Assistant HTML application.

## Included tools
- Digital Prescription Pad
- Pediatric Fluid Calculator
- Burn TBSA & Parkland Calculator
- EDD & Gestational Age Calculator
- eGFR & CKD Staging
- BSA & Fluid Restriction
- Clinical Stopwatch
- Standard Calculator

## Build an APK using GitHub (recommended)

1. Sign in to GitHub and create a **new empty repository** named `dr-anik-rx-assistant`.
2. Extract this ZIP on your computer.
3. Upload the extracted project files and folders to the repository root, then commit them to the `main` branch.
4. Open the repository's **Actions** tab.
5. Select **Build Android APK** and click **Run workflow** (or let the first push trigger it).
6. When the workflow finishes successfully, open that workflow run and download the artifact named **Dr-Anik-Rx-Assistant-debug-apk**.
7. Extract the artifact ZIP. Install `app-debug.apk` on your Android phone. If Android asks, allow installation from that source.

The workflow creates the native Android project with Capacitor, applies the supplied launcher icon, and builds a debug APK on GitHub's runner.

## Local build (optional)

Requirements: Node.js 22, Java 21, Android Studio / Android SDK.

```bash
npm install
npx cap add android
npx cap sync android
node scripts/apply-android-icon.mjs
cd android
./gradlew assembleDebug
```

APK output:
`android/app/build/outputs/apk/debug/app-debug.apk`

## App identity
- Display name: Dr. Anik Rx Assistant
- Android application ID: `com.dranik.rxassistant`
- Launcher icon: supplied Dr. Anik Rx Assistant image

## Important clinical-use notice
This package wraps the supplied HTML and retains its existing clinical calculations and prescription workflow. Packaging is not clinical validation. Before patient-care use or public distribution, have every formula, default, unit, edge case, drug entry, and prescription workflow independently reviewed and tested by qualified clinicians. Do not treat calculated outputs as a substitute for clinical judgment. The source currently loads html2canvas from a third-party CDN, so saving prescription images may require an internet connection.


## Prescription PNG saving on Android

The Android GitHub Actions workflow installs a small native WebView bridge for the
prescription image button. On Android 10 and newer, it saves PNG files through
MediaStore to `Downloads/DrAnikRx/` without requesting broad storage permissions.
The ordinary browser download-link fallback remains available when the app is opened
outside the native Android APK.

The native Java sources are in `android-native/`. The workflow copies them into the
Capacitor-generated Android project using `scripts/apply-android-download.mjs`.
