package com.rsmart.billing;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Base64;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@CapacitorPlugin(name = "BluetoothPrinter", permissions = {
    @Permission(alias = "bluetoothConnect", strings = { Manifest.permission.BLUETOOTH_CONNECT })
})
public class BluetoothPrinterPlugin extends Plugin {
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private BluetoothSocket socket;
    private OutputStream output;

    @PluginMethod
    public void listPairedDevices(PluginCall call) {
        if (!hasBluetoothPermission()) {
            requestPermissionForAliases(new String[]{"bluetoothConnect"}, call, "bluetoothListPermissionResult");
            return;
        }
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        if (adapter == null) { call.reject("This device does not support Bluetooth."); return; }
        if (!adapter.isEnabled()) { call.reject("Please turn on Bluetooth and try again."); return; }
        try {
            JSArray devices = new JSArray();
            Set<BluetoothDevice> bonded = adapter.getBondedDevices();
            for (BluetoothDevice device : bonded) {
                JSObject item = new JSObject();
                item.put("name", device.getName() == null ? "Bluetooth device" : device.getName());
                item.put("address", device.getAddress());
                item.put("type", device.getType());
                devices.put(item);
            }
            call.resolve(new JSObject().put("devices", devices));
        } catch (SecurityException e) { call.reject("Bluetooth permission was not granted.", e); }
    }

    @PluginMethod
    public void connect(PluginCall call) {
        String address = call.getString("address");
        if (address == null || address.trim().isEmpty()) { call.reject("Select a paired printer first."); return; }
        if (!hasBluetoothPermission()) {
            requestPermissionForAliases(new String[]{"bluetoothConnect"}, call, "bluetoothConnectPermissionResult");
            return;
        }
        IO.execute(() -> {
            try {
                BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
                if (adapter == null || !adapter.isEnabled()) { call.reject("Please turn on Bluetooth."); return; }
                BluetoothDevice device = adapter.getRemoteDevice(address);
                closeConnection();
                BluetoothSocket next = device.createRfcommSocketToServiceRecord(SPP_UUID);
                next.connect();
                socket = next;
                output = next.getOutputStream();
                JSObject result = new JSObject();
                result.put("connected", true);
                result.put("name", device.getName() == null ? "Bluetooth printer" : device.getName());
                result.put("address", address);
                call.resolve(result);
            } catch (Exception e) {
                closeConnection();
                call.reject("Could not connect. Pair the printer in Android Bluetooth settings first, then retry.", e);
            }
        });
    }

    @PluginMethod
    public void printRaw(PluginCall call) {
        String base64 = call.getString("data");
        if (base64 == null || base64.isEmpty()) { call.reject("No print data was supplied."); return; }
        IO.execute(() -> {
            try {
                if (socket == null || !socket.isConnected() || output == null) { call.reject("Printer is not connected."); return; }
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                output.write(bytes);
                output.flush();
                call.resolve(new JSObject().put("sent", bytes.length));
            } catch (Exception e) {
                closeConnection();
                call.reject("Printing failed. Check printer power and paper.", e);
            }
        });
    }

    @PluginMethod
    public void disconnect(PluginCall call) {
        IO.execute(() -> {
            closeConnection();
            call.resolve(new JSObject().put("connected", false));
        });
    }

    @Override
    protected void handleOnDestroy() {
        closeConnection();
        super.handleOnDestroy();
    }

    private boolean hasBluetoothPermission() {
        return Build.VERSION.SDK_INT < 31 ||
            getContext().checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }

    @PermissionCallback
    private void bluetoothListPermissionResult(PluginCall call) {
        if (hasBluetoothPermission()) listPairedDevices(call);
        else call.reject("Bluetooth permission is required to list paired printers.");
    }

    @PermissionCallback
    private void bluetoothConnectPermissionResult(PluginCall call) {
        if (hasBluetoothPermission()) connect(call);
        else call.reject("Bluetooth permission is required to connect the printer.");
    }

    private synchronized void closeConnection() {
        try { if (output != null) output.close(); } catch (Exception ignored) {}
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
        output = null;
        socket = null;
    }
}
