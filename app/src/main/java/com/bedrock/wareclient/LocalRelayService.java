package com.bedrock.wareclient;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;
import android.widget.Toast;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * UDP forwarder for Minecraft Bedrock/RakNet.
 * Minecraft connects to 127.0.0.1:19132; this service forwards traffic
 * through one UDP socket connected to the configured remote endpoint.
 */
public class LocalRelayService extends Service {
    public static final String ACTION_START = "com.bedrock.relay.START";
    public static final String ACTION_STOP = "com.bedrock.relay.STOP";
    public static final String EXTRA_HOST = "host";
    public static final String EXTRA_PORT = "port";

    private static final int LOCAL_PORT = 19132;
    private static final String TAG = "MyClientUDP";

    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile DatagramSocket localSocket;
    private volatile DatagramSocket remoteSocket;
    private volatile Thread clientThread;
    private volatile Thread serverThread;
    private volatile SocketAddress clientAddress;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopRelay();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (intent == null || !ACTION_START.equals(intent.getAction())) {
            return START_NOT_STICKY;
        }

        stopRelay();
        try {
            String host = intent.getStringExtra(EXTRA_HOST);
            int port = intent.getIntExtra(EXTRA_PORT, 19132);
            if (host == null || host.trim().isEmpty()) {
                throw new IllegalArgumentException("Enter a destination server IP or hostname.");
            }
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port must be between 1 and 65535.");
            }

            InetAddress address = InetAddress.getByName(host.trim());
            startRelay(address, port);
            Toast.makeText(this, "MyClient relay ready: 127.0.0.1:19132", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Unable to start relay", e);
            Toast.makeText(this, "Relay could not start: " + e.getMessage(), Toast.LENGTH_LONG).show();
            stopRelay();
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private void startRelay(InetAddress targetAddress, int targetPort) throws Exception {
        DatagramSocket local = new DatagramSocket(null);
        local.setReuseAddress(false);
        // Wildcard binding accepts IPv4 loopback traffic regardless of the
        // interface Android chooses for the local client socket.
        local.bind(new InetSocketAddress(LOCAL_PORT));
        local.setSoTimeout(1000);

        DatagramSocket remote = new DatagramSocket();
        remote.connect(targetAddress, targetPort);
        remote.setSoTimeout(1000);

        localSocket = local;
        remoteSocket = remote;
        clientAddress = null;
        running.set(true);

        clientThread = new Thread(() -> {
            byte[] buffer = new byte[65507];
            long forwardedPackets = 0;
            while (running.get()) {
                try {
                    DatagramPacket incoming = new DatagramPacket(buffer, buffer.length);
                    local.receive(incoming);
                    clientAddress = incoming.getSocketAddress();

                    // A connected UDP socket supplies the destination itself.
                    // This avoids packet-address mismatches and restricts replies
                    // to the configured Bedrock server endpoint.
                    DatagramPacket outgoing = new DatagramPacket(
                            incoming.getData(), incoming.getOffset(), incoming.getLength());
                    remote.send(outgoing);
                    forwardedPackets++;
                    if (forwardedPackets == 1 || forwardedPackets % 50 == 0) {
                        Log.i(TAG, "Forwarded client packet #" + forwardedPackets
                                + " (" + incoming.getLength() + " bytes)");
                    }
                } catch (SocketTimeoutException ignored) {
                } catch (Exception e) {
                    if (running.get()) Log.e(TAG, "Client-to-server forwarding failed", e);
                }
            }
        }, "MyClient-Client-To-Server");

        serverThread = new Thread(() -> {
            byte[] buffer = new byte[65507];
            long returnedPackets = 0;
            while (running.get()) {
                try {
                    DatagramPacket incoming = new DatagramPacket(buffer, buffer.length);
                    remote.receive(incoming);
                    SocketAddress client = clientAddress;
                    if (client != null) {
                        DatagramPacket returned = new DatagramPacket(
                                incoming.getData(), incoming.getOffset(),
                                incoming.getLength(), client);
                        local.send(returned);
                        returnedPackets++;
                        if (returnedPackets == 1 || returnedPackets % 50 == 0) {
                            Log.i(TAG, "Returned server packet #" + returnedPackets
                                    + " (" + incoming.getLength() + " bytes)");
                        }
                    }
                } catch (SocketTimeoutException ignored) {
                } catch (Exception e) {
                    if (running.get()) Log.e(TAG, "Server-to-client forwarding failed", e);
                }
            }
        }, "MyClient-Server-To-Client");

        clientThread.start();
        serverThread.start();
        Log.i(TAG, "Relay active: 0.0.0.0:" + LOCAL_PORT + " -> "
                + targetAddress.getHostAddress() + ":" + targetPort);
    }

    private void stopRelay() {
        running.set(false);
        DatagramSocket local = localSocket;
        DatagramSocket remote = remoteSocket;
        localSocket = null;
        remoteSocket = null;
        if (local != null) local.close();
        if (remote != null) remote.close();

        Thread client = clientThread;
        Thread server = serverThread;
        clientThread = null;
        serverThread = null;
        if (client != null) client.interrupt();
        if (server != null) server.interrupt();
        clientAddress = null;
    }

    @Override
    public void onDestroy() {
        stopRelay();
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
