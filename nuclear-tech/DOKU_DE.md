# Nuclear Tech Dokumentation (Deutsch)

## Uebersicht

`Nuclear Tech` erweitert Nova um eine kleine Nuklear-Produktionskette:

1. `Uranium Ore` in der Welt abbauen
2. `Raw Uranium` im `Crusher` zu `Uranium Dust` verarbeiten
3. `Uranium Dust` im `Chemical Processor` zu `Uranium Hexafluoride` verarbeiten
4. `Uranium Hexafluoride` in der `Centrifuge` zu `Enriched Uranium` verarbeiten
5. `Enriched Uranium` zu `Fuel Rods` craften
6. `Fuel Rods` im `Reactor Core` verwenden
7. Mit dem `Turbine Generator` Energie aus der Reaktorhitze ins Nova-Energienetz einspeisen

## Voraussetzungen

Der Server braucht:

- `Paper 1.21.x`
- `Nova`
- `Machines`
- `Simple Upgrades`
- optional `Nova Logistics` fuer automatische Itemzufuhr und Ausgabe

## Weltgenerierung

### Uranerz finden

`Uranium Ore` erzeugt sich in der Oberwelt zwischen `Y -64` und `Y -20`.

Beim Abbauen dropt es normalerweise `Raw Uranium`.
Mit `Silk Touch` bekommst du den Erzblock selbst.

## Verarbeitungskette

### 1. Crusher

Verarbeitung:

- `Raw Uranium` -> `Uranium Dust`

Bedienung:

- Lege `Raw Uranium` in den Input-Slot
- Versorge die Maschine mit Nova-Energie
- Das Ergebnis erscheint im Output-Slot

Hinweise:

- Der `Crusher` hat Input, Output, Fortschrittsanzeige und Energieanzeige
- Er kann ueber Nova-Seitenkonfiguration automatisiert werden
- Mit Nova Logistics kannst du Input und Output transportieren

### 2. Chemical Processor

Verarbeitung:

- `Uranium Dust` -> `Uranium Hexafluoride`

Bedienung:

- Lege `Uranium Dust` in den Input-Slot
- Energie anschliessen
- Das Produkt landet im Output-Slot

### 3. Centrifuge

Verarbeitung:

- `Uranium Hexafluoride` -> `Enriched Uranium`

Bedienung:

- Lege `Uranium Hexafluoride` in den Input-Slot
- Energie anschliessen
- Warte, bis der Fortschrittsbalken fertig ist
- `Enriched Uranium` aus dem Output entnehmen oder automatisch abfuehren

## Items und Komponenten

Wichtige Items:

- `Raw Uranium`
- `Uranium Dust`
- `Uranium Hexafluoride`
- `Enriched Uranium`
- `Fuel Rod`
- `Hazmat Helmet`
- `Hazmat Suit`
- `Hazmat Leggings`
- `Hazmat Boots`

Wichtige Reaktorbloecke:

- `Reactor Core`
- `Reactor Casing`
- `Heat Vent`
- `Control Rod`
- `Turbine Generator`

## Fuel Rod herstellen

Sobald du `Enriched Uranium` hast, kannst du daraus `Fuel Rods` craften.
Diese `Fuel Rods` sind der Brennstoff fuer den Reaktor.

## Reaktor aufbauen

### Minimale Struktur

Der aktuelle Reaktor ist ein einfacher Multiblock mit `Reactor Core` als Zentrum.

Aufbau:

1. Platziere den `Reactor Core`
2. Baue auf derselben Hoehe einen `3x3` Ring um den Core
3. Dieser Ring muss aus `Reactor Casing` und mindestens `2 Heat Vents` bestehen
4. Platziere direkt ueber dem Core einen `Control Rod`
5. Platziere einen `Turbine Generator` mit `2 Bloecken Abstand` auf einer horizontalen Seite des Cores

### Beispiel von oben

`C` = Reactor Casing  
`H` = Heat Vent  
`R` = Reactor Core

```text
C H C
H R H
C H C
```

Direkt ueber `R`:

```text
Control Rod
```

Seitlich mit Abstand 2:

```text
R . Turbine Generator
```

## Reaktor starten

