package com.rsmart.billing;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothSocket;
import android.os.Build;
import android.util.Base64;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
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

@CapacitorPlugin(
    name = "BluetoothPrinter",
    permissions = {
        @Permission(alias = "bluetoothConnect", strings = { Manifest.permission.BLUETOOTH_CONNECT })
    }
)
public class BluetoothPrinterPlugin extends Plugin {
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private BluetoothSocket socket;

    private BluetoothAdapter adapter() {
        BluetoothManager manager = getContext().getSystemService(BluetoothManager.class);
        return manager == null ? null : manager.getAdapter();
    }

    private boolean hasConnectPermission() {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            getPermissionState("bluetoothConnect") == PermissionState.GRANTED;
    }

    @PluginMethod
    public void listPairedDevices(PluginCall call) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasConnectPermission()) {
            requestPermissionForAlias("bluetoothConnect", call, "listPairedDevicesPermissionResult");
            return;
        }
        listDevicesNow(call);
    }

    @PermissionCallback
    private void listPairedDevicesPermissionResult(PluginCall call) {
        if (!hasConnectPermission()) {
            call.reject("Bluetooth permission is required to find paired printers.");
            return;
        }
        listDevicesNow(call);
    }

    private void listDevicesNow(PluginCall call) {
        try {
            BluetoothAdapter adapter = adapter();
            if (adapter == null) { call.reject("This device does not support Bluetooth."); return; }
            if (!adapter.isEnabled()) { call.reject("Turn on Bluetooth and try again."); return; }
            JSArray devices = new JSArray();
            Set<BluetoothDevice> bonded = adapter.getBondedDevices();
            for (BluetoothDevice device : bonded) {
                JSObject item = new JSObject();
                item.put("name", device.getName() == null ? "Bluetooth device" : device.getName());
                item.put("address", device.getAddress());
                devices.put(item);
            }
            JSObject result = new JSObject();
            result.put("devices", devices);
            call.resolve(result);
        } catch (SecurityException e) {
            call.reject("Bluetooth permission denied.", e);
        } catch (Exception e) {
            call.reject("Could not list paired Bluetooth devices: " + e.getMessage(), e);
        }
    }

    @PluginMethod
    public void connect(PluginCall call) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !hasConnectPermission()) {
            requestPermissionForAlias("bluetoothConnect", call, "connectPermissionResult");
            return;
        }
        connectNow(call);
    }

    @PermissionCallback
    private void connectPermissionResult(PluginCall call) {
        if (!hasConnectPermission()) { call.reject("Bluetooth permission is required to connect."); return; }
        connectNow(call);
    }

    private void connectNow(PluginCall call) {
        String address = call.getString("address");
        if (address == null || address.trim().isEmpty()) { call.reject("Select a paired printer."); return; }
        executor.execute(() -> {
            try {
                BluetoothAdapter adapter = adapter();
                if (adapter == null || !adapter.isEnabled()) throw new Exception("Turn on Bluetooth first.");
                BluetoothDevice device = adapter.getRemoteDevice(address);
                if (socket != null) { try { socket.close(); } catch (Exception ignored) {} socket = null; }
                adapter.cancelDiscovery();
                BluetoothSocket next = device.createRfcommSocketToServiceRecord(SPP_UUID);
                try {
                    next.connect();
                } catch (Exception secureError) {
                    try { next.close(); } catch (Exception ignored) {}
                    // Some classic SPP label printers accept only an insecure RFCOMM socket.
                    next = device.createInsecureRfcommSocketToServiceRecord(SPP_UUID);
                    try {
                        next.connect();
                    } catch (Exception insecureError) {
                        try { next.close(); } catch (Exception ignored) {}
                        throw new Exception("SPP connection failed (secure: " +
                            secureError.getMessage() + "; fallback: " +
                            insecureError.getMessage() + ")", insecureError);
                    }
                }
                socket = next;
                JSObject result = new JSObject();
                result.put("name", device.getName() == null ? "Bluetooth printer" : device.getName());
                result.put("address", address);
                call.resolve(result);
            } catch (Exception e) {
                call.reject("Printer connection failed: " + e.getMessage(), e);
            }
        });
    }

    @PluginMethod
    public void printRaw(PluginCall call) {
        String encoded = call.getString("data");
        if (encoded == null || encoded.isEmpty()) encoded = call.getString("dataBase64");
        if (encoded == null || encoded.isEmpty()) { call.reject("No print data received."); return; }
        final String payload = encoded;
        executor.execute(() -> {
            try {
                if (socket == null || !socket.isConnected()) throw new Exception("Printer is not connected. Tap Connect Selected Printer.");
                byte[] bytes = Base64.decode(payload, Base64.DEFAULT);
                OutputStream output = socket.getOutputStream();
                output.write(bytes);
                output.flush();
                call.resolve();
            } catch (Exception e) {
                call.reject("Bluetooth print failed: " + e.getMessage(), e);
            }
        });
    }

    @PluginMethod
    public void disconnect(PluginCall call) {
        executor.execute(() -> {
            try {
                if (socket != null) { socket.close(); socket = null; }
                call.resolve();
            } catch (Exception e) {
                call.reject("Could not disconnect printer: " + e.getMessage(), e);
            }
        });
    }

    @Override
    protected void handleOnDestroy() {
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
        executor.shutdown();
        super.handleOnDestroy();
    }
}
