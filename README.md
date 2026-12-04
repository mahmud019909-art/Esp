# Block ESP Mod (Fabric 26.3)

A client-side Minecraft 26.3 mod that highlights selected blocks through walls.

## Requirements
- **Minecraft:** 26.3
- **Java:** Java 25
- **Fabric Loader:** 0.19.5+
- **Fabric API:** 0.168.0+26.3
- **Gradle / Loom:** Gradle 9.7.0+ and Fabric Loom 1.18.2 (`net.fabricmc.fabric-loom`)

## Features
- Press **`O`** in-game to open the settings GUI.
- Enter any valid Minecraft block ID (e.g. `minecraft:diamond_ore`, `minecraft:ancient_debris`, `minecraft:chest`).
- Toggle ESP **ON / OFF** directly from the menu.

## How to Build the `.jar` File
1. Extract this ZIP folder.
2. Download the official [Fabric Example Mod](https://fabricmc.net/develop/template/) configured for **Minecraft 26.3** (which includes the Gradle 9.7+ wrapper) and copy the `src/` folder into it, or run `gradle build` in this directory if Gradle 9.7+ and Java 25 are installed.
3. Find your compiled `.jar` inside `build/libs/` and place it in your `.minecraft/mods` folder alongside **Fabric API 0.168.0+26.3**.
