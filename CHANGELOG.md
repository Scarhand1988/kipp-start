# Änderungsverlauf

## 0.50 – Aufbau wie der Pixel-Launcher

- **Raster 5 × 6 und 5 Symbole im Dock** (vorher 4 × 6 und 4). Abstände, Größen und Ränder sind an Bildschirmfotos vom Pixel 10 gemessen. Dock und Spalten stehen genau übereinander.
- **Runde Symbole mit Namen darunter.** Alte, nicht anpassbare Symbole stehen auf einem weißen Kreis.
- **Suchleiste unter dem Dock** statt „Suche“ darüber: Antippen öffnet die Google-Suche (ohne Google-App die eigene App-Übersicht), rechts Sprachsuche und, falls installiert, Google Lens.
- **„Auf einen Blick“:** Datum oben auf der ersten Seite, Antippen öffnet den Kalender. Nur wenn die oberste Reihe dort frei ist; abschaltbar.
- **Ordner:** dunkler Kreis mit runden Mini-Symbolen (3 im Dreieck, 4 im Quadrat). Geöffnet liegt die Karte über dem Symbol, der Name steht unten. Unbenannte Ordner haben keinen Text mehr.
- **App-Übersicht:** dunkles Blatt mit Suchfeld, oben eine Reihe oft gestarteter Apps, darunter „Alle Apps“ in 5 Spalten. Gezählt werden nur Starts aus Kipp-Start. Die Zählung bleibt auf dem Handy und kommt nicht in die Sicherung.
- **Blättern** folgt jetzt von Anfang an dem Finger. „Blättern mit Absatz“ gibt es weiter als Schalter.
- **Neue Grundeinstellungen** (Namen an, Absatz aus) gelten nur, wenn du den jeweiligen Schalter nie selbst umgelegt hast.
- **Nichts geht verloren:** Seiten, Ordner, Widgets und Dock bleiben, wo sie sind; rechts kommt eine freie Spalte dazu, im Dock ein freier Platz.
- **Sicherung:** Dateien aus älteren Versionen lassen sich weiter einlesen. Neue Dateien lehnen ältere App-Versionen ab, weil dort die fünfte Spalte fehlt.
- Neue automatische Prüfungen (`checks/PixelLayoutCheck`).
- **Widgets:** ohne zusätzlichen Rand, also gleich groß wie im Pixel-Launcher. Im Menü eines Widgets (lange drücken) öffnet „Einrichten“ dessen eigene Einstellungen, bei der Google-Uhr zum Beispiel „Transparent“.
- **Unschärfe endet früher:** Hältst du das Handy länger schräg, wird nach etwa drei Sekunden zügig wieder alles scharf (Regler „Wieder scharf nach“ unter Kippen, 1 bis 10 Sekunden). Berührst du den Startbildschirm, wird er sofort scharf.

## 0.49 – Bild bleibt auf dem Nullpunkt

- **Wie im Video:** Beim seitlichen Kippen bleiben Bild, Symbole, Widgets, Dock und Einstellungsblatt zusammen im Raum stehen, das Handy kippt davor weg. An der weggekippten Kante bleibt alles an seinem Platz, die nahe Seite rutscht hinter den Rand. Bisher klebte alles am Display und wurde nur unscharf.
- **Regler „Bild bleibt auf dem Nullpunkt“** unter Kippen: von „aus“ (klebt am Display) bis 100 % (wie im Video gemessen). Voreingestellt sind 50 %, weil es auf dem Pixel 10 in der Hand bei 100 % langgezogen wirkte.
- Vor und zurück wird nichts verzogen, dort kommen wie bisher nur Unschärfe und Abdunklung.
- **Der Nullpunkt bleibt länger fest:** Bisher galt eine schräge Haltung schon nach knapp zwei Sekunden als neue Ruhestellung. Jetzt später, siehe Regler „Wieder scharf nach“ in 0.50.
- Beim sehr starken Kippen (60 bis 80°) springt das Bild nicht mehr auf „gerade“ zurück.
- Nachgemessen: Display im Video entzerrt, Lage der Symbole gerade und gekippt verglichen. Die Rechnung (`Plane3d`) trifft sie auf 3 % genau.
- Tippen trifft auch gekippt das Symbol unter dem Finger. Wirkt nur mit Kipp-Start als Startbildschirm.
- Neue automatische Prüfungen (`checks/PlaneCheck`, dazu in `MotionCheck`).

## 0.48 – Updates direkt in der App

- **Automatische Update-Suche** wie bei Sunrise Clock: Beim Öffnen der App oder des Startbildschirms sieht Kipp-Start höchstens alle 12 Stunden bei GitHub nach. Gibt es eine neue Version, erscheint „Update verfügbar“. „Jetzt installieren“ lädt sie, danach fragt Android einmal nach.
- **„Später“** gibt für diese Version drei Tage Ruhe.
- In der App unter Kippen ganz unten: Schalter „Automatisch nach Updates suchen“ und „Nach Updates suchen“.
- Beim ersten Update verlangt Android einmalig „Aus dieser Quelle zulassen“.
- **Neu dafür: Internetzugriff.** Bisher hatte die App keinen. Verschlüsselte Verbindungen sind auf GitHub beschränkt (`network_security.xml`), unverschlüsselte gesperrt. Fotos, Bildschirmfotos und Einstellungen werden nicht gesendet.
- Android nimmt nur Updates mit demselben Signierschlüssel an.
- Neue automatische Prüfungen (`checks/UpdateCheck`).

## 0.47 – Effekt aktivieren mit einem Knopf

- **Neuer Knopf „Effekt aktivieren“** ganz oben im Einstellungsblatt der App. Er führt durch alles, was fehlt: Foto wählen (falls noch keins da ist), Kipp-Start als Startbildschirm bestätigen, Hintergrund festlegen. Die Android-Fenster öffnen sich direkt nacheinander.
- **Startbildschirm ohne Suche:** Android fragt jetzt direkt, ob Kipp-Start der Startbildschirm sein soll. Nur wenn Android diese Frage nicht mehr zeigt (nach mehrmaligem Ablehnen), öffnet sich die Auswahl in den Einstellungen.
- **Anzeige über dem Knopf:** „Effekt ist aktiv“ oder „Es fehlt noch: …“. Ersetzt den Hinweis „Noch nicht als Hintergrund aktiv“ aus 0.46.
- Der Knopf schaltet auch die Schalter ein, ohne die der Effekt nicht zu sehen wäre (Kipp-Effekt, Symbole kippen mit, 3D-Effekt, Startbildschirm v2, Unschärfe größer als „aus“).
- Wird ein Fenster abgebrochen, fragt die App nicht weiter. Ein neuer Tipp auf den Knopf macht beim fehlenden Schritt weiter.
- Der Effekt selbst ist unverändert.
- Neue automatische Prüfungen für Reihenfolge und Anzeige (`checks/ActivationCheck`).

## 0.46 – Einrichten ohne Stolperfallen

