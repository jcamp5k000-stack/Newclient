package com.bedrock.wareclient;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(25, 12, 43);
    private final int panel = Color.rgb(48, 24, 78);
    private final int purple = Color.rgb(181, 112, 255);
    private final int muted = Color.rgb(196, 174, 220);
    private LinearLayout content;
    private LinearLayout nav;
    private String active = "Home";

    private final String[] tabs = {"Home", "Combat", "Movement", "Player", "Render", "World", "Misc", "Spotify"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildShell();
        showTab("Home");
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private void buildShell() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setBackgroundColor(bg);

        ScrollView sideScroll = new ScrollView(this);
        sideScroll.setFillViewport(true);
        sideScroll.setBackgroundColor(Color.rgb(35, 17, 59));
        LinearLayout.LayoutParams sideParams = lp(dp(112), -1);
        root.addView(sideScroll, sideParams);

        nav = column();
        nav.setPadding(dp(8), dp(18), dp(8), dp(14));
        sideScroll.addView(nav);

        LinearLayout main = column();
        main.setPadding(dp(14), dp(20), dp(14), dp(16));
        root.addView(main, new LinearLayout.LayoutParams(0, -1, 1));

        LinearLayout brand = column();
        brand.setPadding(dp(5), 0, 0, dp(18));
        TextView logo = text("WARE", 20, Color.WHITE, true);
        brand.addView(logo);
        TextView sub = text("BEDROCK CLIENT", 8, purple, true);
        brand.addView(sub);
        nav.addView(brand);

        for (String tab : tabs) {
            TextView item = text(iconFor(tab) + "  " + tab, 12, muted, true);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(8), dp(13), dp(4), dp(13));
            LinearLayout.LayoutParams p = lp(-1, dp(44));
            p.bottomMargin = dp(4);
            nav.addView(item, p);
            item.setOnClickListener(v -> showTab(tab));
            item.setTag(tab);
        }

        TextView header = text("WARE CLIENT", 10, muted, true);
        header.setLetterSpacing(0.12f);
        main.addView(header);
        View line = new View(this);
        line.setBackgroundColor(Color.rgb(91, 57, 125));
        LinearLayout.LayoutParams lineP = lp(-1, dp(1));
        lineP.topMargin = dp(12);
        lineP.bottomMargin = dp(16);
        main.addView(line, lineP);

        content = column();
        ScrollView page = new ScrollView(this);
        page.setFillViewport(true);
        page.addView(content);
        main.addView(page, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private String iconFor(String tab) {
        switch(tab) {
            case "Home": return "⌂";
            case "Combat": return "✦";
            case "Movement": return "↗";
            case "Player": return "◉";
            case "Render": return "◈";
            case "World": return "▦";
            case "Misc": return "⚙";
            default: return "♫";
        }
    }

    private void showTab(String tab) {
        active = tab;
        for (int i = 0; i < nav.getChildCount(); i++) {
            View v = nav.getChildAt(i);
            if (tab.equals(v.getTag())) {
                v.setBackground(shape(Color.rgb(103, 52, 153), dp(10)));
                ((TextView)v).setTextColor(Color.WHITE);
            } else if (v.getTag() != null) {
                v.setBackgroundColor(Color.TRANSPARENT);
                ((TextView)v).setTextColor(muted);
            }
        }
        content.removeAllViews();
        TextView title = text(tab, 25, Color.WHITE, true);
        content.addView(title);
        TextView hint = text(tab.equals("Spotify") ? "Your music, one tap away." :
                tab.equals("Home") ? "A clean control center for Minecraft Bedrock." :
                "Category layout ready. No modules have been added.", 12, muted, false);
        LinearLayout.LayoutParams hp = lp(-1, -2);
        hp.topMargin = dp(7);
        hp.bottomMargin = dp(20);
        content.addView(hint, hp);

        if (tab.equals("Home")) {
            addCard("MINECRAFT BEDROCK", "Open the Minecraft app installed on this device.", "LAUNCH MINECRAFT", this::launchMinecraft);
            addCard("CLIENT STATUS", "Interface ready • Module slots are intentionally empty.", null, null);
            addCard("VERSION", "Built as a companion interface for the latest Bedrock version installed on your phone.", null, null);
        } else if (tab.equals("Spotify")) {
            addCard("SPOTIFY", "Open Spotify to listen while you play. Spotify must be installed for the app shortcut.", "OPEN SPOTIFY", this::launchSpotify);
            addCard("INTEGRATION", "This is a shortcut tab; sign-in and playback are handled by the official Spotify app.", null, null);
        } else {
            addCard(tab.toUpperCase() + " CATEGORY", "No modules yet. This section is ready for future additions.", null, null);
            addCard("EMPTY MODULE LIST", "Modules will appear here when you add them. Nothing is enabled by default.", null, null);
        }
    }

    private void addCard(String heading, String description, String action, Runnable click) {
        LinearLayout card = column();
        card.setPadding(dp(15), dp(15), dp(15), dp(15));
        card.setBackground(shape(panel, dp(15)));
        LinearLayout.LayoutParams cp = lp(-1, -2);
        cp.bottomMargin = dp(12);
        content.addView(card, cp);

        TextView h = text(heading, 11, purple, true);
        h.setLetterSpacing(0.08f);
        card.addView(h);
        TextView d = text(description, 13, Color.rgb(239, 226, 255), false);
        d.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams dp = lp(-1, -2);
        dp.topMargin = dp(9);
        card.addView(d, dp);

        if (action != null) {
            TextView button = text(action + "   →", 11, Color.WHITE, true);
            button.setGravity(Gravity.CENTER);
            button.setPadding(dp(12), dp(12), dp(12), dp(12));
            button.setBackground(shape(purple, dp(10)));
            LinearLayout.LayoutParams bp = lp(-1, -2);
            bp.topMargin = dp(15);
            card.addView(button, bp);
            button.setOnClickListener(v -> click.run());
        }
    }

    private void launchMinecraft() {
        Intent i = getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
        if (i == null) {
            Toast.makeText(this, "Minecraft Bedrock is not installed.", Toast.LENGTH_LONG).show();
        } else startActivity(i);
    }

    private void launchSpotify() {
        Intent i = getPackageManager().getLaunchIntentForPackage("com.spotify.music");
        if (i != null) startActivity(i);
        else {
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/"));
            startActivity(web);
        }
    }
}
