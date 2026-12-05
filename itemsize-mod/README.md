# Item Size (Fabric, Minecraft 26.3)

Taste **Ä** drücken -> Menü öffnen. Oben Item suchen, anklicken, dann per Slider oder -/+ die Größe ändern (0.10x bis 3.00x). "Fertig" oder ESC speichert.
Gespeichert wird in `config/itemsize.json`. Wirkt auf die Hand in der Ego-Perspektive.

## Bauen (GitHub)
1. Neues GitHub-Repo, alle Dateien hochladen (inkl. Ordner `.github`).
2. Tab "Actions" -> Workflow "build" läuft automatisch.
3. Artifact `itemsize-mod` herunterladen -> die Jar OHNE `-sources` in den `mods`-Ordner legen.
4. Zusätzlich nötig: Fabric Loader >= 0.19.5, Fabric API für 26.3, Java 25.