- **Hinweis „Noch nicht als Hintergrund aktiv“:** Ist ein Foto gewählt, aber der Kipp-Hintergrund nicht als Hintergrund gesetzt (zum Beispiel weil das Foto als normales Standbild eingestellt wurde), steht im Reiter Kippen ganz oben „Noch nicht als Hintergrund aktiv – jetzt festlegen ›“.
- **Speichern führt zum Ziel:** Ohne Foto springt „Speichern“ in den Reiter Foto. Ist der Kipp-Hintergrund nicht aktiv, öffnet „Speichern“ gleich das Android-Fenster zum Festlegen. Nur wenn alles passt, schließt sich das Fenster wie bisher.
- **Reiter Foto:** Mit gewähltem Foto heißt der große Knopf „Speichern und als Hintergrund festlegen“ (oder „Speichern“, wenn schon aktiv). Ein anderes Foto gibt es über die neue Zeile „Anderes Foto wählen“.
- **Leere Vorschau:** Ohne Foto zeigt die Live-Vorschau „Noch kein Foto – Reiter „Foto““ statt einer leeren Fläche.
- **Behoben:** Wurde „Kipp-Effekt an“ erst im Einstellungsfenster eingeschaltet, blieb die Live-Vorschau bis zum nächsten Öffnen stehen. Der Sensor startet und stoppt jetzt sofort mit dem Schalter.
- Gefunden beim Einrichten auf dem Pixel 10 (Android 17): Sensor und Live-Vorschau liefen, nur war das Foto als normales Standbild statt als Kipp-Hintergrund gesetzt.

## 0.45 – Kipp-Effekt auch auf dem Pixel-Launcher

- **Neu:** Der Effekt aus dem Video funktioniert jetzt auch auf einem anderen Startbildschirm, zum Beispiel auf dem Pixel-Launcher. Die weggekippte Seite bleibt scharf, die andere wird unscharf, dunkler und farblos. Das gilt für Symbole, Widgets und Hintergrund zusammen.
- **Wie es geht:** Android lässt keine App in das Fenster einer anderen zeichnen. Deshalb läuft der Effekt über eine Bedienungshilfe („Kipp-Effekt auf dem Pixel-Launcher“). Liegt das Handy gerade und ist der Startbildschirm vorne, macht sie ab und zu ein Bildschirmfoto. Das Foto bleibt nur im Speicher. Beim Kippen legt sie es als nicht berührbares Fenster darüber und zeichnet darauf denselben Verlauf wie Kipp-Start. Tipper und Wischen gehen normal zum Launcher durch.
- **Einschalten:** In der App „Kipp-Hintergrund“ unter Kippen auf „Kipp-Effekt auch auf dem Pixel-Launcher ›“ tippen. In den Bedienungshilfen dann unter „Installierte Apps“ den Eintrag einschalten. Ist der Schalter gesperrt (Android sperrt ihn bei Apps außerhalb des Play Store), vorher in der App-Info von Kipp-Hintergrund über ⋮ „Eingeschränkte Einstellungen zulassen“ tippen. Der Kipp-Hintergrund muss als Hintergrund aktiv sein, denn von ihm kommen die Kippwerte.
- **Grenzen:**
  - Während des Kippens ist der Startbildschirm ein Standbild. Die Uhr im Widget springt zum Beispiel erst danach weiter.
  - Beim Berühren des Bildschirms, beim Seitenwechsel, beim Öffnen der Benachrichtigungen oder einer App verschwindet das Fenster. Dafür meldet ein unsichtbares 1-Pixel-Fenster jedes Aufsetzen des Fingers. Erst wenn das Handy wieder gerade liegt, entsteht ein neues Foto.
  - Übersicht und App-Liste laufen beim Pixel-Launcher im selben Paket wie der Startbildschirm. Deshalb gilt der Effekt nur, wenn der Kipp-Hintergrund sichtbar und nicht weggezoomt ist.
  - Etwas Akku: Bildschirmfotos gibt es nur mit dem Startbildschirm vorne, kurz nach einer Änderung alle 0,7 s und sonst alle 5 s. Welche App vorne ist, prüft die Bedienungshilfe alle 0,3 s, bei Bildschirm aus oder ohne Kipp-Hintergrund nur alle 2 s.
- **Datenschutz:** Wie jede Bedienungshilfe mit Fensterzugriff bekommt sie von Android Ereignisse anderer Apps. Der Code verwendet davon nur den Paketnamen der App im Vordergrund und die Tatsache, dass getippt oder gescrollt wurde. Die Bildschirmfotos zeigen den Startbildschirm. Sie bleiben nur im Speicher und werden weder gespeichert noch gesendet, und die App hat weiterhin keinen Internetzugriff.
- Mit Kipp-Start als Startbildschirm ist der Umweg nicht nötig und tut nichts. Dort zeichnet Kipp-Start den Effekt live.
- 30 neue automatische Prüfungen (`checks/PixelModeCheck`): wann fotografiert wird, wann das Fenster erscheint und welche App als Startbildschirm zählt.

Prüfablauf auf dem Pixel 7 mit Pixel-Launcher: die Bedienungshilfe einschalten, gerade halten und dann nach links und rechts kippen. Die weggekippte Seite muss scharf bleiben. Beim Kippen tippen (das Fenster verschwindet, die App öffnet sich), die Seite wechseln, die Benachrichtigungen herunterziehen und sperren.

## 0.44 – Kipp-Verlauf, Vorschau und Messwerte

- Tap auf „Vorschau“ zeigt den Startbildschirm zum freien Kippen. Die Zurück-Taste oder „Zurück zu den Einstellungen“ öffnet das Einstellungsfenster wieder.
- Die Menü-Unschärfe folgt dem Zustand des Launchers. Beim Sperren oder Verlassen des Startbildschirms wird sie zurückgesetzt. Mit Kipp-Start als Standard-Launcher pausieren die Sensoren außerhalb seines sichtbaren Startbildschirms.
- Die Abdunklung folgt beim Startbildschirm v2 gemeinsam mit der Unschärfe der Kipprichtung. Diagonale Verläufe berücksichtigen das Displayformat. Die Uhr bleibt an der scharfen Seite etwas besser lesbar.
- Die lokale Suche über dem Dock hat eine größere Tippfläche bei einer flacheren sichtbaren Form.
- Die Messanzeige trennt verspätete Frames von fehlenden Messberichten. Beim Hintergrund zeigt sie gezeichnete Bilder und das Alter des letzten Sensorwerts.

Prüfablauf auf dem Pixel 7: Startbildschirm gerade sowie leicht und stark nach links und rechts kippen. Bei offener Menü-Unschärfe sperren und wieder entsperren. Anschließend in die Vorschau wechseln, kippen und über beide Zurück-Wege schließen. Für die Bildzeiten Launcher und Hintergrund während einer gleichmäßigen Bewegung im System-Trace prüfen.

## 0.43 – Nachbesserungen nach unabhängiger Prüfung

0.38 bis 0.42 von einem zweiten Prüfer durchgesehen, der den Bau nicht mitverfolgt hat. Kein Absturz gefunden; diese Punkte sind behoben:

- **Unschärfe blieb hängen:** Wurde das Einstellungs-Fenster geschlossen (z. B. Home-Taste), während der Finger noch auf „Vorschau“ lag, blieben Startbildschirm und Hintergrund unscharf und das Fenster fing unsichtbar Berührungen ab. Jetzt nicht mehr; während der Vorschau sind „Abbrechen“ und „Fertig“ auch nicht antippbar.
- **Bildschirm aus oder App gewechselt:** Das Fenster schließt sofort, Startbildschirm und Hintergrund sind danach wieder scharf.
- **Hintergrund blieb unscharf,** wenn der Befehl an den Hintergrund in einem ungünstigen Moment nicht ankam – er wird jetzt erneut gesendet.
- **Blätter-Stil Tiefe** wie vorgesehen: nur die hintere Seite tritt zurück, die vordere gleitet unverändert.
- **Leuchten beim Kippen** zeichnet die Symbole nur noch in Zehntelstufen neu – weniger Last beim Kippen.
- Änderungsverlauf an den Code angeglichen (Voraussetzungen des Leuchtens, Hinweis zur Hintergrund-Unschärfe, Zahl der Prüfungen in 0.38).
- 4 neue automatische Prüfungen.

