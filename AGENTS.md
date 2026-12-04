# AGENTS.md - ShutterPilot

Projektspezifische Regeln. Ergänzt die globalen Regeln des Arbeitsplatzes;
alles, was nur dieses Projekt betrifft, steht hier.

## Projekt

ShutterPilot ist eine Android-App zur barrierefreien Kamerasteuerung für blinde
und sehbehinderte Fotografen. Barrierefreiheit ist das Produkt, nicht eine
Eigenschaft davon.

- Sprache: Kotlin, Jetpack Compose, Gradle Kotlin DSL.
- Paket: `com.slohmaier.shutterpilot`. `minSdk` 31, `compileSdk`/`targetSdk` 36.
  Build-JDK 17, AGP 8.13.2, Gradle 8.13, Kotlin 2.0.21, Compose BOM 2024.12.01.
  Kein `targetSdk` 37, weil für den Build kein SDK-Platform 37 zur Verfügung
  steht.
- Kein Netzwerk im Grundbetrieb: Fotos bleiben auf dem Gerät. ML Kit läuft
  on-device; wenn eine Funktion doch Daten überträgt, muss sie abschaltbar sein
  und in `PRIVACY_POLICY.md` stehen.

## Barrierefreiheit (verbindlich)

- Jede Aktion mit TalkBack erreichbar und angesagt. Kein Zustand, der nur
  visuell existiert.
- Farbe nie als einziger Informationsträger, Kontrast geprüft, Schriftgrößen
  skalierbar.
- Fokusreihenfolge logisch, Fokus springt nicht unerwartet.
- Rückmeldung doppelt führen: Sprachausgabe plus Haptik, damit die App auch mit
  abgeschaltetem Ton oder im lauten Umfeld bedienbar bleibt.
- Jede Lieferung ohne Blick auf das Display prüfen: Bedienung nur mit Tastatur
  oder TalkBack, Kontrolle bei 200 Prozent Schriftgröße.

## Lokalisierung

- Standardsprache Deutsch, technische Begriffe Englisch.
- Keine Benutzertexte im Code, alles über `strings.xml` beziehungsweise
  Ressourcen-Kataloge, Deutsch und Englisch parallel pflegen.

## Build und Prüfung

```sh
export JAVA_HOME=/opt/homebrew/opt/openjdk@17
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
printf 'sdk.dir=%s\n' "$ANDROID_HOME" > local.properties   # untracked
./gradlew lint testDebugUnitTest assembleDebug
```

Der Build lief am 2026-12-03 fehlerfrei durch (lint, Unit-Tests, `assembleDebug`),
die Debug-APK ist auf der S25 installiert und startet. Lint läuft mit
`abortOnError`, aber ohne `warningsAsErrors`: die Versionshinweise
(`GradleDependency`, `NewerVersionAvailable`) bleiben Warnungen, alles andere
soll sauber sein.

Instrumentationstests (`./gradlew connectedDebugAndroidTest`) brauchen ein
**entsperrtes** Gerät. Bei gesperrtem Bildschirm startet die Activity, wird aber
nicht sichtbar, und die Tests scheitern mit „No compose hierarchies found in the
app". Das ist kein App-Fehler, sondern die Compose-Testregel findet keine
Semantik-Wurzel. Die Unit-Tests (`testDebugUnitTest`) laufen unabhängig davon.

Am 2026-12-03 liefen alle vier Instrumentationstests auf entsperrtem S25 durch
(Startzustand, Live-Region, Verbinden, Auslösen). Zwei Eigenheiten dabei:

- `connectedDebugAndroidTest` deinstalliert App und Test-APK nach dem Lauf.
  Wer danach von Hand prüfen will, installiert `app-debug.apk` erneut.
- Der Auslöser ist im getrennten Zustand korrekt deaktiviert: im
  uiautomator-Dump trägt der Button-Knoten `clickable="true" enabled="false"`,
  TalkBack sagt also „deaktiviert". Der innere TextView meldet `enabled="true"`,
  das ist ohne Bedeutung.

`local.properties` und Keystores bleiben untracked. Ein Release-Keystore für
`com.slohmaier.shutterpilot` existiert noch nicht.

## Gerät

Referenzgerät ist ein Samsung Galaxy S25. Die Kamera dieses Geräts ist der
Maßstab, zusätzlich auf einem Gerät mit älterer Kamera-HAL gegenprüfen. Die
Oberfläche muss ohne Blick auf das Display bedienbar bleiben; das Gerät dient
nur als Testträger.

## Öffentliches Repository

Dieses Repository ist öffentlich. Commits dürfen keine privaten Angaben
enthalten: keine Server- und Heimserveradressen, keine Pfade aus dem eigenen
Dateisystem, keine Geräte-UDIDs, keine Zugangsdaten, keine Namen nicht
veröffentlichter Projekte. Die Commit-Adresse ist die einzige persönliche
Angabe, die bewusst drinbleibt.

## Doku-Pflicht

`README.md`, `AGENTS.md` und `TASKS.md` bleiben im Gleichstand mit dem Code.
Kein Wechsel ohne passende Doku-Anpassung.

## Icons

`minSdk` 31, deshalb keine Legacy-Mipmaps und kein rundes Icon: alles läuft über
`res/mipmap-anydpi/ic_launcher.xml` (adaptiv, mit `<monochrome>` für die
Theme-Icons ab Android 13). `Design/make-icons.sh` rendert nur die Store-Grafik
und die Foreground-PNGs in `drawable-<density>`. Die App-Icon-Vorlagen sind
`Design/app-icon.svg` (mit Rahmen, für Store und Marketing) und
`Design/ic_launcher_foreground.svg` (Motiv ohne Rahmen, innerhalb der sicheren
Zone). Beide werden aus derselben Geometrie gepflegt — wer eine ändert, ändert
die andere mit.
