package com.bedrock.wareclient;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingClientService extends Service {
    private WindowManager wm;
    private View bubble,panel;
    private WindowManager.LayoutParams bubbleParams,panelParams;
    private LinearLayout panelBody;
    private String selectedTab="HOME";
    private final int purple=Color.rgb(151,105,255), bg=Color.rgb(17,18,27), surface=Color.rgb(29,31,44), muted=Color.rgb(167,172,190);
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView txt(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private int windowType(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}
    private WindowManager.LayoutParams params(int w,int h,int flags){return new WindowManager.LayoutParams(w,h,windowType(),flags,PixelFormat.TRANSLUCENT);}
    @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);createBubble();}
    private void createBubble(){
        bubble=txt("R",18,Color.WHITE,true);((TextView)bubble).setGravity(Gravity.CENTER);bubble.setBackground(shape(purple,40));bubble.setElevation(dp(8));
        bubbleParams=params(dp(52),dp(52),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);bubbleParams.gravity=Gravity.TOP|Gravity.START;bubbleParams.x=dp(14);bubbleParams.y=dp(190);
        bubble.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean dragged;
            public boolean onTouch(View v,MotionEvent e){switch(e.getAction()){
                case MotionEvent.ACTION_DOWN:sx=e.getRawX();sy=e.getRawY();ox=bubbleParams.x;oy=bubbleParams.y;dragged=false;return true;
                case MotionEvent.ACTION_MOVE:int dx=(int)(e.getRawX()-sx),dy=(int)(e.getRawY()-sy);if(Math.abs(dx)>dp(4)||Math.abs(dy)>dp(4))dragged=true;bubbleParams.x=Math.max(0,ox+dx);bubbleParams.y=Math.max(0,oy+dy);try{wm.updateViewLayout(bubble,bubbleParams);}catch(Exception ignored){}return true;
                case MotionEvent.ACTION_UP:if(!dragged)togglePanel();return true;
            }return true;}});
        wm.addView(bubble,bubbleParams);
    }
    private void togglePanel(){if(panel!=null){removePanel();}else showPanel();}
    private void removePanel(){if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;panelBody=null;}}
    private void showPanel(){
        LinearLayout shell=new LinearLayout(this);shell.setOrientation(LinearLayout.VERTICAL);shell.setPadding(dp(13),dp(12),dp(13),dp(13));shell.setBackground(shape(bg,18));shell.setElevation(dp(18));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo=txt("R",14,Color.WHITE,true);logo.setGravity(Gravity.CENTER);logo.setBackground(shape(purple,9));header.addView(logo,new LinearLayout.LayoutParams(dp(30),dp(30)));
        LinearLayout brand=new LinearLayout(this);brand.setOrientation(1);brand.setPadding(dp(9),0,0,0);brand.addView(txt("RELAY",14,Color.WHITE,true));brand.addView(txt("BEDROCK COMPANION",8,muted,true));header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView close=txt("×",27,muted,false);close.setGravity(Gravity.CENTER);header.addView(close,new LinearLayout.LayoutParams(dp(38),dp(38)));close.setOnClickListener(v->removePanel());shell.addView(header);
        LinearLayout tabs=new LinearLayout(this);tabs.setPadding(0,dp(12),0,dp(10));addTab(tabs,"HOME");addTab(tabs,"CLIENT");addTab(tabs,"SPOTIFY");shell.addView(tabs);
        View divider=new View(this);divider.setBackgroundColor(Color.rgb(54,56,72));shell.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));
        ScrollView scroll=new ScrollView(this);panelBody=new LinearLayout(this);panelBody.setOrientation(1);panelBody.setPadding(0,dp(12),0,0);scroll.addView(panelBody);shell.addView(scroll,new LinearLayout.LayoutParams(-1,dp(260)));
        panel=shell;panelParams=params(dp(292),-2,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);panelParams.gravity=Gravity.TOP|Gravity.START;panelParams.x=Math.max(dp(6),Math.min(bubbleParams.x-dp(230),getResources().getDisplayMetrics().widthPixels-dp(300)));panelParams.y=Math.min(bubbleParams.y+dp(60),getResources().getDisplayMetrics().heightPixels-dp(400));wm.addView(panel,panelParams);renderTab("HOME");
    }
    private void addTab(LinearLayout row,String name){TextView t=txt(name,9,muted,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(8),dp(10),dp(8),dp(10));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(dp(2),0,dp(2),0);row.addView(t,p);t.setOnClickListener(v->{selectedTab=name;for(int i=0;i<row.getChildCount();i++){TextView x=(TextView)row.getChildAt(i);boolean active=x.getText().toString().equals(name);x.setTextColor(active?Color.WHITE:muted);x.setBackground(active?shape(Color.rgb(67,49,101),8):shape(Color.TRANSPARENT,8));}renderTab(name);});}
    private void renderTab(String tab){if(panelBody==null)return;panelBody.removeAllViews();if(tab.equals("HOME")){section("WELCOME","A compact control surface designed to sit alongside Minecraft.");action("OPEN MINECRAFT",this::launchMinecraft);action("CLOSE PANEL",this::removePanel);}else if(tab.equals("CLIENT")){section("CLIENT INTERFACE","Relay provides a floating companion GUI only. It does not inject into or change Minecraft.");action("OPEN MINECRAFT",this::launchMinecraft);action("HIDE PANEL",this::removePanel);}else{section("SPOTIFY","Music shortcuts live in this separate tab.");action("OPEN SPOTIFY APP",this::launchSpotify);action("OPEN SPOTIFY WEB",()->openUrl("https://open.spotify.com/"));}}
    private void section(String title,String description){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(12),dp(12),dp(12),dp(12));c.setBackground(shape(surface,12));panelBody.addView(c,new LinearLayout.LayoutParams(-1,-2));c.addView(txt(title,10,purple,true));TextView d=txt(description,12,Color.WHITE,false);d.setLineSpacing(dp(3),1f);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(7);c.addView(d,p);}
    private void action(String title,Runnable r){TextView b=txt(title+"   →",10,Color.WHITE,true);b.setGravity(Gravity.CENTER);b.setBackground(shape(Color.rgb(55,43,79),10));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(42));p.topMargin=dp(9);panelBody.addView(b,p);b.setOnClickListener(v->r.run());}
    private void openUrl(String url){Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(url));i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}
    private void launchMinecraft(){Intent i=getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");if(i==null){Toast.makeText(this,"Minecraft Bedrock is not installed.",Toast.LENGTH_SHORT).show();return;}i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}
    private void launchSpotify(){Intent i=getPackageManager().getLaunchIntentForPackage("com.spotify.music");if(i!=null){i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}else openUrl("https://open.spotify.com/");}
    @Override public int onStartCommand(Intent i,int flags,int id){return START_STICKY;}
    @Override public void onDestroy(){removePanel();if(bubble!=null){try{wm.removeView(bubble);}catch(Exception ignored){}bubble=null;}super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}