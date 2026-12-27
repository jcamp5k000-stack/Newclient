package com.bedrock.wareclient;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.*;
import android.view.View;
import android.provider.Settings;
import android.os.Build;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(19, 10, 32);
    private final int panel = Color.rgb(40, 23, 61);
    private final int purple = Color.rgb(177, 111, 255);
    private final int muted = Color.rgb(190, 171, 211);
    private LinearLayout content, nav;
    private SharedPreferences prefs;
    private final String[] tabs = {"Home", "Features", "Device", "Settings", "Spotify"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("violet_settings", MODE_PRIVATE);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        buildShell();
        showTab("Home");
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(1); return l; }

    private void buildShell() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(0); root.setBackgroundColor(bg);
        ScrollView sidebar = new ScrollView(this); sidebar.setBackgroundColor(Color.rgb(29, 16, 45));
        root.addView(sidebar, new LinearLayout.LayoutParams(dp(116), -1));
        nav = column(); nav.setPadding(dp(8), dp(20), dp(8), dp(16)); sidebar.addView(nav);
        TextView brand = label("VIOLET", 20, Color.WHITE, true); brand.setPadding(dp(5), 0, 0, 0); nav.addView(brand);
        TextView sub = label("BEDROCK CLIENT", 8, purple, true); sub.setPadding(dp(5), dp(2), 0, dp(22)); nav.addView(sub);
        LinearLayout main = column(); main.setPadding(dp(15), dp(22), dp(15), dp(15));
        root.addView(main, new LinearLayout.LayoutParams(0, -1, 1));
        TextView top = label("VIOLET CLIENT  /  MOBILE", 10, muted, true); main.addView(top);
        View divider = new View(this); divider.setBackgroundColor(Color.rgb(79, 53, 103));
        LinearLayout.LayoutParams divp = new LinearLayout.LayoutParams(-1, dp(1)); divp.setMargins(0, dp(13), 0, dp(16)); main.addView(divider, divp);
        ScrollView page = new ScrollView(this); page.setFillViewport(true); content = column(); page.addView(content);
        main.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));
        for (String tab : tabs) {
            TextView item = label(icon(tab) + "  " + tab, 12, muted, true);
            item.setGravity(Gravity.CENTER_VERTICAL); item.setPadding(dp(9), dp(13), dp(4), dp(13));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(45)); p.bottomMargin = dp(5); nav.addView(item, p);
            item.setTag(tab); item.setOnClickListener(v -> showTab(tab));
        }
        setContentView(root);
    }

    private String icon(String s) {
        switch (s) { case "Home": return "⌂"; case "Features": return "✦"; case "Device": return "◉";
            case "Settings": return "⚙"; default: return "♫"; }
    }

    private void showTab(String tab) {
        for (int i=0;i<nav.getChildCount();i++) {
            View v=nav.getChildAt(i); if (tab.equals(v.getTag())) { v.setBackground(shape(Color.rgb(103,57,150),10)); ((TextView)v).setTextColor(Color.WHITE); }
            else if (v.getTag()!=null) { v.setBackgroundColor(Color.TRANSPARENT); ((TextView)v).setTextColor(muted); }
        }
        content.removeAllViews();
        TextView title=label(tab,26,Color.WHITE,true); content.addView(title);
        TextView intro=label(tab.equals("Home") ? "Your Bedrock companion, in one place." :
            tab.equals("Features") ? "Useful controls for the Violet app." :
            tab.equals("Device") ? "Live information from this Android device." :
            tab.equals("Settings") ? "Your preferences are saved on this device." :
            "Music while you play.",12,muted,false);
        LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2); ip.setMargins(0,dp(7),0,dp(20)); content.addView(intro,ip);

        if (tab.equals("Home")) {
            card("WELCOME TO VIOLET", "A lightweight companion interface for Minecraft Bedrock on Android.", null, null);
            card("MINECRAFT", minecraftStatus(), "LAUNCH MINECRAFT", this::launchMinecraft);
            card("FLOATING CLIENT", "Show the Violet quick panel over Minecraft. Android will ask you to allow display-over-other-apps access.", "ENABLE FLOATING GUI", this::enableFloatingGui);
            card("QUICK ACCESS", "Open Android's app settings for Minecraft if you need to manage permissions or storage.", "MINECRAFT APP SETTINGS", this::minecraftSettings);
        } else if (tab.equals("Features")) {
            card("APP EXPERIENCE", "These switches change Violet itself. They do not modify Minecraft or provide in-game cheats.", null, null);
            addToggle("Keep screen awake", "Prevent the display from sleeping while Violet is open.", "keep_awake", false);
            addToggle("Compact interface", "Use tighter spacing throughout the client.", "compact", false);
            addToggle("Haptic feedback", "Vibrate lightly when you use Violet controls.", "haptics", true);
        } else if (tab.equals("Device")) {
            card("MINECRAFT BEDROCK", minecraftStatus(), "LAUNCH MINECRAFT", this::launchMinecraft);
            card("ANDROID", "Android " + android.os.Build.VERSION.RELEASE + " (API " + android.os.Build.VERSION.SDK_INT + ")\nDevice: " + android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL, null, null);
            card("VIOLET CLIENT", "Version 1.1 • Android companion build", null, null);
        } else if (tab.equals("Settings")) {
            addToggle("Keep screen awake", "Keep the screen on while this app is open.", "keep_awake", false);
            addToggle("Reduce motion", "Disable the app's optional animated transitions.", "reduce_motion", false);
            card("RESET PREFERENCES", "Restore Violet's app preferences to their defaults.", "RESET SETTINGS", () -> {
                prefs.edit().clear().apply(); showTab("Settings"); Toast.makeText(this,"Settings reset",Toast.LENGTH_SHORT).show();
            });
        } else {
            card("SPOTIFY", "Open the official Spotify app, or use Spotify Web if it is not installed.", "OPEN SPOTIFY", this::launchSpotify);
        }
    }

    private String minecraftStatus() {
        try {
            PackageInfo p=getPackageManager().getPackageInfo("com.mojang.minecraftpe",0);
            return "Minecraft Bedrock is installed. Version " + p.versionName + ".";
        } catch (Exception e) { return "Minecraft Bedrock was not found on this device."; }
    }

    private void addToggle(String title, String description, String key, boolean defaultValue) {
        LinearLayout c=column(); c.setPadding(dp(14),dp(13),dp(14),dp(13)); c.setBackground(shape(panel,14));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.bottomMargin=dp(10); content.addView(c,cp);
        LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); c.addView(row);
        TextView name=label(title,14,Color.WHITE,true); row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
        Switch sw=new Switch(this); sw.setButtonTintList(null); sw.setChecked(prefs.getBoolean(key,defaultValue)); row.addView(sw);
        TextView desc=label(description,11,muted,false); LinearLayout.LayoutParams d=new LinearLayout.LayoutParams(-1,-2); d.topMargin=dp(5); c.addView(desc,d);
        sw.setOnCheckedChangeListener((button,checked)->{
            prefs.edit().putBoolean(key,checked).apply();
            if (key.equals("keep_awake")) {
                if (checked) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            if (prefs.getBoolean("haptics",true)) sw.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK);
            Toast.makeText(this,title + (checked ? " on" : " off"),Toast.LENGTH_SHORT).show();
        });
    }

    private void card(String heading,String description,String action,Runnable click) {
        LinearLayout c=column(); c.setPadding(dp(15),dp(15),dp(15),dp(15)); c.setBackground(shape(panel,15));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2); cp.bottomMargin=dp(12); content.addView(c,cp);
        TextView h=label(heading,11,purple,true); c.addView(h);
        TextView d=label(description,13,Color.rgb(237,226,248),false); d.setLineSpacing(dp(3),1f);
        LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(-1,-2); dlp.topMargin=dp(8); c.addView(d,dlp);
        if(action!=null) {
            TextView b=label(action+"   →",11,Color.WHITE,true); b.setGravity(Gravity.CENTER); b.setPadding(dp(12),dp(12),dp(12),dp(12)); b.setBackground(shape(purple,10));
            LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2); bp.topMargin=dp(14); c.addView(b,bp);
            b.setOnClickListener(v->{ if(prefs.getBoolean("haptics",true)) v.performHapticFeedback(android.view.HapticFeedbackConstants.CONTEXT_CLICK); click.run(); });
        }
    }

    private void enableFloatingGui() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            Toast.makeText(this, "Allow Violet Client to display over other apps, then return and tap Enable again.", Toast.LENGTH_LONG).show();
            return;
        }
        startService(new Intent(this, FloatingClientService.class));
        Toast.makeText(this, "Floating Violet button enabled.", Toast.LENGTH_SHORT).show();
    }

    private void launchMinecraft() {
        Intent i=getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
        if(i==null) Toast.makeText(this,"Minecraft Bedrock is not installed.",Toast.LENGTH_LONG).show(); else startActivity(i);
    }
    private void minecraftSettings() {
        try { startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,Uri.parse("package:com.mojang.minecraftpe"))); }
        catch(Exception e) { Toast.makeText(this,"Could not open app settings.",Toast.LENGTH_SHORT).show(); }
    }
    private void launchSpotify() {
        Intent i=getPackageManager().getLaunchIntentForPackage("com.spotify.music");
        if(i!=null) startActivity(i); else startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://open.spotify.com/")));
    }
}
