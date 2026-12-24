# RS MART Android build setup

This is an isolated mobile packaging path. It does not replace or rewrite the live website files.

## What is included

- Capacitor configuration for package ID `com.rsmart.billing`.
- `npm run mobile:assets` copies the existing billing page, online shopping page, manifest, and icon into `www/`.
- Billing remains the app start page (`index.html`); online shopping remains available at `shop.html`.

## Build prerequisites

- Node.js LTS and npm
- Android Studio with Android SDK
- A supported JDK for the selected Android Gradle Plugin
- Android device with Bluetooth enabled

## Initial setup on a development computer

1. Run `npm install`.
2. Run `npm run mobile:assets`.
3. The repository currently contains Bluetooth plugin source notes under `android/`, but it is not yet a generated Gradle Android project. Do not run `npx cap add android` over that folder. First move/reconcile the existing plugin source into the generated Android project after reviewing it.
4. Generate the Android project in a clean working copy, install the matching Capacitor Android package, then register the Bluetooth plugin in the generated `MainActivity`.
5. Run `npx cap sync android`, open the generated project in Android Studio, and build a debug APK.
6. Test on the actual ATPOS H58BT before enabling receipt printing in the billing UI.

## Important safety notes

- This setup does not yet produce an APK.
- The current website/browser print flow remains the fallback.
- No automatic printing occurs on Bluetooth reconnect.
- The app must ask the operator to select and connect a paired printer.
- Do not send raw label commands to the XP-F label printer until its command language is verified.
- Never merge this feature branch into `main` until the build and hardware tests pass.
