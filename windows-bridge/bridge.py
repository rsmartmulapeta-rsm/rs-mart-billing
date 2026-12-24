import base64, json, threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

HOST = "127.0.0.1"
PORT = 8765

class Handler(BaseHTTPRequestHandler):
    def _send(self, code, payload):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", "Content-Type")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_OPTIONS(self):
        self._send(200, {"ok": True})

    def do_GET(self):
        if self.path == "/api/health":
            return self._send(200, {"ok": True, "service": "RS MART Windows Printer Bridge"})
        if self.path == "/api/printers":
            usb, ports = [], []
            try:
                import win32print
                flags = win32print.PRINTER_ENUM_LOCAL | win32print.PRINTER_ENUM_CONNECTIONS
                usb = sorted({p[2] for p in win32print.EnumPrinters(flags)})
            except Exception:
                pass
            try:
                from serial.tools import list_ports
                ports = [{"port": p.device, "description": p.description} for p in list_ports.comports()]
            except Exception:
                pass
            return self._send(200, {"usbPrinters": usb, "bluetoothPorts": ports})
        return self._send(404, {"error": "Not found"})

    def do_POST(self):
        if self.path != "/api/print":
            return self._send(404, {"error": "Not found"})
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if length <= 0 or length > 1000000:
                return self._send(400, {"error": "Invalid print payload"})
            data = json.loads(self.rfile.read(length).decode("utf-8"))
            raw = base64.b64decode(data.get("dataBase64", ""), validate=True)
            if not raw or len(raw) > 500000:
                return self._send(400, {"error": "Empty or oversized print data"})
            transport = data.get("transport")
            target = data.get("target")
            if transport == "usb":
                import win32print
                if not target:
                    return self._send(400, {"error": "Select a Windows USB printer"})
                handle = win32print.OpenPrinter(target)
                try:
                    job = win32print.StartDocPrinter(handle, 1, ("RS MART Labels", None, "RAW"))
                    try:
                        win32print.StartPagePrinter(handle)
                        win32print.WritePrinter(handle, raw)
                        win32print.EndPagePrinter(handle)
                    finally:
                        win32print.EndDocPrinter(handle)
                finally:
                    win32print.ClosePrinter(handle)
            elif transport == "bluetooth":
                import serial
                if not target or not target.upper().startswith("COM"):
                    return self._send(400, {"error": "Select a paired Bluetooth outgoing COM port"})
                with serial.Serial(target, 9600, timeout=3, write_timeout=5) as port:
                    port.write(raw)
                    port.flush()
            else:
                return self._send(400, {"error": "Transport must be usb or bluetooth"})
            return self._send(200, {"ok": True, "bytesSent": len(raw)})
        except Exception as exc:
            return self._send(500, {"error": str(exc)})

    def log_message(self, *_):
        pass

if __name__ == "__main__":
    print("RS MART Windows Printer Bridge listening on http://127.0.0.1:8765")
    ThreadingHTTPServer((HOST, PORT), Handler).serve_forever()
