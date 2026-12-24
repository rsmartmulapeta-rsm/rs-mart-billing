# RS MART Bluetooth Printer Integration

## Scope
Add direct Bluetooth printing for the existing RS MART billing web application without changing Supabase tables, records, authentication, billing calculations, stock logic, or online-store behavior.

Target printers:
- ATPOS H58BT: 58 mm receipt printer.
- XP-F: 50 x 30 mm barcode label printer (model/protocol still needs confirmation from the printer's label or manual).

## Current application baseline
The repository currently contains a static web application (index.html, shop.html, manifest.webmanifest, sw.js). The existing print flows use browser print windows / window.print(). There is no Android native project, Windows desktop project, Bluetooth transport module, or printer bridge in the repository.

## Required architecture
A normal browser page cannot reliably open Bluetooth Classic SPP connections on both Android and Windows. Web Bluetooth is not a dependable substitute for these thermal printers and is not supported consistently across the required platforms.

Use a shared JavaScript printer interface with platform adapters:
1. Android app wrapper (Capacitor + native Android Bluetooth Classic SPP bridge) for paired-device discovery, connect, send ESC/POS receipt bytes, and send the XP-F label language/bitmap commands once its protocol is confirmed.
2. Windows desktop wrapper or local print bridge with explicit device selection and Bluetooth/USB transport. Keep the current browser print flow as a fallback.
3. Store only selected printer identifiers/preferences locally on each device. Do not store Bluetooth credentials or business data in printer settings.
4. Expose separate actions: Connect receipt printer, Connect label printer, Test receipt, Test label, and Disconnect.
5. Never auto-print a bill merely because a device reconnects. Print only after the user confirms a bill/label action.

## Safety and compatibility requirements
- Preserve the existing browser print functions as fallback.
- Do not change Supabase schema, RLS policies, product/barcode data, sales, sale_items, expenses, or authentication.
- Do not claim auto-connect works until tested on the actual ATPOS H58BT and XP-F hardware.
- Confirm XP-F exact model/protocol before implementing its raw command format; do not assume ESC/POS.
- Test Android and Windows separately, including reconnect after printer power-cycle, paper-out, Bluetooth off/on, duplicate print prevention, and 50 x 30 mm label alignment.

## Implementation status

Completed on the isolated feature/bluetooth-printer-foundation branch:
- Added Capacitor package/config and a script to copy the existing billing and online-store pages into a separate mobile asset folder.
- Added Android Bluetooth Classic SPP plugin source for paired-device listing, connect, raw byte transport, and disconnect.
- Added an Android-side printer settings panel to the billing page with Find Paired Printers, Connect, and Disconnect actions.
- The panel is available only when the native Android plugin is present. In an ordinary browser it explains that browser printing remains the fallback.
- Existing billing/report functions and browser print paths remain in place.

Not yet completed or verified:
- A generated Gradle Android project and installable APK.
- Compilation of the native Android plugin and runtime permission flow.
- Actual connection/printing tests with ATPOS H58BT.
- XP-F printer command language confirmation and label printing.
- Windows Bluetooth/USB bridge.
- Any automatic reconnect or automatic printing. The current UI requires an operator action to connect and does not print on connection.

No production main branch, Supabase schema/data, sales, stock, authentication, or online-store behavior has been changed.