## 0.42 – Übergangseffekte mit Untermenü

Im Einstellungs-Fenster unter „Übergangseffekte ›“:

- **Übergang beim Blättern** (an/aus): Aus schieben sich die Seiten ohne Effekt.
- **Blätter-Stil** (Auswahl):
  - **Unschärfe** – wie bisher: die neue Seite blendet unscharf ein und wird in der Mitte klar.
  - **Tiefe** – die Seiten liegen hintereinander: die linke gleitet zur Seite, die rechte liegt dahinter und tritt aus 85 % Größe nach vorn (rückwärts umgekehrt).
  - **Würfel** – die Seiten drehen sich wie die Flächen eines Würfels.
- **Blättern mit Absatz** wie bisher.
- **Übergang beim Öffnen von Apps** (an): Die App wächst aus ihrem Symbol; zurück auf dem Startbildschirm setzt er sich in 0,32 s von 106 % weich auf seinen Platz. Aus: der normale Übergang des Systems.
- „Abbrechen“ setzt auch den Blätter-Stil zurück.
- 10 neue automatische Prüfungen.

## 0.41 – Flüssige Ordner und Leuchteffekt

Beide sind wie im Video zunächst aus und lassen sich im Einstellungs-Fenster einschalten.

- **Flüssige Ordner:** Der Ordner wächst beim Antippen weich aus seinem Symbol heraus und federt leicht nach (0,42 s). Beim Schließen schrumpft er zurück ins Symbol. Aus: wie bisher kurz einblenden.
- **Leuchteffekt** (Hauptschalter) mit zwei Teilen, einzeln schaltbar unter „Weitere Einstellungen“:
  - **Leuchten beim Kippen:** warmer Lichtschein hinter den scharfen Symbolen; je schärfer und je stärker gekippt, desto heller. Braucht „Startbildschirm v2“ und den Tiefen-Effekt (Alle Einstellungen → Kippen, standardmäßig an).
  - **Leuchten beim Antippen:** das Symbol leuchtet kurz auf (0,45 s).
- 10 neue automatische Prüfungen.

## 0.40 – Einstellungs-Fenster wie im Video

Das Fenster (Zusammenziehen oder lange auf eine leere Stelle drücken) ist nach dem Video neu aufgebaut, auf Deutsch und im Grafit-Kupfer-Look.

- **Öffnen:** gleitet in 0,3 s von unten hoch; Startbildschirm und Hintergrundbild dahinter werden im selben Maß unscharf und beim Schließen wieder scharf.
- **Oben:** „Abbrechen“ (setzt alles zurück, was seit dem Öffnen umgelegt wurde) und „Fertig“. Auf der Karte ein X zum Schließen.
- **Einträge in der Reihenfolge des Videos:** Startbildschirm v2 · Übergangseffekte › · Startseite festlegen › · Beschriftung (Auswahl An/Aus) · Flüssige Ordner · Leuchteffekt · Kippen · Vorschau · Alle Symbole neu erzeugen · Weitere Einstellungen ›.
- **Startbildschirm v2** (an): neue Darstellung beim Kippen – eine Seite scharf, die andere weich, mit Schatten. Aus: Symbole und Widgets verschwimmen gleichmäßig wie vor 0.30.
- **Vorschau:** gedrückt halten – das Fenster verschwindet, der Startbildschirm ist scharf zu sehen; loslassen holt es zurück.
- **Übergangseffekte ›:** Unschärfe beim Blättern, Blättern mit Absatz.
- **Weitere Einstellungen ›:** Leuchten beim Kippen, Leuchten beim Antippen, Glanzrand sowie alle bisherigen Aktionen (Alle Einstellungen, Jetzige Haltung als gerade, Widget hinzufügen, Sichern und Wiederherstellen, Anderen Startbildschirm wählen).
- Hinweis: Das Hintergrundbild verschwimmt nur, wenn der Kipp-Start-Hintergrund aktiv und der Kipp-Effekt eingeschaltet ist (Schnellkachel oder „Kipp-Effekt an“).
- Ist „Startbildschirm v2“ aus, wirken auch der Tiefen-Effekt und die schwebenden Symbole aus „Alle Einstellungen“ nicht.

## 0.39 – Aufbau wie im Video

Abstände und Größen aus den geraden Standbildern nachgemessen (Bildschirmbreite als Maßstab).

- **Uhr oben links:** Einmalig legt Kipp-Start die Uhr oben links auf die Startseite, wenn dort 2 × 2 Zellen frei sind. Wer sie entfernt, bekommt sie nicht wieder hingelegt.
- **Wetter daneben:** Das Wetter-Widget kommt wie bisher von einer anderen App (z. B. Google) über „Widget hinzufügen“; Kipp-Start selbst bleibt ohne Internet.
- **Größere Symbole:** 64 dp statt 58 dp (im Video etwa 16 % der Bildschirmbreite).
- **Mehr Abstand oben:** Die erste Reihe beginnt tiefer, wie im Video.
- **Ohne Beschriftung und ohne Glanzrand** als Grundeinstellung, wie im Video. Wer beides vorher selbst eingeschaltet hatte, behält es; sonst ist es jetzt aus. Beides lässt sich weiter einschalten.
- **Uhr-Ecken** etwas weniger rund (ein Fünftel der Seitenlänge).
- Dock unverändert: vier Symbole ohne Leiste, darüber „Suche“.

## 0.38 – Eigenes Uhr-Widget wie im Video

Erster Schritt zum Nachbau des Startbildschirms aus dem Video.

- **Neues Uhr-Widget:** helles, abgerundetes Quadrat mit feinem Strichkranz am Rand (ein Strich pro Minute, jeder fünfte etwas länger) und großer, schmaler, schwarzer Uhrzeit. Selbst gezeichnet, keine fremden Grafiken; die Schrift ist die schmale Android-Systemschrift.
- **Hinzufügen:** Startbildschirm-Einstellungen → „Widget hinzufügen“ → ganz oben „Kipp-Start – Uhr (2×2)“. Kommt auf den ersten freien Platz; „Rückgängig“ nimmt es wieder weg.
- **Wie jedes Widget:** lange drücken zum Verschieben, „Größe ändern“ (mindestens 2×2) und „Entfernen“. Beim Kippen verschwimmt und verblasst es mit den Symbolen.
- **Antippen** öffnet die Uhr-App.
- **Sparsam:** Die Uhr läuft nur, solange der Startbildschirm sichtbar ist, und zeichnet einmal pro Minute neu.
- Stunde ohne führende Null („9:05“), richtet sich nach der 12-/24-Stunden-Einstellung des Handys.
- Wird mit „Sichern und Wiederherstellen“ mitgesichert.
- Nicht übernommen: zwei kleine Punkte oben im Standbild – ob das Zierde oder eine Sekundenanzeige ist, ist nicht zu erkennen.
- 13 neue automatische Prüfungen (Uhrzeit, Minutentakt, Lage der Striche).

