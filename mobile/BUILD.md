# RS MART Android build setup

This is an isolated mobile packaging path. It does not replace or rewrite the live website files or Supabase data.

## What is included

- Capacitor configuration for package ID `com.rsmart.billing`.
- `npm run mobile:assets` copies the existing billing page, online shopping page, manifest, and icon into `www/`.
- Billing remains the app start page (`index.html)); online shopping remains available at `shop.html`.
- The GitHub Actions workflow at `.github/workflows/android-apk.yml` creates a fresh Capacitor Android project in the runner, restores the RS MART Bluetooth plugin source, and attempts a debug APK build.

## Build the APK

1. Open the repository's **Actions** tab.
2. Select **Build RS MART Android APK**.
3. Tap **Run workflow** and select branch `feature/bluetooth-printer-foundation`.
4. Wait for all workflow steps to complete successfully.
5. Open the completed workflow run and download the artifact named `rs-mart-android-debug-apk`.

The APK is a debug/test build, not a Play Store release. A successful workflow is required before an APK is available.

## Local development

1. Install Node.js 22 and JDK 17.
2. Run `npm install`.
3. Run `npm run mobile:assets`.
4. The repository's `android/` directory currently holds the native plugin source and notes, not a generated Gradle project. Do not run `npx cap add android` directly over it. The CI workflow preserves the Java files, generates a clean project, then restores the plugin.
5. For local builds, follow the same preserve / generate / restore sequence used in `.github/workflows/android-apk.yml`.

## Hardware validation still required

- Install the debug APK on the Android phone and pair ATPOS H58BT in Android Bluetooth Settings.
- Open RS MART > Bluetooth Printer, find paired devices, select ATPOS H58BT, and connect.
- Verify connect, disconnect, app restart, Bluetooth off/on, and printer power off/on.
- Keep browser printing as fallback until actual receipt output is validated.
- Do not send raw label commands to the XP-F label printer until its command language is verified.

## Safety

- No automatic printing occurs on Bluetooth reconnect.
- The app must ask the operator to select and connect a paired printer.
- Never merge this feature branch into `main` until the Android build and hardware tests pass.
