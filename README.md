# WebHitbox (Minecraft 1.21.11, Fabric)

## Build on GitHub (nothing to install)
1. Create a GitHub repository and upload the contents of this folder.
2. Make sure `.github/workflows/build.yml` is there. If it was skipped, use
   Add file > Create new file, type that path, and paste the contents.
3. Open the Actions tab, open the "build" run, download `webhitbox-jar`.
4. Unzip it. Use `webhitbox-1.1.0.jar`.

## Build on your PC
Install JDK 21 and Gradle 9.2.1, then run `gradle build` in this folder.
The JAR is `build/libs/webhitbox-1.1.0.jar`.

## Install
Put the JAR in `.minecraft/mods` with Fabric Loader 0.18.1 or newer.
Add Mod Menu (and Fabric API, which Mod Menu needs) for the settings screen.

## Test in game
- A selected block in hand, aim at a mob with ground behind it, right-click: it is placed.
- Toggle OFF: the click hits the mob as in vanilla.
