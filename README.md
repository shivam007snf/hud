# Held Item HUD (Fabric, Minecraft 26.1, Loader 0.19.2+)

Shows whatever is in your MAIN hand next to the crosshair. Off hand is ignored.
Press **K** in game for settings: size, X, Y, rotation, HUD on/off, count on/off.
The key can be changed in Options > Controls.

This is source code. Build it into a .jar once, using either way below.

## Way 1: GitHub (nothing to install)
1. Make a free account on github.com and create a new repository.
2. Upload everything inside this folder. The `.github` folder must be included;
   if it does not upload, use "Add file > Create new file", name it
   `.github/workflows/build.yml`, and paste that file's contents in.
3. Open the Actions tab, open the "Build mod" run (or press "Run workflow").
4. When it turns green, download `helditemhud-jar` and unzip it.

## Way 2: On your PC
1. Install JDK 25 (adoptium.net) and Gradle 9.8 or newer (gradle.org).
2. Double-click `build.bat` (or run `gradle build`).
3. The mod is in `build/libs`.

## Install
Put `helditemhud-1.0.0.jar` and Fabric API for 26.1 into your `mods` folder.
Minecraft 26.1.1 / 26.1.2: change `minecraft_version` and `fabric_api_version`
in gradle.properties to match, then rebuild.

If the build fails, copy the red error text and send it back for a fix.
