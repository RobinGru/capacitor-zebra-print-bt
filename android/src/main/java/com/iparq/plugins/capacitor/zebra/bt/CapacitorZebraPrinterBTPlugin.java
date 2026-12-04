package com.iparq.plugins.capacitor.zebra.bt;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.os.Build;
import android.util.Log;
import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;
import com.zebra.sdk.comm.BluetoothConnection;
import com.zebra.sdk.comm.ConnectionException;
import com.zebra.sdk.printer.PrinterStatus;
import com.zebra.sdk.printer.ZebraPrinter;
import com.zebra.sdk.printer.ZebraPrinterFactory;
import java.util.Locale;

@CapacitorPlugin(
    name = "CapacitorZebraPrinterBT",
    permissions = {
        @Permission(alias = "bluetoothConnect", strings = { Manifest.permission.BLUETOOTH_CONNECT }),
        @Permission(alias = "bluetoothScan", strings = { Manifest.permission.BLUETOOTH_SCAN })
    }
)
public class CapacitorZebraPrinterBTPlugin extends Plugin {

    private static final String TAG = "ZebraPrinter";
    private static final String CONNECT = "bluetoothConnect";
    private static final String SCAN = "bluetoothScan";
    private final PrinterSession<PrinterStatus, Exception> session = new PrinterSession<>();
    private volatile boolean destroyed;

    @PluginMethod
    public void echo(PluginCall call) {
        JSObject result = new JSObject();
        result.put("value", call.getString("value", ""));
        call.resolve(result);
    }

    @PluginMethod
    public void discover(PluginCall call) {
        if (!isActive(call)) {
            return;
        }
        if (!hasBluetoothPermission(CONNECT)) {
            requestPermissionForAlias(CONNECT, call, "discoverPermissionCallback");
            return;
        }
        listPairedDevices(call);
    }

    @PermissionCallback
    private void discoverPermissionCallback(PluginCall call) {
        execute(() -> {
            if (isActive(call) && requireBluetoothPermission(call, CONNECT)) {
                listPairedDevices(call);
            }
        });
    }

    @SuppressLint("MissingPermission")
    private void listPairedDevices(PluginCall call) {
        try {
            BluetoothAdapter adapter = requireBluetoothAdapter();
            JSArray printers = new JSArray();
            for (BluetoothDevice device : adapter.getBondedDevices()) {
                JSObject info = new JSObject();
                String address = device.getAddress();
                String name = device.getName();
                info.put("name", name != null ? name : "");
                info.put("address", address);
                // Paired Android devices do not supply a reliable vendor or model.
                info.put("manufacturer", "");
                info.put("modelNumber", "");
                info.put("connected", session.isConnectedTo(address));
                printers.put(info);
            }
            JSObject result = new JSObject();
            result.put("printers", printers);
            call.resolve(result);
        } catch (SecurityException error) {
            call.reject("Bluetooth-Berechtigung fehlt.", "BLUETOOTH_PERMISSION_DENIED");
        } catch (IllegalStateException error) {
            call.reject(error.getMessage(), "BLUETOOTH_UNAVAILABLE");
        }
    }

    @PluginMethod
    public void connect(PluginCall call) {
        if (!isActive(call)) {
            return;
        }
        String address = getValidatedAddress(call);
        if (address == null) {
            return;
        }
        // The bundled Zebra SDK calls cancelDiscovery when opening a connection.
        if (!hasBluetoothPermission(CONNECT) || !hasBluetoothPermission(SCAN)) {
            requestPermissionForAliases(new String[] { CONNECT, SCAN }, call, "connectPermissionCallback");
            return;
        }
        connectToPrinter(call, address);
    }

    @PermissionCallback
    private void connectPermissionCallback(PluginCall call) {
        execute(() -> {
            if (!isActive(call) || !requireBluetoothPermission(call, CONNECT) || !requireBluetoothPermission(call, SCAN)) {
                return;
            }
            String address = getValidatedAddress(call);
            if (address != null) {
                connectToPrinter(call, address);
            }
        });
    }

    private String getValidatedAddress(PluginCall call) {
        String address = call.getString("MACAddress");
        if (address != null) {
            address = address.trim().toUpperCase(Locale.ROOT);
        }
        if (address == null || !BluetoothAdapter.checkBluetoothAddress(address)) {
            call.reject("Eine gültige Bluetooth-MAC-Adresse ist erforderlich.", "INVALID_MAC_ADDRESS");
            return null;
        }
        return address;
    }

    private void connectToPrinter(PluginCall call, String address) {
        try {
            requireBluetoothAdapter();
            if (!session.isConnectedTo(address)) {
                session.connect(address, new ZebraTransport(address));
            }
            resolveFlag(call, "success", true);
        } catch (SecurityException error) {
            call.reject("Bluetooth-Berechtigung fehlt.", "BLUETOOTH_PERMISSION_DENIED");
        } catch (Exception error) {
            // Preserve the existing result contract for an unsuccessful connection.
            Log.w(TAG, "Druckerverbindung fehlgeschlagen.");
            resolveFlag(call, "success", false);
        }
    }

