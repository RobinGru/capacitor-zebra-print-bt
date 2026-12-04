# Zebra-Drucker für Capacitor

Capacitor-Plugin für den Bluetooth-Druck mit Zebra-Geräten unter Android. Es listet bereits gekoppelte Bluetooth-Geräte, verbindet sich per MAC-Adresse und sendet CPCL-Druckdaten. Es gibt keinen BLE-Scan und keinen nativen Druck unter iOS oder im Browser.

## Voraussetzungen

- Capacitor **9**, Node.js **24** oder neuer.
- Für den Android-Build: JDK **21**, Android SDK **37**, Gradle **9.8.2** (per Wrapper) und Android Gradle Plugin **9.4.1**.
- Android **8.0** (API 26) oder neuer. Den Drucker zuerst in den Android-Einstellungen koppeln.
- Android 12 oder neuer fragt beim Auflisten oder Verbinden nach Zugriff auf Geräte in der Nähe. Das Plugin verlangt keinen Standortzugriff. Die mitgelieferte Zebra-Bibliothek benötigt beim Verbindungsaufbau auch die Bluetooth-Scan-Berechtigung, weil sie eine eventuell laufende Suche abbricht.

## Aus diesem Fork installieren

Installiere ein Paket aus diesem Repository, nicht blind das gleichnamige Paket aus der öffentlichen npm-Registry. Erzeuge das Paket aus der gewünschten Revision:

```bash
git clone https://github.com/RobinGru/capacitor-zebra-print-bt.git
cd capacitor-zebra-print-bt
npm ci
npm pack
```

Installiere die erzeugte Datei in deiner Capacitor-9-App und synchronisiere Android:

```bash
npm install /pfad/zur/capacitor-zebra-print-bt-1.0.0.tgz
npx cap sync android
```

## Verwendung

```ts
import { CapacitorZebraPrinterBT as zebra } from 'capacitor-zebra-print-bt';

const { printers } = await zebra.discover();
const device = printers.find(({ address }) => address === '00:11:22:33:44:55');
if (!device) throw new Error('Drucker nicht gekoppelt.');

const { success } = await zebra.connect({ MACAddress: device.address });
if (!success) throw new Error('Verbindung fehlgeschlagen.');

try {
  const status = await zebra.printerStatus();
  if (status.isReadyToPrint) {
    await zebra.print({ cpcl: '! 0 200 200 210 1\r\nTEXT 4 0 20 30 Test\r\nFORM\r\nPRINT\r\n' });
  }
} finally {
  await zebra.disconnect();
}
```

| Methode | Verhalten |
| --- | --- |
| `discover()` | Gibt bereits gekoppelte Geräte zurück, nicht nur Zebra-Drucker. |
| `connect({ MACAddress })` | Gibt `{ success: boolean }` zurück. Eine ungültige Adresse oder verweigerte Berechtigung führt zu einem Fehler. |
| `isConnected()` | Meldet, ob aktuell eine Druckerverbindung besteht. |
| `printerStatus()` | Liefert Statusfelder bei bestehender Verbindung, sonst `{ connected: false }`. Scheitert die Abfrage, meldet sie einen Fehler. |
| `print({ cpcl })` | Überträgt nicht leere CPCL-Daten als UTF-8. Die Übertragung ist keine Bestätigung, dass der Drucker das Etikett ausgegeben hat. |
| `disconnect()` | Schließt die aktuelle Verbindung. |
| `echo({ value })` | Gibt den Wert für einen einfachen Integrationstest zurück. |

Unter iOS und im Browser melden `discover`, `connect` und `print`, dass Bluetooth-Druck nicht verfügbar ist. Die Statusmethoden melden keine Verbindung.

## Entwicklung

```bash
npm ci
npm test
npm run verify:android
```

Die [Android-Beispiel-App](example/README.md) testet den Ablauf mit einem gekoppelten Drucker. Ein echter Drucktest braucht ein Android-Gerät und einen Zebra-Drucker. Die iOS-Registrierung kann auf einem Mac mit Xcode und CocoaPods über `npm run verify:ios` gebaut werden.

Die vorhandene Herstellerbibliothek Link-OS 2.14.5198 bleibt unverändert. Ein SDK-Wechsel sollte mit den eingesetzten Druckermodellen getestet und vor einer Weitergabe auf die Lizenzbedingungen geprüft werden.

Das Projekt ist ein Fork von [phparch/capacitor-zebra-print-bt](https://github.com/phparch/capacitor-zebra-print-bt), das auf [cleversolutions/zebraCapacitor](https://github.com/cleversolutions/zebraCapacitor) aufbaut.
