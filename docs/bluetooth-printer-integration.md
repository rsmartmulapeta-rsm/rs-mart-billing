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
Foundation/architecture only. No production application code or data has been changed by this document. The next implementation stage is to add the native Android wrapper and Windows bridge, then connect the shared printer interface to the existing receipt and label print buttons.
