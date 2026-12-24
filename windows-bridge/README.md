# RS MART Windows Printer Bridge

This local helper exposes a loopback-only HTTP endpoint for raw label printing.
It supports:
- USB: a Windows-installed printer queue using the RAW spooler datatype.
- Bluetooth: a paired printer exposed by Windows as an outgoing COM port (SPP).

Run RSMartPrinterBridge.exe, then keep it running while RS MART is open.
Health: http://127.0.0.1:8765/api/health
Printer discovery: http://127.0.0.1:8765/api/printers

Bluetooth COM ports must be paired in Windows Settings first. Check the outgoing
COM port in Bluetooth settings / Device Manager. The bridge currently uses 9600
baud; actual printer baud and TSPL compatibility must be verified on the device.
USB printing requires the printer to be installed in Windows as a printer queue
that accepts RAW jobs. The helper binds only to 127.0.0.1 and does not expose the
printer to the network.
