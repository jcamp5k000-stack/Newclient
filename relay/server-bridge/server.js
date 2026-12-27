"use strict";

const http = require("node:http");
const { spawn } = require("node:child_process");
const WebSocket = require("ws");

const HOST = "127.0.0.1";
const PORT = Number(process.env.RELAY_PORT || 8787);
const TOKEN = process.env.RELAY_TOKEN || "";
const BDS_EXECUTABLE = process.env.BDS_CONSOLE || "";

if (TOKEN.length < 32) {
  console.error("RELAY_TOKEN must be set to a random secret of at least 32 characters.");
  process.exit(1);
}

let bds = null;
let latestPlayersOutput = null;
let lastOutputAt = null;

function broadcast(payload) {
  const encoded = JSON.stringify(payload);
  for (const client of wss.clients) {
    if (client.readyState === WebSocket.OPEN && client.authenticated) client.send(encoded);
  }
}

if (BDS_EXECUTABLE) {
  bds = spawn(BDS_EXECUTABLE, [], {
    cwd: process.env.BDS_WORKDIR || process.cwd(),
    stdio: ["pipe", "pipe", "pipe"],
    windowsHide: true
  });

  const capture = (chunk) => {
    const line = chunk.toString("utf8").slice(0, 4096);
    lastOutputAt = new Date().toISOString();
    if (/players online|there are .* players|no players online/i.test(line)) latestPlayersOutput = line.trim();
    broadcast({ type: "server_log", line: line.trim(), at: lastOutputAt });
  };

  bds.stdout.on("data", capture);
  bds.stderr.on("data", capture);
  bds.on("exit", (code) => {
    broadcast({ type: "server_exit", code });
    bds = null;
  });
}

const server = http.createServer((req, res) => {
  if (req.url === "/health") {
    res.writeHead(200, { "content-type": "application/json" });
    res.end(JSON.stringify({ ok: true, service: "relay-bridge", bdsRunning: !!bds }));
    return;
  }
  res.writeHead(404);
  res.end("Not found");
});

const wss = new WebSocket.Server({ server, path: "/relay" });

function send(ws, payload) {
  if (ws.readyState === WebSocket.OPEN) ws.send(JSON.stringify(payload));
}

function writeConsole(command) {
  if (!bds || !bds.stdin.writable) return false;
  bds.stdin.write(command + "\n");
  return true;
}

wss.on("connection", (ws) => {
  ws.authenticated = false;
  const authTimer = setTimeout(() => {
    if (!ws.authenticated) ws.close(1008, "Authentication required");
  }, 5000);

  ws.on("message", (raw) => {
    let msg;
    try {
      msg = JSON.parse(raw.toString("utf8"));
    } catch {
      send(ws, { type: "error", error: "invalid_json" });
      return;
    }

    if (!ws.authenticated) {
      if (msg.type !== "hello" || typeof msg.token !== "string" || msg.token !== TOKEN) {
        ws.close(1008, "Unauthorized");
        return;
      }
      ws.authenticated = true;
      clearTimeout(authTimer);
      send(ws, { type: "ready", service: "relay-bridge", bdsRunning: !!bds });
      return;
    }

    if (msg.type === "status") {
      send(ws, { type: "status", bridge: "online", bdsRunning: !!bds, lastOutputAt, playersOutputAvailable: !!latestPlayersOutput });
      return;
    }

    if (msg.type === "players") {
      if (!writeConsole("list")) send(ws, { type: "error", error: "bds_console_unavailable" });
      else send(ws, { type: "players_requested", lastKnownOutput: latestPlayersOutput });
      return;
    }

    if (msg.type === "announce") {
      const announcement = typeof msg.message === "string" ? msg.message.trim() : "";
      if (!announcement || announcement.length > 160 || /[\r\n]/.test(announcement)) {
        send(ws, { type: "error", error: "invalid_announcement" });
        return;
      }
      if (!writeConsole("say " + announcement)) send(ws, { type: "error", error: "bds_console_unavailable" });
      else send(ws, { type: "announcement_sent" });
      return;
    }

    send(ws, { type: "error", error: "unsupported_message_type" });
  });

  ws.on("close", () => clearTimeout(authTimer));
});

server.listen(PORT, HOST, () => {
  console.log(`RELAY bridge listening on http://${HOST}:${PORT} (place behind TLS/WSS proxy)`);
});
