# Ware Bedrock Client

A dark, purple-accented Android companion UI for Minecraft Bedrock mobile.

## Build

Push to `main` or run **Actions → Build Android APK → Run workflow**. The workflow uses Java 21, Android SDK 36, and Gradle 8.13, then uploads `app-debug.apk` as the `ware-bedrock-debug-apk` artifact.

## Current interface

- Home screen with a Minecraft launch shortcut
- Combat, Movement, Player, Render, World, and Misc category tabs
- Spotify shortcut at the bottom of the navigation
- Empty category screens by design: no modules are included

## Compatibility

This is a companion launcher/interface, not a Minecraft game modification or injected client. It opens the Bedrock app installed on the device, so the UI does not depend on a hard-coded Minecraft game version. Spotify opens the official app when installed, otherwise its website.
