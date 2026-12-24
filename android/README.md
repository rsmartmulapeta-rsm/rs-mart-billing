# Android native integration status

The Java Bluetooth Classic SPP plugin and Capacitor registration entry point are provided in this directory.

## Added source
- app/src/main/java/com/rsmart/billing/BluetoothPrinterPlugin.java
- app/src/main/java/com/rsmart/billing/MainActivity.java
- app/src/main/AndroidManifest.xml
- ../src/printers/bluetooth.js

## Important: not a buildable APK yet
The current repository is a static website and has no Node package manifest, Capacitor configuration, Android Gradle project, Gradle wrapper, or bundled mobile web assets. These source files are the native integration layer only. A complete Android app still requires:
1. A Capacitor project and pinned compatible Capacitor Android dependency.
2. Gradle settings/build files and Gradle wrapper.
3. A maintained mobile web asset pipeline that copies the current RS MART web app without forking or overwriting its production website.
4. Runtime registration and permission checks tested on Android 12+ and older devices.
5. Physical-device testing with ATPOS H58BT before enabling receipt output.

Pair the printer in Android Settings first. This plugin lists paired devices; it intentionally does not perform device discovery/pairing. It sends raw bytes only; printer command language is a separate compatibility concern.

No production website files, Supabase data, billing records, or policies have been changed.
