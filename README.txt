settings 1  (Fabric, Minecraft 1.21.11, Java 21)

HOW TO GET THE JAR (pick one):
 A) GitHub (no installs): make a free repo, upload this whole folder (including the
    hidden .github folder), open the Actions tab -> "build" -> when it finishes,
    download the "settings_1-jar" artifact. Unzip it: settings_1-1.0.0.jar.
 B) Locally: install JDK 21 and Gradle 9.2+, then run:  gradle build
    The jar is in build/libs/settings_1-1.0.0.jar

Put the jar in .minecraft/mods. Needs Fabric Loader + Fabric API for 1.21.11.

USE: Press UP ARROW in a world to open "settings 1". Change that key any time in
Options > Controls > "settings 1" > "Open settings 1".
Extra keys are saved in config/settings_1.json
