# RELAY MCPE architecture

## Goal

A separate Android companion that connects to a **server-side bridge** for a Bedrock multiplayer server. Minecraft remains the game client and maintains its own normal authenticated connection to the server.

## Data flow

```
RELAY Android app
   |  WSS (TLS) + per-install bearer token
   v
Reverse proxy (HTTPS/WSS)
   |
   v
RELAY server bridge (runs on server host)
   |  local stdin/stdout only
   v
Bedrock Dedicated Server
   |
   +-- normal Bedrock gameplay connection remains unchanged
```

The bridge is an administration/telemetry side channel, not a proxy for Bedrock gameplay packets. An external Android app cannot safely or reliably manipulate Minecraft's protected app process merely by opening a relay socket.

## Initial capabilities

- Bridge online/offline and BDS process health.
- Player list, requested through the BDS console.
- Server chat announcement, subject to the bridge's explicit command allowlist.
- Connection diagnostics and last-seen timestamp.
- App-side saved server profiles; tokens are stored locally and never placed in source control.

## Security requirements

1. Install the bridge only on a server the operator owns or is authorized to manage.
2. Use WSS with a valid TLS certificate at the reverse proxy.
3. Use a long random token supplied through an environment variable / secret manager.
4. Bind the bridge listener to loopback by default.
5. Do not expose arbitrary console commands to the mobile app.
6. Keep the allowlist small; validate and length-limit every user-supplied value.
7. Rotate the token if a device is lost or the token is exposed.
8. Do not put Microsoft/Xbox passwords, session cookies, or access tokens into RELAY.

## Compatibility strategy

The Android app is not tied to one Bedrock protocol number because it does not implement the gameplay protocol. The bridge reports the server's configured/reported version where available; the user still needs a Bedrock client version compatible with that server. The initial target is Bedrock 26.71. Test each BDS release before updating the app's compatibility badge.

## Later extension point

Gameplay features must be implemented as a server-authorized behavior pack / Script API integration with a narrow, documented message schema. Do not add client-process injection, memory editing, packet spoofing, or anti-cheat bypasses.