## 0.37 – Bild und Symbole verschwimmen gemeinsam, wie im Video

Neun Standbilder aus dem Video verglichen: Hintergrund, Uhr, Icons und Einstellungsblatt verschwimmen wie eine Fläche; scharf bleibt die Kante, die von dir weg kippt. Nichts verschiebt sich.

- **Fehler behoben:** Beim Kippen nach links oder rechts wurde das Bild auf der einen Seite unscharf, die Symbole auf der anderen. Jetzt gilt für beide dieselbe Richtung (nach oben und unten war es schon richtig).
- **Gleicher Verlauf:** Die scharfe Seite des Bildes ist genauso breit wie die der Symbole – leicht gekippt etwa die halbe Seite, stark gekippt nur die äußere Spalte. Die weggekippte Seite des Bildes bleibt jetzt ganz scharf (vorher 30 % weich).
- **Einstellungsblatt:** Ist es offen, verschwimmt es beim Kippen mit.
- **„3D-Effekt umkehren“** dreht jetzt Bild und Symbole zusammen.
- **Unschärfe bleibt:** Die Symbole folgen jetzt derselben Richtung wie das Bild.
- Das Bild bleibt auf seinem Platz (Schalter „Bild bewegt sich mit“ und „3D: Parallax“ aus).

## 0.36 – Unschärfe wieder sichtbar

- Fehler aus 0.35: Das scharf davorgelegte Motiv hat die Unschärfe beim Kippen verdeckt.
- Der wandernde Unschärfe-Verlauf gilt wieder, auch mit „Motiv hervorheben“.
- Das Motiv wird beim Kippen leicht mit weich; mit Parallax allein im gleichen Maß wie der Hintergrund.
- Motive, die mehr als das halbe Foto füllen, werden nicht mehr davorgelegt.

## 0.35 – 3D-Effekt in drei Teilen, jeder einzeln schaltbar

Im Reiter Kippen:

- **3D: Motiv hervorheben** (an): Das Motiv im Foto bleibt beim Kippen scharf und hell, der Hintergrund dahinter verschwimmt und verblasst. Nichts bewegt sich.
- **3D: Parallax** (aus): Das Motiv verschiebt sich leicht vor dem Hintergrund.
- **3D: Icons schweben** (an): Unter den Icons wandert ein Schatten.
- Für die Motiv-Erkennung nutzt die App eine Google-Bibliothek (Beta). Das Foto wird auf dem Gerät ausgewertet; das Erkennungsmodul laden die Google-Play-Dienste nach. Die App selbst hat weiter keinen Internetzugriff.
- Grenze: Ohne klares Motiv im Foto bleiben die ersten beiden Schalter ohne Wirkung.

## 0.34 – Kipp-Effekt nach vier Standbildern nachgemessen

Vier Standbilder aus dem Video (gerade, leicht, mittel und stark gekippt) ausgemessen und mit 0.33 verglichen. Das Hintergrundbild steht in allen vier Bildern still; es ändern sich nur Helligkeit, Schärfe und Deckkraft. Drei Stellen wichen ab:

- **Bild wird fast schwarz.** Ganz gekippt dunkelt das Hintergrundbild jetzt um 86 % ab (vorher 72 %). Gemessen: heller Himmel etwa 150 → 42, dunkle Stellen 16–17.
- **Härterer Übergang bei starker Neigung.** Stark gekippt ist nur noch die äußere Spalte scharf; die Spalte daneben ist fast ganz unscharf und verblasst auf rund 20 % (vorher blieb sie zu 70 % sichtbar). Leicht gekippt ist es wie bisher.
- **Scharfe Seite wird stark gekippt dunkler.** Bis zu mittlerer Neigung bleiben die scharfen Symbole hell; darüber dunkeln sie mit ab (gemessen: etwa 200 → 90).
- Unverändert: keine Größenänderung, kein Verschieben, Verblassen der unscharfen Seite bis 18 %.
- 8 neue automatische Prüfungen.

## 0.33 – Hintergrundbild steht still

- Das Hintergrundbild verschiebt sich beim Kippen nicht mehr. Es bleibt an seinem Platz; nur Schärfe und Helligkeit ändern sich mit der Neigung.
- Wer das Mitbewegen zurückhaben will: neuer Schalter „Bild bewegt sich mit“ im Reiter Kippen (standardmäßig aus).

## 0.32 – 3D-Effekt nach dem Video

Das Video Bild für Bild ausgewertet (22 s, vor allem die ersten 2,5 s mit dem Kippen) und den Effekt danach umgebaut:

- **Keine Größenänderung mehr.** Im Video werden die Symbole nicht größer und wandern nicht – Vergrößern, Verkleinern und Mitwandern aus 0.31 sind wieder raus.
- **Unscharfe Seite verblasst.** Die Symbole der einen Seite verschwimmen und werden bis auf 18 % durchsichtig; die der anderen Seite bleiben scharf, hell und farbig. Vor dem abgedunkelten Bild stechen sie dadurch hervor.
- **Scharfer Streifen wird schmaler.** Leicht gekippt ist etwa die halbe Seite scharf, stark gekippt nur noch die äußere Spalte; ganz stark gekippt wird auch sie leicht weich.
- **Richtung wie im Video:** scharf bleibt die Kante, die von dir weg kippt – jetzt auch beim Kippen nach oben und unten (war dort vorher umgekehrt). „3D-Effekt umkehren“ gibt es weiter.
- Nicht geändert: Hintergrundbild (Abdunklung und Unschärfe waren schon früher nach diesem Video eingestellt), Entsperren, Blättern.

## 0.31 – 3D-Effekt stärker

- Die scharfen Symbole kommen deutlicher nach vorn: bis 16 % größer (vorher 7 %), sie wandern bis 7 dp in Kipprichtung mit und liegen über ihren Nachbarn.
- Die unscharfe Seite tritt zurück (bis 6 % kleiner). Dadurch wirkt der Abstand zwischen vorn und hinten größer.
- Kein Schlagschatten: Android wirft für Symbole ohne feste Form keinen Schatten; das wäre ein eigener Schritt.

## 0.30 – 3D-Effekt: Symbole heben sich beim Kippen

- Beim Kippen verschwimmen Symbole, Widgets und Dock nicht mehr gleichmäßig. Die Seite, zu der du das Handy kippst, bleibt scharf, wird bis zu 7 % größer und dunkelt nicht ab – sie kommt nach vorn. Die gegenüberliegende Seite verschwimmt wie bisher. Dazwischen verläuft der Übergang weich.
- Der Fokus folgt der Neigung in jede Richtung (oben, unten, links, rechts, schräg). Kaum geneigt: nur angedeutet, damit nichts zittert.
- Neue Schalter im Reiter Kippen: „3D-Effekt: Symbole heben sich“ (an) und „3D-Effekt umkehren“ (falls die falsche Seite scharf wird – ohne Gerät ließ sich die Richtung nicht prüfen).
- Beim Entsperren und bei offener App-Übersicht gilt weiter der gleichmäßige Effekt. Das Hintergrundbild selbst ändert sich nicht.
- Leistung: statt einer Unschärfe für den ganzen Bildschirm bis zu ~25 kleine. Ob es auf dem Pixel 7 flüssig bleibt, zeigt die Messanzeige.
- 11 neue automatische Prüfungen.

## 0.29 – Knopf „Speichern“

