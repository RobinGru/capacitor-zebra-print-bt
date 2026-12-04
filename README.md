# Zebra-Bluetooth-Druck für Capacitor

CPCL-Etiketten von einer Capacitor-App auf einen bereits gekoppelten Zebra-Drucker senden. Der Druck läuft **unter Android über klassisches Bluetooth**. Das Plugin startet keinen BLE-Scan und druckt weder unter iOS noch im Browser.

**Für Android brauchst du [Zebra Link-OS 2.17.5585 separat](#zebra-link-os-2175585-separat-bereitstellen).** Weder das Repository noch das npm-Paket enthalten Zebra-Herstellerbibliotheken.

## Kompatibilität

| | Capacitor 8.5.1 bis 8.x | Capacitor 9.x |
| --- | --- | --- |
| Node.js | 22.12 oder neuer | 24 oder neuer |
| JDK | 21 | 21 |
| Android-Gerät | Android 7.0 (API 24) oder neuer | Android 8.0 (API 26) oder neuer |
| Android-Compile-SDK der App | 36 bei Capacitor 8.5 | 37 |

Verwende den aktuellen Patchstand deiner Capacitor-Version. Capacitor 8.5.0 ist wegen eines [bekannten Sicherheitsproblems](https://github.com/advisories/GHSA-rvm3-566m-v7fv) ausgeschlossen.

## Installation

1. **Plugin aus diesem Repository packen.** Das gleichnamige Paket in der öffentlichen npm-Registry ist kein Ersatz für diesen Stand.

   ```bash
   git clone https://github.com/RobinGru/capacitor-zebra-print-bt.git
   cd capacitor-zebra-print-bt
   npm ci
   npm pack
   ```

2. **Das erzeugte Paket in deiner Capacitor-App installieren** und das vorhandene Android-Projekt synchronisieren:

   ```bash
   npm install /pfad/zur/capacitor-zebra-print-bt-1.0.0.tgz
   npx cap sync android
   ```

3. **Zebra-SDK einrichten**, bevor du die Android-App baust.

## Zebra Link-OS 2.17.5585 separat bereitstellen

Lade unter **Android** die Datei `zebra-linkos-mpsdk-android-v2-17-5585.zip` von [Zebras SDK-Downloadseite](https://www.zebra.com/gb/en/support-downloads/software/printer-software/link-os-multiplatform-sdk.html) herunter. Bewahre die ZIP außerhalb des Repositorys auf. Alternativ kannst du den entpackten Ordner `Link-OS_SDK/Android/v2.17.5585/lib` verwenden. Für den reinen JavaScript- oder TypeScript-Build ist das SDK nicht nötig.

Ergänze in **`android/app/build.gradle`** die folgenden Einstellungen **im vorhandenen `android { ... }`-Block**. Dadurch werden gleichnamige Lizenz- und Metadatendateien aus den SDK-JARs zusammengeführt.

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

Baue dann die App mit dem absoluten Pfad zum Android-ZIP oder zum entpackten `lib`-Ordner:

```bash
cd android
./gradlew :app:assembleDebug -PzebraLinkOsSdk="/pfad/zum/zebra-linkos-mpsdk-android-v2-17-5585.zip"
```

Für Android Studio kannst du `zebraLinkOsSdk=/absoluter/pfad/zum/sdk.zip` in deiner persönlichen `~/.gradle/gradle.properties` hinterlegen. Alternativ nutze die Umgebungsvariable `ZEBRA_LINK_OS_SDK`. Wenn beides gesetzt ist, hat die Gradle-Eigenschaft Vorrang. Prüfe vor der Weitergabe einer integrierten App die Lizenzbedingungen von Zebra.

## Erster Testdruck

Kopple den Drucker in den Android-Einstellungen. Ab Android 12 kann die App die Berechtigung **Geräte in der Nähe** anfordern. Das Plugin benötigt keinen Standortzugriff. Die separat bereitgestellte Zebra-Bibliothek benötigt beim Verbindungsaufbau auch die Bluetooth-Scan-Berechtigung, weil sie eine eventuell laufende Suche abbricht. Das Plugin selbst startet keinen Scan.

Ersetze im Beispiel die MAC-Adresse durch die deines Druckers:

```ts
import { CapacitorZebraPrinterBT as zebra } from 'capacitor-zebra-print-bt';

const { printers } = await zebra.discover();
const device = printers.find(({ address }) => address === '00:11:22:33:44:55');
if (!device) throw new Error('Drucker nicht gekoppelt.');

const { success } = await zebra.connect({ MACAddress: device.address });
if (!success) throw new Error('Verbindung fehlgeschlagen.');

try {
  const status = await zebra.printerStatus();
  if (!status.isReadyToPrint) throw new Error('Drucker ist nicht druckbereit.');
  await zebra.print({ cpcl: '! 0 200 200 210 1\r\nTEXT 4 0 20 30 Test\r\nFORM\r\nPRINT\r\n' });
} finally {
  await zebra.disconnect();
}
```

### API im Überblick

| Methode | Verhalten |
| --- | --- |
| `discover()` | Gibt bereits gekoppelte Geräte zurück, nicht nur Zebra-Drucker. |
| `connect({ MACAddress })` | Öffnet die Verbindung neu, auch bei derselben Adresse. Gibt `{ success: boolean }` zurück. Eine ungültige Adresse oder verweigerte Berechtigung führt zu einem Fehler. |
| `isConnected()` | Meldet, ob aktuell eine Druckerverbindung besteht. |
| `printerStatus()` | Liefert Statusfelder bei bestehender Verbindung, sonst `{ connected: false }`. Scheitert die Abfrage, meldet sie einen Fehler. |
| `print({ cpcl })` | Überträgt nicht leere CPCL-Daten als UTF-8. Die Übertragung ist keine Bestätigung, dass der Drucker das Etikett ausgegeben hat. |
| `disconnect()` | Schließt die aktuelle Verbindung. |
| `echo({ value })` | Gibt den Wert für einen einfachen Integrationstest zurück. |

Unter iOS und im Browser melden `discover`, `connect` und `print`, dass Bluetooth-Druck nicht verfügbar ist. Die Statusmethoden melden keine Verbindung.

### Wenn etwas nicht funktioniert

- **Gradle meldet ein fehlendes SDK, fehlende JARs oder eine falsche Version:** Prüfe den lokalen Pfad und ob du das Android-Paket **2.17.5585** verwendest.
- **Der Drucker erscheint nicht:** Prüfe die Kopplung in Android und die Berechtigung „Geräte in der Nähe“. `discover()` zeigt gekoppelte Geräte an und sucht nicht nach neuen.
- **Statusabfrage oder Übertragung scheitert:** Das Plugin verwirft die Verbindung. Verbinde den Drucker neu. Prüfe vor dem Wiederholen eines Drucks, ob das Etikett bereits ausgegeben wurde. Das Plugin wiederholt Druckaufträge nicht automatisch.

## Entwicklung

```bash
npm ci
npm test
ZEBRA_LINK_OS_SDK="/pfad/zum/zebra-linkos-mpsdk-android-v2-17-5585.zip" npm run verify:android
```

Der eigenständige Android-Build verwendet Capacitor 8.6.3, Gradle 8.14.3 und Android Gradle Plugin 8.13.0. In einer App gilt die Android-Buildkonfiguration der App.

Die [Android-Beispiel-App](example/README.md) zeigt den vollständigen Ablauf. Ein echter Drucktest braucht ein Android-Gerät und einen gekoppelten Zebra-Drucker. Die iOS-Registrierung lässt sich auf einem Mac mit Xcode und CocoaPods per `npm run verify:ios` bauen; sie bietet keinen Bluetooth-Druck. Für Capacitor 8.5 ist CocoaPods vorgesehen, das Swift-Package-Manifest ist auf Capacitor 9 ausgelegt.

## Änderungen aus dem Original übernehmen

Dieser Fork basiert auf [phparch/capacitor-zebra-print-bt](https://github.com/phparch/capacitor-zebra-print-bt), das wiederum auf [cleversolutions/zebraCapacitor](https://github.com/cleversolutions/zebraCapacitor) aufbaut.

**Nicht „Sync fork“ ausführen.** Das Original enthält noch die alte Zebra-JAR. Ein Merge der Original-Historie kann diese Datei in der Historie wieder erreichbar machen, selbst wenn sie im aktuellen Dateibaum nicht auftaucht. Ein erzwungener Abgleich kann außerdem Änderungen dieses Forks überschreiben. Übernimm stattdessen nur geprüfte Codeänderungen einzeln, ohne Herstellerdateien und ohne die Original-Historie zu mergen.

Falls dein lokaler Klon noch von vor der Historienbereinigung stammt, klone das Repository neu, bevor du Änderungen pushst.
