import { WebPlugin } from '@capacitor/core';
export class CapacitorZebraPrinterBTWeb extends WebPlugin {
    async echo({ value }) {
        return { value };
    }
    async discover() {
        throw this.unavailable('Bluetooth-Druck ist nur auf Android verfügbar.');
    }
    async printerStatus() {
        return { connected: false };
    }
    async print() {
        throw this.unavailable('Bluetooth-Druck ist nur auf Android verfügbar.');
    }
    async isConnected() {
        return { connected: false };
    }
    async connect() {
        throw this.unavailable('Bluetooth-Druck ist nur auf Android verfügbar.');
    }
    async disconnect() {
        // Im Browser gibt es keine native Verbindung.
    }
}
//# sourceMappingURL=web.js.map