var capacitorCapacitorZebraPrinterBT = (function (exports, core) {
    'use strict';

    const CapacitorZebraPrinterBT = core.registerPlugin('CapacitorZebraPrinterBT', {
        web: () => Promise.resolve().then(function () { return web; }).then(m => new m.CapacitorZebraPrinterBTWeb()),
    });

    class CapacitorZebraPrinterBTWeb extends core.WebPlugin {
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

    var web = /*#__PURE__*/Object.freeze({
        __proto__: null,
        CapacitorZebraPrinterBTWeb: CapacitorZebraPrinterBTWeb
    });

    exports.CapacitorZebraPrinterBT = CapacitorZebraPrinterBT;

    return exports;

})({}, capacitorExports);
//# sourceMappingURL=plugin.js.map