- Im Einstellungs-Bildschirm (Reiter Kippen) heißt der große Kupfer-Knopf unten jetzt **Speichern**: Er sichert alle Einstellungen, meldet „Gespeichert“ und schließt den Bildschirm.
- „Jetzige Haltung als gerade“ ist nicht weg, sondern steht jetzt als Zeile unten in der Kippen-Liste.
- Die Reiter Blättern und Foto behalten ihre Knöpfe („Kipp-Start als Startbildschirm wählen“, „Foto wählen“).

## 0.28 – Sichern und Wiederherstellen

- Neuer Punkt im Startbildschirm-Blatt: **Sichern und Wiederherstellen**.
- **Sicherung erstellen** (mit oder ohne Foto) speichert eine JSON-Datei an einem Ort deiner Wahl (z. B. Downloads oder Google Drive): Seiten, Dock, Ordner mit Namen, Widgets (welches Widget, wo und wie groß), Startseite sowie alle Einstellungen von Startbildschirm und Hintergrund. Mit Foto ist die Datei einige MB groß.
- **Aus Sicherung wiederherstellen** zeigt erst, was in der Datei steckt, und fragt nach. Dann ersetzt sie Startbildschirm und Einstellungen (und das Foto, falls enthalten). Rückgängig gibt es hier nicht.
- Apps, die es auf dem Handy nicht gibt, werden weggelassen und am Ende mit Paketnamen gemeldet. Widgets werden neu angelegt – fragt Android nach Erlaubnis, erscheint die Abfrage für jedes Widget einzeln. Belegte oder fehlende Plätze weichen auf den nächsten freien Platz aus.
- Grenze: Widgets mit eigenem Einrichtungs-Schritt (z. B. Foto- oder Kontakt-Widgets) müssen danach eventuell neu eingerichtet werden; deren Inhalt steckt nicht in der Sicherung.
- 8 neue automatische Prüfungen (Format-Erkennung, Widget-Platz beim Wiederherstellen).

## 0.27 – Ordner und Widget-Größe

- **Ordner:** Eine App auf eine andere ziehen legt einen Ordner an; weitere Apps lassen sich hineinziehen (vom Startbildschirm, aus dem Dock oder aus der App-Übersicht). Das Ordner-Symbol zeigt bis zu 4 Mini-Symbole auf einer Grafit-Kachel mit Kupferrand.
- Antippen öffnet den Ordner. Der Name oben lässt sich direkt ändern. Lange auf eine App im Ordner drücken nimmt sie heraus (auf den nächsten freien Platz); bleibt nur eine App übrig, wird der Ordner wieder zu dieser App.
- Ordner lassen sich wie Apps verschieben und entfernen (mit Rückgängig); ins Dock passen sie nicht.
- Geändert: App auf App tauscht nicht mehr die Plätze, sondern bildet einen Ordner (wie beim Pixel-Startbildschirm). Ordner auf App tauscht weiterhin.
- **Widget-Größe:** Lange auf ein Widget drücken (ohne zu ziehen) öffnet ein Menü mit „Größe ändern“ und „Entfernen“. „Größe ändern“ zeigt eine Leiste mit Breite −/+ und Höhe −/+; das Widget ändert sich sofort. Grenzen kommen vom Widget selbst (Mindest- und Höchstgröße, nur waagrecht/senkrecht veränderbar), vom Rand und von belegten Plätzen. „Fertig“ speichert und bietet Rückgängig an.
- 14 neue automatische Prüfungen (Ordner-Raster, Größenschritte, Grenzen, Rand, belegte Plätze).

## 0.26 – App-Menü mit Schnellaktionen

- **Lange auf eine App drücken** (Startbildschirm oder Dock) öffnet ein Menü über dem Symbol: bis zu 4 Schnellaktionen der App (z. B. „Neue Nachricht“, „Selfie aufnehmen“ – je nach App), **App-Info** und **Entfernen** (mit Rückgängig).
- Wer nach dem langen Drücken weiterzieht, verschiebt das Symbol wie bisher; das Menü verschwindet dabei.
- Schnellaktionen gibt Android nur dem Standard-Startbildschirm heraus – ist Kipp-Start nicht als Start-App gewählt, zeigt das Menü nur App-Info und Entfernen.

## 0.25 – Rückgängig

- Nach jedem Verschieben oder Entfernen von Symbolen, Dock-Apps und Widgets erscheint unten 5 Sekunden lang „Verschoben / Entfernt · **Rückgängig**“. Antippen stellt den Stand davor wieder her.
- Entfernte Widgets werden erst endgültig gelöscht, wenn das Angebot verfallen ist – sonst ließen sie sich nicht zurückholen.
- `HomeModel` kann sich kopieren, vergleichen und wiederherstellen; Speichern läuft über eine gemeinsame `toJson()`.

## 0.24 – App-Übersicht und Startbildschirm-Blatt im Grafit-Kupfer-Look

- **App-Übersicht:** Grafit-Hintergrund, Überschrift „ALLE APPS“ in Kupfer, Suchfeld eingelassen mit Kupfer-Rand und -Punkt.
- **Startbildschirm-Blatt:** Grafit-Verlauf wie im Einstellungs-Bildschirm, „Alle Einstellungen“ als großer Kupfer-Knopf, die übrigen Aktionen als Kupfer-Zeilen mit Trennlinien.
- Neue gemeinsame Stil-Klasse `KippStyle` für Farben und Formen.

## 0.23 – Messanzeige auch für den Startbildschirm

- Ist die **Messanzeige** an, zeigt Kipp-Start oben rechts die Bilder des Startbildschirms selbst: Bilder pro Sekunde, wie viele davon ihren Anzeigetermin verpasst haben („ruckelig“) und die mittlere Zeit pro Bild – gemessen mit Androids Frame-Metriken, jeweils über eine Sekunde. Oben links bleibt die Anzeige des Hintergrunds.
- Damit lässt sich beim Blättern, Antippen und Entsperren mit Zahlen prüfen, ob es ruckelt.

## 0.22 – Sensor-Ruhemodus

- Liegt das Handy etwa 2,5 Sekunden still (Drehung unter ca. 0,75°), liest der Hintergrund den Lagesensor nur noch 25-mal statt 100-mal pro Sekunde. Bei der ersten spürbaren Drehung schaltet er sofort zurück. Spart Akku, wenn das Handy auf dem Tisch liegt.
- `MotionCheck` prüft die Ruhe-Erkennung (`MotionMath.quatDelta`, `moved`).

## 0.21 – Hintergrund zeichnet im eigenen Thread

- **Eigener Zeichen-Thread mit eigenem Bildtakt** für den Kipp-Hintergrund. Vorher zeichneten Hintergrund und Startbildschirm beide im Haupt-Thread; jedes Hintergrundbild kostete dem Startbildschirm Zeit beim Wischen und Antippen.
- Zeichnen und das Austauschen/Freigeben von Bildern sind gegeneinander gesperrt; Fotowechsel laufen im Zeichen-Thread, Farbmeldung und Sensor weiter im Haupt-Thread.
- `TiltBus` darf jetzt aus jedem Thread melden; der Startbildschirm bekommt die Werte gebündelt im Haupt-Thread.

## 0.20 – Live-Vorschau bewegt sich

