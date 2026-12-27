package com.bedrock.wareclient;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int bg=Color.rgb(12,13,19), surface=Color.rgb(23,25,35), purple=Color.rgb(151,105,255), text=Color.WHITE, muted=Color.rgb(166,171,190);
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        render();
    }

    private void render(){
        LinearLayout root=column();
        root.setPadding(dp(20),dp(22),dp(20),dp(16));
        root.setBackgroundColor(bg);

        LinearLayout header=new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark=label("R",19,Color.WHITE,true);
        mark.setGravity(Gravity.CENTER);
        mark.setBackground(shape(purple,12));
        header.addView(mark,new LinearLayout.LayoutParams(dp(42),dp(42)));

        LinearLayout titles=column();
        titles.setPadding(dp(11),0,0,0);
        titles.addView(label("RELAY",19,text,true));
        titles.addView(label("BEDROCK SERVER CONNECTION",9,muted,true));
        header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(header);

        TextView intro=label("Connect Minecraft Bedrock to your configured server through the local Relay.",13,muted,false);
        intro.setPadding(0,dp(22),0,dp(18));
        root.addView(intro);

        ScrollView scroll=new ScrollView(this);
        LinearLayout body=column();
        scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        relayCard(body);
        setContentView(root);
    }

    private void relayCard(LinearLayout parent){
        LinearLayout c=column();
        c.setPadding(dp(16),dp(16),dp(16),dp(16));
        c.setBackground(shape(surface,16));
        parent.addView(c,new LinearLayout.LayoutParams(-1,-2));

        c.addView(label("LOCAL BEDROCK RELAY",11,purple,true));
        TextView d=label("Enter the destination server address and UDP port, then start Relay. In Minecraft, add a server with address 127.0.0.1 and port 19132.",13,text,false);
        d.setPadding(0,dp(8),0,dp(12));
        d.setLineSpacing(dp(3),1f);
        c.addView(d);

        EditText host=new EditText(this);
        host.setSingleLine(true);
        host.setTextColor(Color.WHITE);
        host.setHintTextColor(muted);
        host.setHint("Destination server IP or hostname");
        host.setTextSize(13);
        host.setPadding(dp(12),0,dp(12),0);
        host.setBackground(shape(Color.rgb(35,37,50),9));
        c.addView(host,new LinearLayout.LayoutParams(-1,dp(46)));

        EditText port=new EditText(this);
        port.setSingleLine(true);
        port.setInputType(2);
        port.setText("19132");
        port.setTextColor(Color.WHITE);
        port.setHintTextColor(muted);
        port.setHint("Destination UDP port");
        port.setTextSize(13);
        port.setPadding(dp(12),0,dp(12),0);
        port.setBackground(shape(Color.rgb(35,37,50),9));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,dp(46));
        pp.topMargin=dp(8);
        c.addView(port,pp);

        TextView start=label("START RELAY",11,Color.WHITE,true);
        start.setGravity(Gravity.CENTER);
        start.setBackground(shape(purple,10));
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(44));
        sp.topMargin=dp(12);
        c.addView(start,sp);
        start.setOnClickListener(v->{
            String h=host.getText().toString().trim();
            if(h.isEmpty()){host.setError("Enter the destination server");return;}
            int p;
            try{
                p=Integer.parseInt(port.getText().toString().trim());
                if(p<1||p>65535)throw new NumberFormatException();
            }catch(Exception e){port.setError("Enter a port from 1 to 65535");return;}
            Intent i=new Intent(this,LocalRelayService.class);
            i.setAction(LocalRelayService.ACTION_START);
            i.putExtra(LocalRelayService.EXTRA_HOST,h);
            i.putExtra(LocalRelayService.EXTRA_PORT,p);
            startService(i);
        });

        TextView stop=label("STOP RELAY",11,muted,true);
        stop.setGravity(Gravity.CENTER);
        stop.setBackground(shape(Color.rgb(42,43,56),10));
        LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-1,dp(42));
        tp.topMargin=dp(8);
        c.addView(stop,tp);
        stop.setOnClickListener(v->{
            Intent i=new Intent(this,LocalRelayService.class);
            i.setAction(LocalRelayService.ACTION_STOP);
            startService(i);
            Toast.makeText(this,"Relay stopped.",Toast.LENGTH_SHORT).show();
        });
    }
}
