# RELAY Bedrock server bridge

This optional sidecar is for a **Bedrock Dedicated Server that you own or administer**. It is not a Minecraft gameplay proxy and does not connect to public servers without their operator's permission.

## Requirements

- Node.js 20+
- A Bedrock Dedicated Server running on the same host
- A reverse proxy configured for HTTPS/WSS
- A long random secret token

## Configure

Install dependencies with `npm install`.

Set these environment variables in your service manager (never commit secrets):

- `RELAY_TOKEN`: random secret, at least 32 characters.
- `RELAY_PORT`: optional local port, default `8787`.
- `BDS_CONSOLE`: optional path to the BDS executable. When set, the bridge starts it as a child process; otherwise it runs in telemetry-only mode.
- `BDS_WORKDIR`: optional working directory for BDS.

Run with `npm start`.

The WebSocket listener binds to `127.0.0.1`. Publish it only through a TLS reverse proxy that forwards WebSocket upgrades. Do not open port 8787 directly to the internet.

## Protocol

After connecting to `/relay`, the client sends:

- `{"type":"hello","token":"..."}`
- `{"type":"status"}`
- `{"type":"players"}`
- `{"type":"announce","message":"Server restart in 5 minutes"}`

Only these message types are accepted. The bridge does not expose arbitrary console execution. Player listing and announcements require a BDS process launched by the bridge so it can safely write to the server console.

## Limitations

This starter reports process health and supports a narrow console allowlist. It does not yet parse every BDS log format or implement a full player dashboard. Test against the exact BDS release you host before relying on it.
