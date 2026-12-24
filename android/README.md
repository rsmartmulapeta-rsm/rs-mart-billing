# Android Bluetooth plugin source

This folder contains the first native Android transport component for RS MART.

## Current state
- Lists already-paired Bluetooth devices, connects over Bluetooth Classic SPP, sends raw bytes, and disconnects.
- It does not perform pairing; pair the printer in Android Settings first.
- It is not yet a standalone app. The repository still needs a Capacitor Android project, plugin registration in MainActivity, Android manifest permissions, and a UI connection flow.
- Do not connect XP-F until its printer command protocol is confirmed. Raw byte transport alone does not identify the label language.
- Do not route receipts through this plugin until ATPOS H58BT is verified to accept the selected ESC/POS commands over SPP.

## Integration requirements
1. Add Capacitor Android to the native wrapper and register BluetoothPrinterPlugin in MainActivity.
2. Declare BLUETOOTH_CONNECT with Android 12+ permission handling.
3. Add a paired-printer selector, Connect / Disconnect and Test Print actions.
4. Keep browser print as fallback. Never print automatically on reconnect.
5. Test on the actual H58BT before enabling production receipt printing.

This is an implementation component, not a tested release. It has not changed the live website or Supabase data.
