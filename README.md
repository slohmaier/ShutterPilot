# ShutterPilot

Barrierefreie Kamerasteuerung für Android. Auslösen, Bildkontrolle und
Rückmeldung ohne Blick auf den Sucher — gebaut für blinde und sehbehinderte
Fotografen, nutzbar mit TalkBack und ohne Touch.

Status: Konzept. Das Gradle-Skelett steht, die Oberfläche läuft gegen eine
Mock-Kamera. Die echte Anbindung (libgphoto2 über USB) fehlt noch.

Repository: https://github.com/slohmaier/ShutterPilot

## Ziel

Konventionelle Kamera-Apps setzen voraus, dass man das Bild sieht, den Auslöser
trifft und die Wasserwaage im Blick hat. ShutterPilot dreht das um: der Zustand
der Kamera wird gesprochen, das Auslösen geht ohne Zielen auf dem Display, und
die Bildkontrolle liefert dieselbe Information, die anderen das Sucherbild gibt.

## Geplanter Umfang

- Auslösen ohne Touch: Hardware-Tasten, Bluetooth-Fernauslöser, kabelgebundenes
  Headset, optional Sprachbefehl.
- Akustische Bildkontrolle: Neigung und Horizont über die Sensoren,
  Helligkeits- und Schärfewarnung, Motiv-Erkennung (ML Kit) mit gesprochener
  Führung („links", „höher", „näher").
- Aufnahmemodi: Einzelbild, Serie, Selbstauslöser, Video mit laufender
  Zeitansage.
- Nachkontrolle: gesprochene EXIF-Daten, Löschen, Teilen.
- Vollständig TalkBack-kompatibel, jeder Zustand angesagt, Haptik als zweiter
  Kanal, Bedienung ohne Mausäquivalent (Fokusreihenfolge, keine rein visuellen
  oder farbcodierten Informationen).
- Deutsch und Englisch, hell und dunkel.

Der Umfang oben ist der aktuelle Stand der Planung und wird beim Bauen
nachgezogen.

## Stand der Oberfläche

Die erste Fassung zeigt Status, Vorschaubereich, Auslöser und Verbindungsbutton.
Der Vorschaubereich zeigt bei laufender Verbindung das Liveview-Bild, sonst ein
Ersatzbild aus der Icon-Sprache. Angeschlossen ist noch eine Mock-Kamera, damit
Ansagen, Fokusreihenfolge und Auslöseverhalten ohne Kamera prüfbar sind. Die
Anbindung steckt hinter `CameraTransport`; die echte Implementierung wird
getauscht, die Oberfläche bleibt.

## Technik

- Kotlin, Jetpack Compose, Gradle Kotlin DSL.
- CameraX für Aufnahme, ML Kit für Motiv-Erkennung, SensorManager für Neigung.
- Paket `com.slohmaier.shutterpilot`, `minSdk 31`, `targetSdk 36`.
  compileSdk 36, weil auf dem Build-Rechner kein SDK-Platform 37 installiert ist.

## Repository

- `AGENTS.md` — Projektregeln und Buildhinweise für Agenten.
- `TASKS.md` — offene und laufende Aufgaben.
- `Design/` — Icon als SVG (`app-icon.svg` mit Rahmen, `ic_launcher_foreground.svg`
  für das adaptive Android-Icon) und `make-icons.sh` zum Rendern.
- `Marketing/` — gerenderte Store-Grafiken, aktuell `app-icon-512.png`.
- `app/` — Android-Modul: Compose-Oberfläche, Ressourcen, Manifest.

## Lizenz

MIT, siehe `LICENSE`.
