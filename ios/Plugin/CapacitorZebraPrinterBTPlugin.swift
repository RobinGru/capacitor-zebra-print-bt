import Capacitor
import Foundation

@objc(CapacitorZebraPrinterBTPlugin)
public class CapacitorZebraPrinterBTPlugin: CAPPlugin, CAPBridgedPlugin {
    private let implementation = CapacitorZebraPrinterBT()
    public let identifier = "CapacitorZebraPrinterBTPlugin"
    public let jsName = "CapacitorZebraPrinterBT"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "echo", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "discover", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "printerStatus", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "print", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isConnected", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "connect", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "disconnect", returnType: CAPPluginReturnPromise)
    ]

    @objc func echo(_ call: CAPPluginCall) {
        call.resolve(["value": implementation.echo(call.getString("value") ?? "")])
    }

    @objc func discover(_ call: CAPPluginCall) { rejectBluetooth(call) }
    @objc func print(_ call: CAPPluginCall) { rejectBluetooth(call) }
    @objc func connect(_ call: CAPPluginCall) { rejectBluetooth(call) }

    @objc func printerStatus(_ call: CAPPluginCall) { call.resolve(["connected": false]) }
    @objc func isConnected(_ call: CAPPluginCall) { call.resolve(["connected": false]) }
    @objc func disconnect(_ call: CAPPluginCall) { call.resolve() }

    private func rejectBluetooth(_ call: CAPPluginCall) {
        call.unavailable("Bluetooth-Druck ist nur auf Android verfügbar.")
    }
}