    @PluginMethod
    public void isConnected(PluginCall call) {
        if (isActive(call)) {
            resolveFlag(call, "connected", session.isConnected());
        }
    }

    @PluginMethod
    public void printerStatus(PluginCall call) {
        if (!isActive(call)) {
            return;
        }
        PrinterStatus status;
        try {
            status = session.readStatus();
        } catch (Exception error) {
            call.reject("Der Druckerstatus konnte nicht abgefragt werden.", "PRINTER_STATUS_FAILED");
            return;
        }
        if (status == null) {
            resolveFlag(call, "connected", false);
            return;
        }
        JSObject result = new JSObject();
        result.put("connected", true);
        result.put("isReadyToPrint", status.isReadyToPrint);
        result.put("isPaused", status.isPaused);
        result.put("isReceiveBufferFull", status.isReceiveBufferFull);
        result.put("isRibbonOut", status.isRibbonOut);
        result.put("isPaperOut", status.isPaperOut);
        result.put("isHeadTooHot", status.isHeadTooHot);
        result.put("isHeadOpen", status.isHeadOpen);
        result.put("isHeadCold", status.isHeadCold);
        result.put("isPartialFormatInProgress", status.isPartialFormatInProgress);
        call.resolve(result);
    }

    @PluginMethod
    public void print(PluginCall call) {
        if (!isActive(call)) {
            return;
        }
        try {
            session.print(call.getString("cpcl"));
            call.resolve();
        } catch (IllegalArgumentException error) {
            call.reject(error.getMessage(), "INVALID_CPCL");
        } catch (IllegalStateException error) {
            call.reject(error.getMessage(), "PRINTER_NOT_CONNECTED");
        } catch (Exception error) {
            call.reject("Die Druckdaten konnten nicht gesendet werden.", "PRINT_FAILED");
        }
    }

    @PluginMethod
    public void disconnect(PluginCall call) {
        if (!isActive(call)) {
            return;
        }
        try {
            session.disconnect();
            call.resolve();
        } catch (Exception error) {
            call.reject("Die Druckerverbindung konnte nicht geschlossen werden.", "DISCONNECT_FAILED");
        }
    }

    @Override
    protected void handleOnDestroy() {
        destroyed = true;
        execute(() -> {
            try {
                session.disconnect();
            } catch (Exception ignored) {
                Log.w(TAG, "Druckerverbindung konnte beim Beenden nicht geschlossen werden.");
            }
        });
    }

    private static void resolveFlag(PluginCall call, String key, boolean value) {
        JSObject result = new JSObject();
        result.put(key, value);
        call.resolve(result);
    }

    private boolean isActive(PluginCall call) {
        if (destroyed) {
            call.reject("Das Drucker-Plugin wurde beendet.", "PLUGIN_DESTROYED");
            return false;
        }
        return true;
    }

    private boolean hasBluetoothPermission(String alias) {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || getPermissionState(alias) == PermissionState.GRANTED;
    }

    private boolean requireBluetoothPermission(PluginCall call, String alias) {
        if (!hasBluetoothPermission(alias)) {
            call.reject("Bluetooth-Berechtigung fehlt.", "BLUETOOTH_PERMISSION_DENIED");
            return false;
        }
        return true;
    }

    @SuppressLint("MissingPermission")
    private BluetoothAdapter requireBluetoothAdapter() {
        BluetoothManager manager = getContext().getSystemService(BluetoothManager.class);
        BluetoothAdapter adapter = manager == null ? null : manager.getAdapter();
        if (adapter == null) {
            throw new IllegalStateException("Dieses Gerät unterstützt kein Bluetooth.");
        }
        if (!adapter.isEnabled()) {
            throw new IllegalStateException("Bluetooth ist ausgeschaltet.");
        }
        return adapter;
    }

    private static final class ZebraTransport implements PrinterSession.Transport<PrinterStatus, Exception> {

        private final BluetoothConnection connection;
        private ZebraPrinter printer;

        private ZebraTransport(String address) {
            connection = new BluetoothConnection(address);
        }

        @Override
        public void open() throws Exception {
            connection.open();
            printer = ZebraPrinterFactory.getInstance(connection);
            if (printer == null) {
                throw new IllegalStateException("Der Drucker konnte nicht initialisiert werden.");
            }
        }

        @Override
        public boolean isConnected() {
            return printer != null && connection.isConnected();
        }

        @Override
        public PrinterStatus readStatus() throws ConnectionException {
            PrinterStatus status = printer.getCurrentStatus();
            if (status == null) {
                throw new IllegalStateException("Der Drucker hat keinen Status gemeldet.");
            }
            return status;
        }

        @Override
        public void write(byte[] bytes) throws ConnectionException {
            connection.write(bytes);
        }

        @Override
        public void close() throws ConnectionException {
            printer = null;
            connection.close();
        }
    }
}