- **Echte Live-Vorschau:** Das Foto oben im Einstellungs-Bildschirm bewegt sich jetzt beim Kippen genau wie der Hintergrund und verschwimmt mit der eingestellten Kipp-Unschärfe. Vorher war es ein stehendes Bild. Im Reiter Foto steht es still, damit sich der Ausschnitt genau einstellen lässt.
- Die Vorschau passt jetzt immer ganz über das Einstellungs-Blatt (war unten abgeschnitten).

## 0.19 – Icon passend zur Live-Vorschau

- **Neues Icon „Kupfer-Linien“:** dasselbe Motiv wie bisher (gekipptes Foto vor einer zweiten Ebene), jetzt als Kupfer-Linien auf Grafit – passend zum Einstellungs-Bildschirm aus 0.18.
- Einfarbige Ebene für „Designsymbole“ und das runde Vorschaubild in der Hintergrund-Auswahl zeigen dasselbe Motiv.

## 0.18 – neuer Einstellungs-Bildschirm „Live-Vorschau“

- **Ein gemeinsamer Bildschirm** für Hintergrund und Startbildschirm (Layout C): oben eine Live-Vorschau mit deinem Foto, Ausschnitt und Kipp-Unschärfe, leicht schräg wie ein gekipptes Handy; darunter ein Blatt mit den Reitern **Kippen**, **Blättern** und **Foto**.
- Dunkles Grafit mit Kupfer-Akzenten, eigene Schalter und Regler in Kupfer; der große Knopf unten wechselt je Reiter: „Jetzige Haltung als gerade“, „Kipp-Start als Startbildschirm wählen“, „Foto wählen“.
- Im Reiter Foto steht die Vorschau gerade, damit sich der Ausschnitt mit dem Finger einstellen lässt.
- Die Schalter aus dem Startbildschirm-Blatt (Kippen der Symbole, Übergänge, Blättern mit Absatz, Symbole fliegen herein, Beschriftungen, Glanzrand) sind in den gemeinsamen Bildschirm umgezogen und wirken sofort. Das Blatt im Startbildschirm hat nur noch „Alle Einstellungen“ und die Aktionen für diesen Startbildschirm.

## 0.17 – Kippen & Stabilität

- **Dock:** Ziehst du eine App aus der Übersicht auf einen belegten Dock-Platz, bekommt die bisherige App zuerst einen freien Platz (aktuelle Seite, dann die anderen). Gibt es keinen, bleibt das Dock unverändert und ein Hinweis erscheint. Vorher ging sie bei voller Seite verloren.
- **Verschwundene Widgets:** Meldet Android ein gespeichertes Widget nicht mehr, steht dort jetzt ein Platzhalter „Widget nicht verfügbar“. Lange drücken und auf Entfernen ziehen gibt den Platz frei. Vorher war der Platz unsichtbar belegt.
- **Unschärfe bleibt:** ab Werk aus (gilt, solange du die Option nie selbst umgestellt hast). Neu in den Startbildschirm-Einstellungen: „Jetzige Haltung als gerade“ – die Haltung in diesem Moment wird zur Ausgangslage, das Bild wird sofort scharf.
- **Arbeitsprofil:** Apps aus einem Arbeitsprofil erscheinen in der App-Übersicht, mit dem Profil-Abzeichen am Symbol. Ist eine App in beiden Profilen, nutzen Startbildschirm und Dock die aus dem eigenen Profil.

## 0.16 – neues App-Icon

- **Neues Icon „Ebenen“:** ein nach rechts gekipptes Foto (Himmel, Sonne, Berge) vor einer zweiten, nach links gekippten Ebene auf dunklem Verlauf – passend zum Kippeffekt.
- Als **Pixel-Icon** gebaut (`mipmap-anydpi-v26/ic_launcher.xml` mit Hintergrund-, Vordergrund- und einfarbiger Ebene): das Pixel schneidet es rund zu, bewegt die Ebenen leicht und färbt es bei „Designsymbolen“ passend zu deinen Farben ein.
- Das runde Vorschaubild in der Hintergrund-Auswahl zeigt dasselbe Motiv.

## 0.15 – weniger Ruckeln

- **Kipp-Effekt auf den Symbolen:** Unschärfe und Abdunklung werden erst bei einer sichtbaren Änderung neu gesetzt (Unschärfe in 2-px-, Abdunklung in 3/255-Schritten, zurück in Ruhe immer sofort ganz). Vorher änderte schon das Zittern der Hand die Stufe in fast jedem Bild, und die Grafik musste den ganzen Startbildschirm jedes Mal neu weichzeichnen – zusätzlich zum Hintergrund, der im selben Prozess zeichnet. Bei ruhiger Hand bleibt das weichgezeichnete Bild jetzt im Zwischenspeicher der Grafik.
- **Blättern:** Seiten ganz außerhalb des Bildschirms (ohnehin unsichtbar) bekommen keinen Weichzeichner mehr; die Unschärfe der Nachbarseite läuft in geraden Pixelstufen.
- **Antippen nach dem Blättern:** Sobald die einrastende Seite höchstens 6 % ihrer Breite vom Ziel entfernt ist (nach ca. 0,3 s), trifft ein Tippen das Symbol; die Seite rastet weich zu Ende ein. Vorher wurde jedes Tippen bis zum völligen Stillstand (ca. 0,7 s) verschluckt.
- **App-Übersicht:** Solange sie offen ist, wird die Liste beim Kippen nicht mehr unscharf und dunkel; Scrollen muss nicht in jedem Bild den ganzen Bildschirm weichzeichnen.
- `checks/LauncherCheck` prüft die neuen Regeln (`settle`, `pageBlurPixels`, `pageVisible`, `tapThrough`).

## iPhone-Web-App 1.0

- Neue Web-App fürs iPhone im Ordner `web/`, veröffentlicht über GitHub Pages: https://scarhand1988.github.io/kipp-start/
- Rechenlogik 1:1 aus der Android-App übertragen (`web/kipp-math.js`: MotionMath, TiltTracker, SoftFocus, Effects, DrawMath). Die Lage kommt aus dem Browser-Ereignis `deviceorientation` und wird in dieselbe Quaternion-Form wie der Android-Rotationsvektor umgerechnet.
- Effekte wie auf Android: Mitbewegen beim Kippen, Unschärfe-Verlauf zur Seite, die zum Betrachter kommt, Farben verblassen, „Unschärfe bleibt“, Animation beim Öffnen (statt beim Entsperren). Bildausschnitt mit Finger und zwei Fingern.
- `web/tests/check.mjs` vergleicht 2.320 Werte mit Referenzwerten, die der Workflow bei jedem Lauf frisch aus den Android-Klassen erzeugt (`web/tests/Golden.java`); der Weichzeichner stimmt Byte für Byte.
- Der Android-Bau (`apk.yml`) läuft nicht mehr bei Änderungen, die nur `web/`, README oder Änderungsverlauf betreffen.

## 0.14 – erste öffentliche Version

- Veröffentlichung als Open Source unter der MIT-Lizenz in diesem Repo.
- Neuer Signierschlüssel (RSA 4096, starkes Passwort, nur in den GitHub-Secrets). Versionen aus dem früheren privaten Projekt lassen sich deshalb nicht überinstallieren: einmal deinstallieren, dann neu installieren.
- Download heißt jetzt `Kipp-Start.apk`; jede Version erscheint automatisch unter Releases.

## Technischer Überblick (Stand 0.13)

Android-Live-Hintergrund für das eigene Foto. Wähle das bereits verwendete Motiv in der Android-Bildauswahl. Prüfe den Ausschnitt und die Bewegung in der Systemvorschau und wähle beim Anwenden den Startbildschirm.

