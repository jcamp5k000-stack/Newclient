# Violet Client

A purple-themed Android companion app for Minecraft Bedrock mobile.

## Build the APK

Push to `main` or open **Actions → Build Android APK → Run workflow**. GitHub Actions builds a debug APK with Java 21, Android SDK 36, and Gradle 8.13. Download the `violet-client-debug-apk` artifact from the completed workflow run.

## Working features

- Detects whether Minecraft Bedrock is installed and displays its installed version
- Launches Minecraft directly
- Opens Minecraft's Android app-settings page
- Spotify app shortcut, with Spotify Web fallback
- Persistent app preferences: keep screen awake, compact interface, haptic feedback, and reduced motion
- Android version and device information

## Important limitation

Violet is a companion app, not an injected Minecraft client or game modification. Its controls affect the Violet app only; they do not change Minecraft gameplay, combat, movement, rendering, or worlds. Actual in-game features require a supported Bedrock add-on or other authorized integration.
