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
 * Local UDP forwarder for Bedrock/RakNet.
 * Minecraft connects to 127.0.0.1:19132. A separate outbound socket
 * forwards packets to the configured remote Bedrock server.
 */
public class LocalRelayService extends Service {
    public static final String ACTION_START = "com.bedrock.relay.START";
    public static final String ACTION_STOP = "com.bedrock.relay.STOP";
    public static final String EXTRA_HOST = "host";
    public static final String EXTRA_PORT = "port";
    private static final int LOCAL_PORT = 19132;
    private static final String TAG = "RelayUDP";

    private final AtomicBoolean running = new AtomicBoolean(false);
    private volatile DatagramSocket localSocket;
    private volatile DatagramSocket remoteSocket;
    private volatile Thread clientThread;
    private volatile Thread serverThread;
    private volatile InetAddress targetAddress;
    private volatile int targetPort;
    private volatile SocketAddress clientAddress;

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopRelay();
            stopSelf();
            return START_NOT_STICKY;
        }
        if (intent == null || !ACTION_START.equals(intent.getAction())) return START_NOT_STICKY;

        String host = intent.getStringExtra(EXTRA_HOST);
        int port = intent.getIntExtra(EXTRA_PORT, 19132);
        stopRelay();
        try {
            if (host == null || host.trim().isEmpty()) throw new IllegalArgumentException("Enter a destination server IP or hostname.");
            if (port < 1 || port > 65535) throw new IllegalArgumentException("Port must be between 1 and 65535.");
            targetAddress = InetAddress.getByName(host.trim());
            targetPort = port;
            startRelay();
            Toast.makeText(this, "Relay listening at 127.0.0.1:19132", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Log.e(TAG, "Unable to start relay", e);
            Toast.makeText(this, "Relay could not start: " + e.getMessage(), Toast.LENGTH_LONG).show();
            stopRelay();
            stopSelf();
        }
        return START_NOT_STICKY;
    }

    private void startRelay() throws Exception {
        DatagramSocket local = new DatagramSocket(null);
        local.setReuseAddress(false);
        local.bind(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), LOCAL_PORT));
        local.setSoTimeout(1000);

        DatagramSocket remote = new DatagramSocket();
        remote.setSoTimeout(1000);
        localSocket = local;
        remoteSocket = remote;
        running.set(true);

        clientThread = new Thread(() -> {
            byte[] buffer = new byte[65507];
            while (running.get()) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    local.receive(packet);
                    clientAddress = packet.getSocketAddress();
                    DatagramPacket forwarded = new DatagramPacket(
                            packet.getData(), packet.getOffset(), packet.getLength(),
                            targetAddress, targetPort);
                    remote.send(forwarded);
                } catch (SocketTimeoutException ignored) {
                } catch (Exception e) {
                    if (running.get()) Log.e(TAG, "Client-to-server forwarding failed", e);
                }
            }
        }, "Relay-Client-To-Server");

        serverThread = new Thread(() -> {
            byte[] buffer = new byte[65507];
            while (running.get()) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    remote.receive(packet);
                    SocketAddress client = clientAddress;
                    if (client != null) {
                        DatagramPacket returned = new DatagramPacket(
                                packet.getData(), packet.getOffset(), packet.getLength(), client);
                        local.send(returned);
                    }
                } catch (SocketTimeoutException ignored) {
                } catch (Exception e) {
                    if (running.get()) Log.e(TAG, "Server-to-client forwarding failed", e);
                }
            }
        }, "Relay-Server-To-Client");

        clientThread.start();
        serverThread.start();
        Log.i(TAG, "Listening 127.0.0.1:" + LOCAL_PORT + " -> "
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
        Thread a = clientThread;
        Thread b = serverThread;
        clientThread = null;
        serverThread = null;
        if (a != null) a.interrupt();
        if (b != null) b.interrupt();
        clientAddress = null;
    }

    @Override public void onDestroy() {
        stopRelay();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
