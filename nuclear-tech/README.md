# Nuclear Tech

This addon extends Nova on Paper 1.21.x with a uranium processing chain, centrifuges, a multiblock reactor, a turbine generator, and radiation protection gear.

## Versioning

The addon follows the Nova addon versioning style and uses plain semantic versions such as `0.1.0`.

## Build

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :nuclear-tech:addonJar
```

## Install

1. Install Nova, Machines, Simple Upgrades, and optionally Logistics on your Paper server.
2. Build the addon jar.
3. Copy `nuclear-tech/build/libs/Nuclear_Tech-0.1.0+Nova-0.22.jar` to your Nova addons folder.
4. Start the server and let Nova generate or refresh the resource pack.
5. Distribute the updated pack to clients.

## Reactor Structure

1. Place a `Reactor Core`.
2. Build a 3x3 ring around it on the same Y level using `Reactor Casing` and at least 2 `Heat Vents`.
3. Put a `Control Rod` directly above the core.
4. Place a `Turbine Generator` two blocks away from the core on any horizontal side.
5. Insert `Fuel Rods` into the core.
