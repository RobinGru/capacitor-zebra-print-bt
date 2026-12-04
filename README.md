# Zebra-Drucker für Capacitor

Capacitor-Plugin für den Bluetooth-Druck mit Zebra-Geräten unter Android. Es listet bereits gekoppelte Bluetooth-Geräte, verbindet sich per MAC-Adresse und sendet CPCL-Druckdaten. Es gibt keinen BLE-Scan und keinen nativen Druck unter iOS oder im Browser.

## Voraussetzungen

- Capacitor **8.5.1 bis 9.x**. Node.js **22.12+** mit Capacitor 8 bzw. **24+** mit Capacitor 9.
- Für Android: JDK **21**. Die App verwendet ihre eigene Android-Buildkonfiguration (SDK **36** bei Capacitor 8.5, SDK **37** bei 9). Der eigenständige Plugin-Build nutzt Capacitor 8.6.3, Gradle **8.14.3** und Android Gradle Plugin **8.13.0**.
- Android **7.0** (API 24) oder neuer mit Capacitor 8.5; mit Capacitor 9 gilt Android **8.0** (API 26) als Mindestversion. Den Drucker zuerst in den Android-Einstellungen koppeln.
- Android 12 oder neuer fragt beim Auflisten oder Verbinden nach Zugriff auf Geräte in der Nähe. Das Plugin verlangt keinen Standortzugriff. Die mitgelieferte Zebra-Bibliothek benötigt beim Verbindungsaufbau auch die Bluetooth-Scan-Berechtigung, weil sie eine eventuell laufende Suche abbricht.

Capacitor 8.5.0 wird wegen eines [bekannten Sicherheitsproblems](https://github.com/advisories/GHSA-rvm3-566m-v7fv) nicht unterstützt. Unter 8.x empfehlen wir den aktuellen 8.x-Patchstand.

## Aus diesem Fork installieren

Installiere ein Paket aus diesem Repository, nicht blind das gleichnamige Paket aus der öffentlichen npm-Registry. Erzeuge das Paket aus der gewünschten Revision:

```bash
git clone https://github.com/RobinGru/capacitor-zebra-print-bt.git
cd capacitor-zebra-print-bt
npm ci
npm pack
```

Installiere die erzeugte Datei in deiner Capacitor-App (8.5.1 oder neuer, bis 9.x) und synchronisiere Android:

```bash
npm install /pfad/zur/capacitor-zebra-print-bt-1.0.0.tgz
npx cap sync android
```

## Zebra Link-OS 2.17.5585 separat bereitstellen

Das Repository und das npm-Paket enthalten **keine Zebra-Herstellerbibliotheken**. JavaScript und TypeScript lassen sich ohne das SDK bauen. Für jeden Android-Build braucht man das separat bezogene **Link-OS Android SDK 2.17.5585**.

1. Lade das Android-ZIP [bei Zebra](https://www.zebra.com/gb/en/support-downloads/software/printer-software/link-os-multiplatform-sdk.html) herunter. Bewahre es außerhalb des Git-Repositories auf. Alternativ kannst du den enthaltenen Ordner `Link-OS_SDK/Android/v2.17.5585/lib` verwenden.
2. Ergänze im App-Modul `android/app/build.gradle` innerhalb des vorhandenen `android`-Blocks die folgenden Verpackungseinstellungen. Dadurch werden gleichnamige Lizenz- und Metadatendateien aus den Hersteller-JARs zusammengeführt.

   ```groovy
   android {
       packagingOptions {
           resources {
               merges += ['META-INF/LICENSE.txt', 'META-INF/NOTICE.txt',
                          'META-INF/NOTICE', 'META-INF/LICENSE', 'META-INF/DEPENDENCIES']
           }
       }
   }
   ```

3. Gib beim Android-Build den absoluten, lokalen Pfad zum ZIP oder `lib`-Ordner an:

   ```bash
   cd android
   ./gradlew :app:assembleDebug -PzebraLinkOsSdk="/pfad/zum/zebra-linkos-mpsdk-android-v2-17-5585.zip"
   ```

Alternativ ist die Umgebungsvariable `ZEBRA_LINK_OS_SDK` möglich. Für Android Studio kannst du `zebraLinkOsSdk` in deiner persönlichen Datei `~/.gradle/gradle.properties` setzen. Der Gradle-Wert hat Vorrang. Beim ZIP entpackt Gradle nur die benötigten JARs in sein Build-Verzeichnis. Ohne SDK, bei fehlenden Dateien oder falscher Version stoppt der Build mit einer Meldung.

Vor der Weitergabe einer integrierten App die Lizenzbedingungen prüfen. Der Druckablauf bleibt klassisches Bluetooth; BLE und TLS werden durch diese Einstellung nicht eingeschaltet.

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
| `connect({ MACAddress })` | Öffnet die Verbindung neu, auch bei derselben Adresse. Gibt `{ success: boolean }` zurück. Eine ungültige Adresse oder verweigerte Berechtigung führt zu einem Fehler. |
| `isConnected()` | Meldet, ob aktuell eine Druckerverbindung besteht. |
| `printerStatus()` | Liefert Statusfelder bei bestehender Verbindung, sonst `{ connected: false }`. Scheitert die Abfrage, meldet sie einen Fehler. |
| `print({ cpcl })` | Überträgt nicht leere CPCL-Daten als UTF-8. Die Übertragung ist keine Bestätigung, dass der Drucker das Etikett ausgegeben hat. |
| `disconnect()` | Schließt die aktuelle Verbindung. |
| `echo({ value })` | Gibt den Wert für einen einfachen Integrationstest zurück. |

Wenn eine Statusabfrage oder Datenübertragung scheitert, wird die Verbindung verworfen. Verbinde den Drucker danach neu. Ein fehlgeschlagener Druck wird nicht automatisch wiederholt, da der Drucker bereits einen Teil der Daten erhalten haben kann.

Unter iOS und im Browser melden `discover`, `connect` und `print`, dass Bluetooth-Druck nicht verfügbar ist. Die Statusmethoden melden keine Verbindung.

## Entwicklung

```bash
npm ci
npm test
ZEBRA_LINK_OS_SDK="/pfad/zum/zebra-linkos-mpsdk-android-v2-17-5585.zip" npm run verify:android
```

Die [Android-Beispiel-App](example/README.md) testet den Ablauf mit einem gekoppelten Drucker. Ein echter Drucktest braucht ein Android-Gerät und einen Zebra-Drucker. Die iOS-Registrierung kann auf einem Mac mit Xcode und CocoaPods über `npm run verify:ios` gebaut werden. Unter iOS mit Capacitor 8.5 ist CocoaPods vorgesehen; das Swift-Package-Manifest bleibt auf Capacitor 9 ausgelegt.

Das Projekt ist ein Fork von [phparch/capacitor-zebra-print-bt](https://github.com/phparch/capacitor-zebra-print-bt), das auf [cleversolutions/zebraCapacitor](https://github.com/cleversolutions/zebraCapacitor) aufbaut.