1. Stelle sicher, dass die Struktur korrekt ist
2. Lege `Fuel Rods` in den `Reactor Core`
3. Sobald Brennstoff vorhanden ist, erzeugt der Reaktor Hitze
4. Die `Heat Vents` reduzieren die Hitze
5. Der `Turbine Generator` zieht Hitze aus dem Reaktor und wandelt sie in Nova-Energie um

## Energieausgabe

Der `Turbine Generator` ist der eigentliche Energieausgang fuer dein Nova-Netzwerk.

Verbinde ihn mit deinem Energienetz, zum Beispiel ueber kompatible Nova-Energiekomponenten.
Wenn der Reaktor laeuft und genug Hitze erzeugt, speist die Turbine Energie ein.

## Strahlung

Der Reaktor erzeugt in Betrieb eine Strahlungszone.
Je heisser der Reaktor wird, desto gefaehrlicher wird die Umgebung.

Moegliche Effekte:

- `Poison`
- `Weakness`
- bei hoher Belastung auch `Wither` und direkter Schaden

## Hazmat-Anzug

Der Hazmat-Schutz besteht aus 4 Teilen:

- `Hazmat Helmet`
- `Hazmat Suit`
- `Hazmat Leggings`
- `Hazmat Boots`

Je mehr Teile du traegst, desto besser bist du geschuetzt.
Ein komplettes Set reduziert die Strahlungswirkung am staerksten.

## Ueberhitzung und Meltdown

Wenn der Reaktor zu heiss wird, kommt es zum `Meltdown`.

Folgen:

- Explosion am Reaktor
- starke Strahlung im Umkreis
- schwere Schaeden fuer Spieler in der Naehe

### So vermeidest du einen Meltdown

- Benutze mindestens 2 `Heat Vents`
- Verwende einen `Turbine Generator`, damit Hitze abgefuehrt wird
- Lass den Reaktor nicht dauerhaft ohne ausreichende Kuehlung laufen
- Trage beim Arbeiten in Reaktornaehe einen Hazmat-Anzug

## Automation mit Nova Logistics

Die drei Verarbeitungsmaschinen sind fuer Nova-typische Automatisierung vorbereitet:

- Input automatisch einspeisen
- Output automatisch abfuehren
- Energie ueber das Nova-Netz bereitstellen

Empfohlene Automationskette:

1. `Raw Uranium` in den `Crusher`
2. `Uranium Dust` in den `Chemical Processor`
3. `Uranium Hexafluoride` in die `Centrifuge`
4. `Enriched Uranium` zur Fuel-Rod-Herstellung weiterleiten

## Rezepte und Konfiguration

Beispiel-Dateien findest du hier:

- `nuclear-tech/src/main/resources/recipes`
- `nuclear-tech/src/main/resources/configs`
- `nuclear-tech/src/main/resources/worldgen`

## Build und Installation

Addon bauen:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :nuclear-tech:addonJar
```

Die fertige Datei liegt danach unter:

`nuclear-tech/build/libs/Nuclear_Tech-0.1.0+Nova-0.22.jar`

Installation auf dem Server:

1. Jar in den Nova-Addons-Ordner kopieren
2. Server starten
3. Resource Pack von Nova neu generieren lassen
4. Mit dem neuen Pack verbinden

## Wichtige Dateien im Projekt

- `nuclear-tech/src/main/kotlin/.../machine` fuer Maschinenlogik
- `nuclear-tech/src/main/kotlin/.../radiation` fuer Strahlung
- `nuclear-tech/src/main/kotlin/.../registry` fuer Bloecke, Items und Rezepttypen
- `nuclear-tech/src/main/resources/configs` fuer Balancing
- `nuclear-tech/src/main/resources/recipes` fuer Crafting und Maschinenrezepte
- `nuclear-tech/src/main/resources/worldgen` fuer Uranerz-Generierung

## Kurzfassung fuer Spieler

- Uranerz abbauen
- Im `Crusher` zermahlen
- Im `Chemical Processor` chemisch verarbeiten
- In der `Centrifuge` anreichern
- `Fuel Rods` craften
- Reaktor korrekt aufbauen
- Turbine anschliessen
- Schutzanzug tragen
- Reaktor nicht ueberhitzen lassen
