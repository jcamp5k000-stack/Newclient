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
import android.view.WindowManager;
import android.widget.*;
import android.view.View;

public class MainActivity extends Activity {
    private final int bg=Color.rgb(14,10,24), panel=Color.rgb(34,24,52), purple=Color.rgb(171,112,255), muted=Color.rgb(190,178,210);
    private LinearLayout content,nav;
    private final String[] tabs={"Home","Client","Settings","Spotify"};

    @Override public void onCreate(Bundle state){super.onCreate(state);getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);buildShell();showTab("Home");}
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView label(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private void buildShell(){
        LinearLayout root=new LinearLayout(this);root.setBackgroundColor(bg);
        ScrollView side=new ScrollView(this);side.setBackgroundColor(Color.rgb(23,16,36));root.addView(side,new LinearLayout.LayoutParams(dp(112),-1));
        nav=column();nav.setPadding(dp(7),dp(22),dp(7),dp(14));side.addView(nav);
        TextView brand=label("AURA",20,Color.WHITE,true);brand.setPadding(dp(5),0,0,0);nav.addView(brand);
        TextView sub=label("MCPE CLIENT",8,purple,true);sub.setPadding(dp(5),dp(3),0,dp(22));nav.addView(sub);
        LinearLayout main=column();main.setPadding(dp(14),dp(22),dp(14),dp(14));root.addView(main,new LinearLayout.LayoutParams(0,-1,1));
        main.addView(label("AURA  /  BEDROCK",10,muted,true));
        View line=new View(this);line.setBackgroundColor(Color.rgb(73,55,94));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.setMargins(0,dp(14),0,dp(16));main.addView(line,lp);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);content=column();scroll.addView(content);main.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        for(String tab:tabs){TextView item=label(icon(tab)+"  "+tab,12,muted,true);item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(dp(8),dp(13),dp(3),dp(13));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(44));p.bottomMargin=dp(5);nav.addView(item,p);item.setTag(tab);item.setOnClickListener(v->showTab(tab));}
        // Spotify is intentionally the last, separate navigation tab.
        setContentView(root);
    }
    private String icon(String s){switch(s){case "Home":return "⌂";case "Client":return "◈";case "Settings":return "⚙";default:return "♫";}}
    private void showTab(String tab){
        for(int i=0;i<nav.getChildCount();i++){View v=nav.getChildAt(i);if(tab.equals(v.getTag())){v.setBackground(shape(Color.rgb(91,57,132),10));((TextView)v).setTextColor(Color.WHITE);}else if(v.getTag()!=null){v.setBackgroundColor(Color.TRANSPARENT);((TextView)v).setTextColor(muted);}}
        content.removeAllViews();content.addView(label(tab,25,Color.WHITE,true));
        TextView intro=label(tab.equals("Home")?"A clean floating companion for Minecraft Bedrock.":tab.equals("Client")?"Open the Aura panel over Minecraft.":tab.equals("Settings")?"Overlay and app preferences.":"Your music, in its own space.",12,muted,false);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2);ip.setMargins(0,dp(7),0,dp(19));content.addView(intro,ip);
        if(tab.equals("Home")){
            card("WELCOME TO AURA","A lightweight purple Bedrock companion. No modules, no cheats, just the floating interface and Spotify.",null,null);
            card("MINECRAFT",minecraftStatus(),"LAUNCH MINECRAFT",this::launchMinecraft);
            card("FLOATING GUI","Allow display-over-other-apps, then open Minecraft. Tap the Aura bubble to show the panel.", "ENABLE AURA OVERLAY",this::enableOverlay);
        }else if(tab.equals("Client")){
            card("AURA FLOATING PANEL","The panel sits above Minecraft as an Android overlay. It does not inject code into or modify Minecraft.", "ENABLE FLOATING PANEL",this::enableOverlay);
            card("HOW TO USE","1. Enable the overlay permission.\n2. Launch Minecraft.\n3. Tap the purple Aura bubble to open or close the GUI.",null,null);
        }else if(tab.equals("Settings")){
            card("OVERLAY PERMISSION","Android controls whether Aura can appear above other apps.","OPEN OVERLAY SETTINGS",this::enableOverlay);
            card("APP INFO","Aura MCPE • Android companion interface • Android 6.0 and newer.",null,null);
        }else{
            card("SPOTIFY","Open Spotify in its own Aura tab. Playback controls are provided by the official Spotify app.", "OPEN SPOTIFY",this::launchSpotify);
            card("SPOTIFY WEB","If Spotify is not installed, open the web player in your browser.","OPEN WEB PLAYER",()->{Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse("https://open.spotify.com/"));startActivity(i);});
        }
    }
    private String minecraftStatus(){try{PackageInfo p=getPackageManager().getPackageInfo("com.mojang.minecraftpe",0);return "Minecraft Bedrock detected • "+p.versionName;}catch(Exception e){return "Minecraft Bedrock is not installed on this device.";}}
    private void card(String h,String d,String action,Runnable click){
        LinearLayout c=column();c.setPadding(dp(14),dp(14),dp(14),dp(14));c.setBackground(shape(panel,15));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(11);content.addView(c,cp);
        c.addView(label(h,11,purple,true));TextView desc=label(d,13,Color.rgb(235,226,246),false);desc.setLineSpacing(dp(3),1f);LinearLayout.LayoutParams dl=new LinearLayout.LayoutParams(-1,-2);dl.topMargin=dp(8);c.addView(desc,dl);
        if(action!=null){TextView b=label(action+"   →",11,Color.WHITE,true);b.setGravity(Gravity.CENTER);b.setPadding(dp(10),dp(12),dp(10),dp(12));b.setBackground(shape(purple,10));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.topMargin=dp(13);c.addView(b,bp);b.setOnClickListener(v->click.run());}
    }
    private void enableOverlay(){if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));Toast.makeText(this,"Allow Aura to display over other apps, then return and tap Enable again.",Toast.LENGTH_LONG).show();return;}startService(new Intent(this,FloatingClientService.class));Toast.makeText(this,"Aura floating panel started.",Toast.LENGTH_SHORT).show();}
    private void launchMinecraft(){Intent i=getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");if(i==null)Toast.makeText(this,"Minecraft Bedrock is not installed.",Toast.LENGTH_LONG).show();else{startService(new Intent(this,FloatingClientService.class));startActivity(i);}}
    private void launchSpotify(){Intent i=getPackageManager().getLaunchIntentForPackage("com.spotify.music");if(i!=null)startActivity(i);else startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://open.spotify.com/")));}
}