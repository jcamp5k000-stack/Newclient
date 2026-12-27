package com.bedrock.wareclient;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private final int bg=Color.rgb(12,13,19), surface=Color.rgb(23,25,35), purple=Color.rgb(151,105,255), text=Color.WHITE, muted=Color.rgb(166,171,190);
    private LinearLayout content;
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);render();}
    private void render(){
        LinearLayout root=column();root.setPadding(dp(20),dp(22),dp(20),dp(16));root.setBackgroundColor(bg);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark=label("R",19,Color.WHITE,true);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(purple,12));header.addView(mark,new LinearLayout.LayoutParams(dp(42),dp(42)));
        LinearLayout titles=column();titles.setPadding(dp(11),0,0,0);titles.addView(label("RELAY",19,text,true));titles.addView(label("BEDROCK COMPANION",9,muted,true));header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(header);
        TextView status=label("A cleaner companion interface for Minecraft Bedrock.",13,muted,false);status.setPadding(0,dp(22),0,dp(18));root.addView(status);
        ScrollView scroll=new ScrollView(this);content=column();scroll.addView(content);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        card("FLOATING INTERFACE","Open the compact Relay control panel above Minecraft. The panel includes a clear close control and can be reopened from its floating button.","ENABLE OVERLAY",this::enableOverlay);
        card("MINECRAFT BEDROCK",minecraftStatus(),"LAUNCH MINECRAFT",this::launchMinecraft);
        card("SPOTIFY","Spotify is kept separate from the client interface. Relay opens the official app or web player.","OPEN SPOTIFY",this::launchSpotify);
        card("ABOUT RELAY","A lightweight Android companion UI. It does not inject into, patch, or modify Minecraft.","APP DETAILS",()->{Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:"+getPackageName()));startActivity(i);});
        setContentView(root);
    }
    private void card(String heading,String description,String action,Runnable callback){
        LinearLayout c=column();c.setPadding(dp(16),dp(16),dp(16),dp(16));c.setBackground(shape(surface,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(12);content.addView(c,p);
        c.addView(label(heading,11,purple,true));TextView d=label(description,13,text,false);d.setLineSpacing(dp(3),1f);LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(-1,-2);dp.topMargin=dp(8);c.addView(d,dp);
        TextView b=label(action+"   →",11,Color.WHITE,true);b.setGravity(Gravity.CENTER);b.setBackground(shape(purple,10));b.setPadding(dp(10),dp(13),dp(10),dp(13));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.topMargin=dp(14);c.addView(b,bp);b.setOnClickListener(v->callback.run());
    }
    private String minecraftStatus(){try{PackageInfo p=getPackageManager().getPackageInfo("com.mojang.minecraftpe",0);return "Minecraft detected • version "+p.versionName;}catch(Exception e){return "Minecraft Bedrock is not currently detected on this device.";} }
    private void enableOverlay(){if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));Toast.makeText(this,"Allow display over other apps, then return to Relay and tap Enable Overlay.",Toast.LENGTH_LONG).show();return;}startService(new Intent(this,FloatingClientService.class));Toast.makeText(this,"Relay floating button is ready.",Toast.LENGTH_SHORT).show();}
    private void launchMinecraft(){Intent i=getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");if(i==null){Toast.makeText(this,"Minecraft Bedrock is not installed.",Toast.LENGTH_LONG).show();return;}if(Build.VERSION.SDK_INT>=23&&Settings.canDrawOverlays(this))startService(new Intent(this,FloatingClientService.class));startActivity(i);}
    private void launchSpotify(){Intent i=getPackageManager().getLaunchIntentForPackage("com.spotify.music");if(i!=null)startActivity(i);else startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://open.spotify.com/")));}
}