Der Android-Dienst übernimmt nur die Hintergrundfläche. Die Bilddatei liegt nach der Auswahl lokal im privaten App-Speicher. Der Sensor wird nur bei sichtbarem Hintergrund abonniert. Die Oberfläche zeichnet mit dem Android-Frame-Takt auf eine Hardware-Canvas. Bei ruhigem Bild bleibt der letzte Frame stehen.

## Änderungen in 0.13 – Blättern mit Absatz

Beide Seitenwechsel im Referenzvideo (6,85–7,5 s und 21,4–22,0 s) Bild für Bild mit 60 Bildern/s vermessen; Daumen, alte und neue Seite und ein Baum im Hintergrund wurden verfolgt, die Handbewegung über das Dock herausgerechnet:

- **Absatz:** Der Daumen bewegt sich, die Seite bleibt völlig stehen (kein Gummiband), bis der Finger 15–18 % der Bildschirmbreite zurückgelegt hat. Kipp-Start rastet bei 16 % aus (`LauncherMath.DETENT`).
- **Von selbst weiter:** Danach hängt die Seite nicht mehr am Finger, sie wird schneller als der Daumen und rastet wie eine kritisch gedämpfte Feder ein (`LauncherMath.springProgress`, ω = 12,5/s, Start mit dem Fingertempo). Abgleich mit dem Video: 72 % des Wegs nach 0,2 s, 90 % nach 0,3 s, 97 % nach 0,4 s; Stillstand nach etwa 0,5 s.
- Der Hintergrund bleibt dabei stehen (im Video innerhalb der Messgenauigkeit unbewegt).
- Ein schneller Wisch unter dem Absatz blättert ebenfalls (im Video nicht zu sehen, übliches Verhalten).
- Schalter „Blättern mit Absatz“ im Startbildschirm-Menü (Standard an). Aus = die Seite folgt dem Finger wie in 0.12.

## Änderungen in 0.12 – eigener Startbildschirm „Kipp-Start“

Bild-für-Bild-Abgleich mit dem Referenzvideo (22 s, 60 Bilder/s): Der Effekt im Video ist ein Launcher-Effekt (Menü „Home screen settings“ mit „Tilt“, „Transition effects“, „Glow effect“). Beim Kippen verschwimmen und verdunkeln dort Hintergrund, Symbole, Widgets, Dock und sogar das Menü. Ein Live-Hintergrund allein kann das nicht, deshalb bringt die App jetzt einen eigenen Startbildschirm mit (`LauncherActivity`, Kategorie HOME). Der Pixel-Startbildschirm bleibt installiert und lässt sich jederzeit wieder wählen.

- **Kippen (Tilt):** Der Hintergrund meldet bei jedem Bild Kipp-Unschärfe, Abdunklung und Entsperr-Fortschritt (`TiltBus`, gleicher Prozess, gleicher Bildtakt). Kipp-Start legt Weichzeichner und Abdunklung (`RenderEffect`, je Stufe zwischengespeichert in `EffectCache`) über Symbole, Widgets, Dock und Menüs.
- **Übergangseffekte:** Beim Blättern gleitet die neue Seite herein, ist dabei durchscheinend, unscharf und leicht vergrößert und wird in der Mitte klar (`LauncherMath.pageAlpha/pageBlur/pageScale`). Der Hintergrund bleibt dabei scharf wie im Video.
- **Entsperr-Animation:** Die Symbole kommen 35 % größer, unscharf und unsichtbar herein und setzen sich im Takt der Hintergrund-Animation an ihren Platz.
- **Einstellungen wie im Video:** Zwei Finger zusammenziehen oder lange auf eine leere Stelle drücken. Schalter: Kippen, Übergangseffekte, Entsperr-Animation, Beschriftungen, Glanzrand; dazu Startseite festlegen, Widget hinzufügen, Symbole neu laden, Hintergrund-Einstellungen, anderen Startbildschirm wählen.
- **Startbildschirm-Grundfunktionen:** Seiten mit 4 × 6 Raster, Dock mit 4 Plätzen, „Suche“ über dem Dock, App-Übersicht mit Suche (nach oben wischen), Benachrichtigungen (nach unten wischen), Ziehen und Ablegen mit Tauschen, Ablagefelder „Entfernen“ und „App-Info“, am Rand verweilen blättert um und legt neue Seiten an, Widgets hinzufügen, verschieben und entfernen. Symbole als abgerundete Quadrate, optional mit Glanzrand. Aufbau in `home.json`.
- **Hintergrund an das Video angepasst:** „Unschärfe bleibt, solange geneigt“ ist jetzt Standard (im Video bleibt das Bild bis zu 2,5 s geneigt unscharf). „Hintergrund beim Seitenwechsel unscharf“ ist jetzt standardmäßig aus (im Video bleibt der Hintergrund beim Blättern scharf). Gilt nur, wenn die Schalter nie von Hand umgestellt wurden.
- Neue Prüfungen in `checks/LauncherCheck`.

Nicht nachgebaut (Systemfunktionen des Geräts im Video): Sperrbildschirm-Uhr hinter dem Berg, Kontrollzentrum. Ordner („Liquid folder“) folgen in einer späteren Etappe.

## Änderungen in 0.11

Flüssiger, schneller, sicherer – ohne neue Effekte:

- **Zeichnen nur noch im Bildtakt:** Kontrollzentrum (`onZoomChanged`), Seitenwechsel (`onOffsetsChanged`), Einstellungen, Entsperr-Animation und neu geladene Bilder zeichnen nicht mehr sofort, sondern höchstens einmal pro Bildtakt. Vorher konnte beim Runterziehen mehrmals pro Bild gezeichnet werden.
- **Unschärfe-Verlauf ohne neue Objekte pro Bild:** Zwei Schichten mit einem festen, einmal angelegten Verlauf statt zwei neuer Shader bei jedem Bild (`DrawMath.secondLayer`, geprüft in `checks/DrawCheck`). Gleiches Ergebnis, weniger Arbeit für die Speicherbereinigung.
- **Abdunklung als Farbfilter:** Statt einer eigenen Vollbild-Ebene wird das Bild direkt beim Zeichnen abgedunkelt (`LightingColorFilter`, je Stufe einmal angelegt). Ein Zeichendurchgang weniger, gleiche Farben (Abweichung höchstens 1–2 von 255).
- **Schneller laden:** Das Foto wird als JPEG (Qualität 95) statt PNG gespeichert und beim Start nur noch einmal dekodiert; Weichzeichner-Vorlage und Systemfarben werden daraus abgeleitet. Ein Foto aus 0.10 wird beim ersten Start einmalig umgewandelt. Neue Unschärfe-Stärken rechnen mit der gespeicherten Vorlage, ohne die Datei erneut zu lesen.
- **Speicher freigeben:** Ersetzte Bilder werden nach dem nächsten Zeichnen freigegeben, überholte Ladevorgänge sofort.
- **Ausschnitt mit dem Finger:** Im (größeren) Vorschaubild mit einem Finger verschieben, mit zwei Fingern zoomen. Die Regler bleiben zum Feinjustieren.
- **Messanzeige** (Schalter in der Einrichtung, Standard aus): zeigt auf dem Startbildschirm Bilder pro Sekunde beim Kippen und das Alter des Sensorwerts beim Zeichnen. Hinzu kommt die feste Glättung (Zeitkonstante 19 ms).
- **Bau:** Der Signierschlüssel liegt nicht mehr im Repo, sondern in den GitHub-Secrets `KIPP_KEYSTORE_B64` und `KIPP_KEYSTORE_PASSWORD` (derselbe Schlüssel, Updates installieren sich weiter über die alte Version). Der Bau prüft den Zertifikat-Fingerabdruck und bricht bei einem anderen Schlüssel ab.
- **Versionsnummer automatisch:** `versionCode` = 1000 + GitHub-Laufnummer, Versionsname nur noch in `gradle.properties` (`kippVersion`), auch für den Release-Namen.
- **Android-Prüfung (Lint) an:** läuft bei jedem Bau, Ergebnis in der Bau-Zusammenfassung und als Artefakt „Lint-Bericht“. Bricht den Bau noch nicht ab.

