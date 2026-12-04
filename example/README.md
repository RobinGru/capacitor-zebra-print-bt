# Android-Beispiel: Zebra-Drucker

Die Beispiel-App nutzt Capacitor 8.6.3; das Plugin unterstützt auch gepatchte 8.5-Versionen. Vom Repository-Stamm aus:

```bash
npm ci
cd example
npm ci
npm run build
npx cap add android
npm run android:sync
npx cap open android
```

`cap add android` ist nur beim ersten Aufsetzen nötig. Der erzeugte native App-Ordner wird nicht eingecheckt.

Vor dem Android-Build [Link-OS 2.17.5585 separat bereitstellen](../README.md#zebra-link-os-2175585-separat-bereitstellen) und die dort gezeigten Verpackungseinstellungen ergänzen. Das SDK und die generierten Dateien des Android-App-Moduls bleiben lokal.

Kopple den Drucker in den Android-Einstellungen. Installiere die App auf einem Android-Gerät, liste die gekoppelten Geräte, verbinde den Drucker und prüfe seinen Status. Sende danach einen kurzen CPCL-Testdruck und trenne die Verbindung. Im Browser lässt sich die Oberfläche ansehen, aber nicht drucken.

Die Beispiel-App setzt für die Capacitor-CLI vorübergehend `tar` 8.1.2 ein, weil der Standardbereich der CLI noch eine Version mit bekannten Sicherheitslücken auflöst. Den Override entfernen, sobald eine getestete CLI-Version die korrigierte Abhängigkeit selbst verwendet.
