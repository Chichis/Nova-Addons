# Pulse Armory

Pulse Armory ist ein eigenstaendiges Nova-Addon fuer Paper 1.21.x mit vier survival-tauglichen Sci-Fi-Fernkampfwaffen und passender Munition.

## Struktur

- `src/main/kotlin/.../registry`: Item- und Rezeptregistrierung.
- `src/main/kotlin/.../combat`: Schuss-, Munitions- und Reload-Logik.
- `src/main/kotlin/.../item`: Nova-Item-Behavior fuer alle Waffen.
- `src/main/kotlin/.../listener`: Crafting-Permissions und Lifecycle-Hooks.
- `src/main/resources/config.yml`: globale Multiplikatoren, Effekt-Toggles und Permissions.
- `src/main/resources/configs/*.yml`: pro Waffe Balancing und Aktivierung.
- `src/main/resources/assets`: Langdateien, Models und Textur-Platzhalter.

## Werte anpassen

- Globale Optionen liegen in `config.yml`.
- Jede Waffe hat eine eigene Datei in `configs/` fuer Schaden, Streuung, Magazin, Reload und Feuerrate.
- Die Crafting-Progression liegt in `registry/CraftingRecipes.kt`.

## Neue Waffen ergaenzen

1. Neues Nova-Item in `registry/Items.kt` registrieren.
2. Waffe in `registry/ArmoryRegistry.kt` hinterlegen.
3. Neue `configs/<waffe>.yml` mit Balancingwerten anlegen.
4. Rezept in `registry/CraftingRecipes.kt` registrieren.
5. Model/Texture und Sprachschluessel in `assets/` ergaenzen.

## Assets anpassen

- Models: `src/main/resources/assets/models/item/*.json`
- Texturen: `src/main/resources/assets/textures/item/*.png`
- Sprachdateien: `src/main/resources/assets/lang/en_us.json` und `de_de.json`

## Jar bauen

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :pulse-armory:addonJar
```

Die gebaute Datei landet unter `pulse-armory/build/libs/`.
