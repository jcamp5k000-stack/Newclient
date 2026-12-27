# RELAY MCPE

RELAY is an external Android companion for **Minecraft Bedrock multiplayer servers**. It does not replace Minecraft, inject into its process, modify packets, or bypass server permissions.

## Project layout

- `app/` — Android 12+ companion interface.
- `relay/server-bridge/` — optional bridge installed by the owner on a server host.
- `docs/RELAY_ARCHITECTURE.md` — system design, security model, and compatibility plan.

## First integration

The initial bridge targets servers the user owns or is authorized to administer. It can report bridge/server process health, request the player list, and send limited operator-approved console actions such as chat announcements.

It does **not** tunnel gameplay or provide arbitrary in-game control. Gameplay features require supported server-side behavior packs / Script API and server permissions.

## Compatibility target

The current compatibility target is Bedrock **26.71**. The app is independent of the installed Bedrock client protocol, but the user's client and server still need compatible versions. RELAY will only label a server version tested after validation.

Official references:
- [Bedrock 26.71 hotfix notes](https://feedback.minecraft.net/hc/en-us/articles/51139845580557-Minecraft-Bedrock-Edition-26-71-Hotfix-Changelog)
- [Official Bedrock Dedicated Server setup](https://help.minecraft.net/hc/en-us/articles/49914677714957)

## Build the Android APK

Push to `main` or open **Actions → Build Android APK → Run workflow**. Download the `relay-mcpe-debug-apk` artifact from the completed workflow run.

## Bridge setup

See [relay/server-bridge/README.md](relay/server-bridge/README.md). Put the bridge behind HTTPS/WSS using a trusted reverse proxy. Never commit a relay token or expose the plain WebSocket listener directly to the public internet.
