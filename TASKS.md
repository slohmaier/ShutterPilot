# TASKS - ShutterPilot

Stand: 2026-12-03. Gerüst, Oberfläche und Mock-Kamera stehen. Echte
Kamera-Anbindung über libgphoto2 ist offen.

## Offen

- libgphoto2-Spike: Cross-Build für arm64 (libgphoto2, libusb, libltdl,
  libexif, libjpeg), JNI-Wrapper, `libusb_wrap_sys_device` mit
  `LIBUSB_OPTION_WEAK_AUTHORITY`, USB-Berechtigung, Kernel-Treiber abmelden.
  Ziel: die App meldet „Canon PowerShot SX740 HS", danach Auslösen und
  Liveview. Zeitbudget ein Tag. Wenn das scheitert: Weg 2, gphoto2-Dienst auf
  einem Linux-Rechner, App als HTTP-Client.
- Prüfen, ob die SX740 HS im PTP-Modus über USB-OTG vom S25 überhaupt
  durchgereicht wird, bevor der volle Wrapper gebaut wird (kleiner USB-Test
  mit Geräteerkennung).
- Entscheiden, ob Auslösen über Hardware-Tasten, Bluetooth-Fernauslöser,
  Headset-Taste oder Sprachbefehl kommt — oder mehrere Wege parallel.
- Prüfen, ob ML Kit für Motiv-Erkennung on-device ausreicht oder ob eine
  schlankere Sensorlösung (Neigung, Helligkeit, Kontrast) genügt.
- Rückmeldekette festlegen: Sprachausgabe über TTS, Haptik, kurze Signaltöne.
  Prüfen, was parallel zu TalkBack nicht doppelt spricht.
- Testkonzept für Bedienung ohne Blick auf das Display (TalkBack-Durchläufe,
  200 Prozent Schriftgröße).
- Release-Keystore für `com.slohmaier.shutterpilot` anlegen, `keystore.properties`
  bleibt untracked.
- `PRIVACY_POLICY.md`, `RISK-ASSESSMENT.md`, `CRA-COMPLIANCE.md` anlegen, bevor
  ein Play-Release geplant wird.
- Marke: Namensrecherche ist erledigt, der Name ist in Klasse 9/42 frei.
  Anmeldung erst nach dem ersten Release entscheiden.

## Erledigt

- 2026-12-03: Vier Compose-Instrumentationstests auf entsperrtem S25 grün
  (Startzustand, Live-Region der Statuszeile, Verbinden, Auslösen). Zusätzlich
  auf dem Gerät von Hand geprüft: Start zeigt „Keine Kamera verbunden.",
  Verbinden zeigt „Kamera bereit: Mock SX740 HS" mit laufender Vorschau,
  Auslösen meldet „Foto aufgenommen: IMG_0001.JPG".
- 2026-12-03: Oberfläche mit Vorschau, Ersatzbild, Statuszeile als Live-Region,
  Auslöser und Verbindungsbutton; `CameraTransport` als Abstraktion,
  `MockCameraTransport` mit bewegten Testbildern (640x360 JPEG, 4 Bilder/s),
  `HomeViewModel` und fünf JVM-Unit-Tests. Ersatzbild als
  `drawable-nodpi/placeholder_camera.png` aus `Design/placeholder.svg`.
  androidx.test auf 1.3.0 und Espresso auf 3.7.0 gehoben, weil das S25
  Android 17 fährt.
- 2026-12-03: Android-Skelett angelegt und gebaut: Gradle Kotlin DSL,
  AGP 8.13.2, Gradle 8.13, Kotlin 2.0.21, Compose BOM 2024.12.01, `minSdk` 31,
  `compileSdk`/`targetSdk` 36, `applicationId` `com.slohmaier.shutterpilot`.
  `MainActivity` mit Compose-Startbildschirm, helles und dunkles Theme aus der
  Icon-Palette, Strings in Deutsch (Standard) und Englisch, `dataExtractionRules`
  statt Backup, adaptives Launcher-Icon samt Monochrome-Ebene.
  `./gradlew lint testDebugUnitTest assembleDebug` läuft durch; die Debug-APK ist
  auf der S25 installiert und startet ohne Absturz.
- 2026-12-03: App-Icon im einheitlichen Projektstil:
  `Design/app-icon.svg` (Kamera-Umriss mit Prismenhöcker, Objektiv als Ring,
  Blitzpunkt), `Design/ic_launcher_foreground.svg` für das adaptive Android-Icon,
  `Design/make-icons.sh`, `Marketing/app-icon-512.png`. Geprüft: kein
  Alphakanal, Objektiv bleibt bis 20 px als Ring mit Loch erkennbar.
- 2026-12-03: Gerüst mit `README.md`, `AGENTS.md`, `TASKS.md`, `.gitignore`
  angelegt.
- 2026-12-03: Namensprüfung LensPilot, ShutterPilot, CamFlow gegen TMview und
  Marktlage; ShutterPilot gewählt.