## Änderungen in 0.10

Nachgemessen an Standbildern des Referenzvideos:
- Farben verblassen beim Kippen (Schalter „Farben verblassen beim Kippen“, vorher „Milchglas“): Der Hintergrund tritt dunkel und farblos zurück, statt einen hellen Schleier zu bekommen. Im Video fallen die hellen Stellen von etwa 145 auf 50–63 (von 255), die dunklen bleiben bei 10–24, die Sättigung sinkt von 0,29 auf 0,11–0,22. Abdunklung bei voller Neigung 72 % in dunkles Grau. Dadurch heben sich die Symbole ab.
- Unschärfe-Verlauf umgedreht: Unscharf wird die Seite, die beim Kippen zum Betrachter hin kommt; die abgewandte Seite bleibt zu 70 % scharf.
- Glasscheibe aus 0.9 entfernt (samt Erlaubnis „Über anderen Apps einblenden“), weil Google Play Protect die Installation blockiert hat.

## Änderungen in 0.8

- Schalter „Unschärfe bleibt, solange geneigt“ (Standard aus): Das Bild bleibt unscharf, solange das Handy gegenüber der Haltung beim Entsperren geneigt ist, und wird beim Zurückkippen wieder scharf. Aus = wie bisher, nach etwa einer Sekunde wieder scharf. Eine Drehung des ganzen Körpers mit dem Handy zählt wie seitliches Kippen.
- Schalter „Unschärfe beim Seitenwechsel“ (Standard an): Beim Wischen zwischen Startbildschirm-Seiten wird das Bild im Takt des Fingers weich und etwas dunkler und ist auf jeder Seite wieder scharf. Das Bild bleibt stehen wie im Referenzvideo. Nutzt die Seitenangaben des Launchers (`onOffsetsChanged`); braucht mindestens zwei Seiten.

## Änderungen in 0.7

Effekte nach dem Referenzvideo, nur für das Hintergrundbild, je mit eigenem Schalter in der Einrichtung (`Effects`):

- **Milchglas beim Kippen:** Mit der Neigung wird das Bild zusätzlich dunkler und grauer (bis 40 %).
- **Entsperr-Animation:** Nach dem Entsperren startet das Bild 8 % vergrößert, 3 % tiefer, weich und 45 % dunkler und hebt sich in 450 ms in seine Ruhelage. Auslöser: Bildschirm war aus und der Hintergrund wird ohne Sperre sichtbar, oder `ACTION_USER_PRESENT`, wenn der Hintergrund auch auf dem Sperrbildschirm liegt.
- **Unschärfe bei Kontrollzentrum/Apps:** stufenlos mit dem Zoom-Wert des Systems (`onZoomChanged`), dazu bis 30 % dunkler.
- Der Schnellschalter „Kipp-Effekt“ schaltet alle Effekte zusammen aus.

## Änderungen in 0.6

- **Einstellbare Unschärfe** (Regler „Unschärfe beim Kippen“ in der Einrichtung, 0–100 %, Voreinstellung 70 %): Die Stärke bestimmt Weichzeichner-Radius (ca. 26 px bei 40 % bis ca. 48 px bei 100 %) und Deckkraft bei voller Neigung (bis 100 %). Live-Vorschau beim Verschieben. Ersetzt den Schalter „Weicher Fokus“ (0 % = aus, der alte Schalterstand wird übernommen).

## Änderungen in 0.5

- **Schnellschalter „Kipp-Effekt“** (`ToggleTileService`) in den Schnelleinstellungen und als Schalter in der App. Aus = Sensor abgemeldet, das Bild gleitet in die Mitte und steht still und scharf wie ein normaler Hintergrund. Die System-Vergrößerung (1,10 / 1,0) bleibt erhalten.

## Änderungen in 0.4

- **Weicher Fokus ohne Klötzchen** (`SoftFocus`): Die weiche Version wird in 1/4 Größe echt weichgezeichnet (drei Box-Durchgänge ≈ Gauß) statt nur auf 1/16 verkleinert. Vorher wurde ein Bildpunkt zu einem Block von etwa 17 × 17 Bildschirmpixeln.

## Änderungen in 0.3 (gegenüber 0.2)

- **Ruhestellung wird nachgeführt** (`TiltTracker`, Zeitkonstante 1,5 s): Nach einer Haltungsänderung, einer Körperdrehung oder Sensordrift kehrt das Bild in den gewählten Ausschnitt zurück.
- **Kein Sprung an der 90°-Grenze:** Weicht die Haltung mehr als 60° von der Ruhestellung ab, wird sie sofort neu gesetzt.
- **Weiche Rückkehr** beim Zurückkommen auf den Startbildschirm statt Sprung in die Mitte.
- **Gleiche Vergrößerung wie der normale Hintergrund:** In Ruhe `config_wallpaperMaxScale` des Systems (AOSP-Standard 1,10), beim Öffnen von Benachrichtigungen/Apps stufenlos 1,0 (`onZoomChanged`). Die Einrichtungsvorschau nutzt denselben Wert.
- **Kein Zoom beim Kippen:** Die Kipp-Reserve wird vom Bildrand abgezogen, beide Richtungen reichen gleich weit.
- **Bildrate:** Während der Bewegung wird die höchste Bildrate des Displays gewünscht, in Ruhe freigegeben.
- **Foto im Grafikspeicher** (`Bitmap.Config.HARDWARE`): kein Hochladen beim ersten Kippen.
- **Eigener Sensor-Thread:** Sensorwerte warten nicht hinter dem Zeichnen.

## Bauen

Wird automatisch über GitHub Actions gebaut (`.github/workflows/apk.yml`), inklusive `checks/MotionCheck`. Die APK liegt danach unter *Releases*. Lokal: Android Studio, Android SDK 35, Android Gradle Plugin 8.7.3, Gradle 8.9 und JDK 17, `gradle :app:assembleRelease`.

## Prüfstatus

`checks/MotionCheck` (900 Prüfungen) deckt auch den Sensorpfad, den weichen Fokus und die Effekte aus 0.7 bis 0.10 ab: Nachführen nach Haltungsänderung, Körperdrehung, 90°-Grenze, Reaktion auf 10° in 100 ms, kein Zoom beim Kippen. Gegen die Logik von 0.2 schlagen 5 dieser Prüfungen fehl. Messungen auf dem Pixel 7 (Verzögerung, Bildrate, Ausschnitt im echten Launcher) stehen aus; seit 0.11 mit der eingebauten Messanzeige möglich. `checks/DrawCheck` prüft die Rechenhilfen aus 0.11.
