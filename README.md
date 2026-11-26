# SpongeBob Auktion (Fabric, 1.21.11, nur Client)

## .jar bauen (ohne etwas zu installieren)
1. Auf github.com ein Konto anlegen, "New repository" (privat ist ok).
2. Den INHALT dieses Ordners hochladen (Add file -> Upload files, alles reinziehen, inkl. `.github`).
   Falls `.github/workflows/build.yml` fehlt: Add file -> Create new file, Pfad `.github/workflows/build.yml`, Inhalt aus dieser Zip einfügen.
3. Reiter "Actions" -> Workflow "build" läuft automatisch (ca. 3-5 Minuten).
4. Fertigen Lauf öffnen -> unten "Artifacts" -> herunterladen -> ZIP entpacken.
5. Die Datei `spongebob-auktion-1.0.0.jar` (NICHT `-sources`) in den `mods`-Ordner legen.
   Zusätzlich nötig: Fabric Loader + Fabric API für 1.21.11.

## Benutzung
- Taste **I**: Menü öffnen. Item in die Hand nehmen -> "Item aus Hand", Wert und Zeit eintragen -> Start.
- Gewinn = höchstes Gebot - Item-Wert. Gesamtgewinn = Summe aller beendeten Auktionen.
- Nach Ablauf zählen keine Gebote mehr, der Gewinner wird angezeigt (+ Sound + Chat).
- `/auktion gebot Name 1.5k` zum Testen.
- Erkennt die Mod die Gebote des Servers nicht: `/auktion regex <muster>` mit `(?<name>...)` und `(?<amount>...)`.
