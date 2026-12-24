// RS MART native Bluetooth printer adapter.
// Printer command languages are deliberately not guessed here.
export const rsMartBluetoothPrinter = {
  available() { return Boolean(window.Capacitor?.Plugins?.BluetoothPrinter); },
  async listPairedDevices() {
    const plugin = window.Capacitor?.Plugins?.BluetoothPrinter;
    if (!plugin) throw new Error('Bluetooth printing requires the RS MART Android app.');
    const result = await plugin.listPairedDevices();
    return result.devices || [];
  },
  async connect(address) {
    const plugin = window.Capacitor?.Plugins?.BluetoothPrinter;
    if (!plugin) throw new Error('Open RS MART in the Android app to connect a Bluetooth printer.');
    if (!address) throw new Error('Choose a paired printer first.');
    return plugin.connect({ address });
  },
  async printRaw(bytes) {
    const plugin = window.Capacitor?.Plugins?.BluetoothPrinter;
    if (!plugin) throw new Error('Native Bluetooth printing is not available in this browser.');
    const data = bytes instanceof Uint8Array ? bytes : new Uint8Array(bytes);
    let binary = '';
    for (let i = 0; i < data.length; i++) binary += String.fromCharCode(data[i]);
    return plugin.printRaw({ data: btoa(binary) });
  },
  async disconnect() {
    const plugin = window.Capacitor?.Plugins?.BluetoothPrinter;
    if (!plugin) return { connected: false };
    return plugin.disconnect();
  }
};
