# Art Checklist fuer Nuclear Tech

## Ziel

Diese Checkliste hilft dabei, die aktuelle Platzhalter-Darstellung des Addons systematisch auf ein sauberes, lesbares und stilistisch stimmiges Niveau zu bringen.

Sie ist in drei Prioritaeten gegliedert:

- `Pflicht`: sollte zuerst ersetzt werden, damit das Addon im Spiel nicht provisorisch wirkt
- `Empfohlen`: verbessert Lesbarkeit, Wiedererkennung und Spielgefuehl deutlich
- `Optional`: nice-to-have fuer Feinschliff, Atmosphaere und bessere UX

## 1. Pflicht: Sofort ersetzen

Diese Texturen sind aktuell am wichtigsten, weil Spieler sie direkt sehen oder haeufig benutzen.

### 1.1 Kern-Maschinen

- [ ] [crusher.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\crusher.png)
- [ ] [chemical_processor.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\chemical_processor.png)
- [ ] [centrifuge.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\centrifuge.png)
- [ ] [reactor_core.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\reactor_core.png)
- [ ] [turbine_generator.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\turbine_generator.png)

### 1.2 Verarbeitungs-Items

- [ ] [raw_uranium.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\raw_uranium.png)
- [ ] [uranium_dust.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\uranium_dust.png)
- [ ] [uranium_hexafluoride.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\uranium_hexafluoride.png)
- [ ] [enriched_uranium.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\enriched_uranium.png)
- [ ] [fuel_rod.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\fuel_rod.png)

### 1.3 Reaktor-Bauteile

- [ ] [reactor_casing.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\reactor_casing.png)
- [ ] [heat_vent.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\heat_vent.png)
- [ ] [control_rod.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\control_rod.png)

### 1.4 Erzblocke

- [ ] [uranium_ore.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\uranium_ore.png)
- [ ] [deepslate_uranium_ore.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\block\deepslate_uranium_ore.png)

## 2. Empfohlen: Danach verbessern

Diese Texturen beeinflussen Lesbarkeit und Stil stark, auch wenn das Addon technisch ohne sie funktioniert.

### 2.1 Hazmat-Set als Itemicons

- [ ] [hazmat_helmet.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\hazmat_helmet.png)
- [ ] [hazmat_chestplate.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\hazmat_chestplate.png)
- [ ] [hazmat_leggings.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\hazmat_leggings.png)
- [ ] [hazmat_boots.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\item\hazmat_boots.png)

### 2.2 Hazmat-Ruestung am Spieler

- [ ] [humanoid/hazmat.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\entity\equipment\humanoid\hazmat.png)
- [ ] [humanoid_leggings/hazmat.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\entity\equipment\humanoid_leggings\hazmat.png)

### 2.3 Rezept-/Explorer-GUI

- [ ] [gui/recipe/crusher.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\gui\recipe\crusher.png)
- [ ] [gui/recipe/chemical_processor.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\gui\recipe\chemical_processor.png)
- [ ] [gui/recipe/centrifuge.png](G:\Dokumente\_TechData\MCServer\Nova_Plugins\Nova-Addons\nuclear-tech\src\main\resources\assets\textures\gui\recipe\centrifuge.png)

## 3. Optional: Qualitaetsupgrade fuer gute Praesentation

Diese Punkte sind noch nicht als eigene Dateien vorhanden, waeren aber sinnvoll fuer eine bessere Gesamtwirkung.

### 3.1 Maschinen in mehrere Blockseiten aufteilen

Aktuell nutzt jede Maschine im Wesentlichen nur eine sehr einfache Textur-Basis. Fuer eine bessere Darstellung sollten spaeter getrennte Texturen geplant werden fuer:

- [ ] Frontseite
- [ ] Rueckseite
- [ ] Seitenflaechen
- [ ] Oberseite
- [ ] Unterseite
- [ ] aktive Variante fuer laufende Maschine

Empfohlen fuer:

- `Crusher`
- `Chemical Processor`
- `Centrifuge`
- `Reactor Core`
- `Turbine Generator`

### 3.2 Visuelle Statusunterschiede

- [ ] aktive Maschine leuchtet oder hat Kontrastfarbe
- [ ] inaktive Maschine wirkt neutral
- [ ] Reaktorkern zeigt Warnstufe bei hoher Hitze
- [ ] Turbine zeigt rotierende oder energiereiche Akzente

### 3.3 Materialsprache vereinheitlichen

Definiere einen klaren Look, damit alles zusammengehoerig aussieht:

- [ ] Uran-Elemente mit gruener Warnfarbe
- [ ] Reaktorbauteile mit dunklem Industrie-Metall
- [ ] Heat Vents mit Lamellen/Kuehlrippen
- [ ] Control Rod mit technischer Sicherheitsoptik
- [ ] Chemical Processor eher Labor/Chemie-Look
- [ ] Centrifuge eher High-Tech/rotationsbezogener Look

## 4. Stil-Check pro Asset

Diese Fragen sollte jedes Asset bestehen.

### 4.1 Lesbarkeit im Inventar

- [ ] ist das Item auf 16x16 oder 32x32 sofort erkennbar?
- [ ] unterscheidet es sich klar von Vanilla-Items?
- [ ] ist die Silhouette eindeutig?

### 4.2 Lesbarkeit als Block

- [ ] erkennt man Vorderseite und Funktion des Blocks?
- [ ] wirkt der Block nicht wie ein generischer Metallkasten?
- [ ] passt die Helligkeit zu anderen Nova-Maschinen?

### 4.3 Konsistenz

- [ ] gleiche Schattierung ueber alle Nuclear-Tech-Assets
- [ ] gleiche Kontraststaerke
- [ ] gleiche industrielle Designsprache
- [ ] gleiche Warnfarben und Markierungen

## 5. Empfohlene Reihenfolge fuer die Art-Produktion

### Phase 1: Gameplay zuerst

- [ ] Uranerz
- [ ] Raw Uranium
- [ ] Uranium Dust
- [ ] Uranium Hexafluoride
- [ ] Enriched Uranium
- [ ] Fuel Rod

### Phase 2: Maschinen zuerst spielbar lesbar machen

- [ ] Crusher
- [ ] Chemical Processor
- [ ] Centrifuge

### Phase 3: Reaktor-Set

- [ ] Reactor Core
- [ ] Reactor Casing
- [ ] Heat Vent
- [ ] Control Rod
- [ ] Turbine Generator

### Phase 4: Schutzkleidung

- [ ] Hazmat-Items
- [ ] Hazmat-Ruestungsmodelle

### Phase 5: GUI und Feinschliff

- [ ] Rezept-GUI-Texturen
- [ ] aktive/inaktive Varianten
- [ ] Warn- und Effektoptik

## 6. Was ich konkret als naechsten Schritt empfehlen wuerde

Wenn nur wenig Zeit da ist, zuerst diese 8 Assets ersetzen:

- [ ] Uranium Ore
- [ ] Raw Uranium
- [ ] Uranium Dust
- [ ] Enriched Uranium
- [ ] Fuel Rod
- [ ] Crusher
- [ ] Centrifuge
- [ ] Reactor Core

Damit wirkt das Addon im Spiel schon deutlich weniger nach Platzhalter.
