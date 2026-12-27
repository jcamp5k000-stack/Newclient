package com.bedrock.wareclient;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.widget.Toast;
import java.net.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class LocalRelayService extends Service {
    public static final String ACTION_START="com.bedrock.relay.START";
    public static final String ACTION_STOP="com.bedrock.relay.STOP";
    public static final String EXTRA_HOST="host";
    public static final String EXTRA_PORT="port";
    private final AtomicBoolean running=new AtomicBoolean(false);
    private Thread worker;
    private DatagramSocket socket;

    @Override public int onStartCommand(Intent intent,int flags,int startId) {
        if(intent!=null && ACTION_STOP.equals(intent.getAction())) { stopRelay(); stopSelf(); return START_NOT_STICKY; }
        if(intent!=null && ACTION_START.equals(intent.getAction())) {
            String host=intent.getStringExtra(EXTRA_HOST);
            int port=intent.getIntExtra(EXTRA_PORT,19132);
            stopRelay();
            try {
                InetAddress target=InetAddress.getByName(host);
                if(port<1 || port>65535) throw new IllegalArgumentException("Invalid server port");
                startRelay(target,port);
                Toast.makeText(this,"Local relay listening on 127.0.0.1:19132",Toast.LENGTH_LONG).show();
            } catch(Exception e) {
                Toast.makeText(this,"Relay could not start: "+e.getMessage(),Toast.LENGTH_LONG).show();
                stopSelf();
            }
        }
        return START_NOT_STICKY;
    }

    private void startRelay(InetAddress target,int targetPort) throws Exception {
        socket=new DatagramSocket(null);
        socket.setReuseAddress(true);
        socket.bind(new InetSocketAddress("0.0.0.0",19132));
        socket.setSoTimeout(1000);
        running.set(true);
        worker=new Thread(()->{
            byte[] buffer=new byte[65507];
            InetSocketAddress client=null;
            while(running.get()) {
                try {
                    DatagramPacket packet=new DatagramPacket(buffer,buffer.length);
                    socket.receive(packet);
                    InetAddress source=packet.getAddress();
                    int sourcePort=packet.getPort();
                    byte[] data=new byte[packet.getLength()];
                    System.arraycopy(packet.getData(),packet.getOffset(),data,0,data.length);
                    if(source.equals(target) && sourcePort==targetPort) {
                        if(client!=null) socket.send(new DatagramPacket(data,data.length,client));
                    } else {
                        client=new InetSocketAddress(source,sourcePort);
                        socket.send(new DatagramPacket(data,data.length,target,targetPort));
                    }
                } catch(SocketTimeoutException ignored) {
                } catch(Exception e) {
                    if(running.get()) android.util.Log.e("RelayUDP","Forwarding error",e);
                }
            }
        },"Relay-UDP");
        worker.start();
    }

    private void stopRelay() {
        running.set(false);
        if(socket!=null){socket.close();socket=null;}
        if(worker!=null){worker.interrupt();worker=null;}
    }
    @Override public void onDestroy(){stopRelay();super.onDestroy();}
    @Override public IBinder onBind(Intent intent){return null;}
}
