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
import android.widget.TextView;
import android.widget.Toast;

public class FloatingClientService extends Service {
    private WindowManager wm; private View bubble,panel; private WindowManager.LayoutParams bubbleParams;
    private final int purple=Color.rgb(171,112,255),dark=Color.rgb(20,14,31),card=Color.rgb(49,34,70),muted=Color.rgb(195,180,216);
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView text(String s,int z,int color){TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(z);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setGravity(Gravity.CENTER);return t;}
    private int type(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}
    private WindowManager.LayoutParams params(int w,int h){return new WindowManager.LayoutParams(w,h,type(),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);}
    @Override public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);bubble=text("A",18,Color.WHITE);bubble.setBackground(shape(purple,50));bubble.setElevation(dp(8));bubbleParams=params(dp(54),dp(54));bubbleParams.gravity=Gravity.TOP|Gravity.START;bubbleParams.x=dp(18);bubbleParams.y=dp(180);
        bubble.setOnTouchListener(new View.OnTouchListener(){float sx,sy;int ox,oy;boolean moved;public boolean onTouch(View v,MotionEvent e){if(e.getAction()==0){sx=e.getRawX();sy=e.getRawY();ox=bubbleParams.x;oy=bubbleParams.y;moved=false;return true;}if(e.getAction()==2){int dx=(int)(e.getRawX()-sx),dy=(int)(e.getRawY()-sy);if(Math.abs(dx)>dp(5)||Math.abs(dy)>dp(5))moved=true;bubbleParams.x=ox+dx;bubbleParams.y=oy+dy;wm.updateViewLayout(bubble,bubbleParams);return true;}if(e.getAction()==1){if(!moved)togglePanel();return true;}return true;}});
        wm.addView(bubble,bubbleParams);
    }
    private void togglePanel(){if(panel!=null){wm.removeView(panel);panel=null;return;}showHome();}
    private void showHome(){
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(13),dp(11),dp(13),dp(12));box.setBackground(shape(dark,18));box.setElevation(dp(14));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);TextView brand=text("AURA MCPE",14,purple);brand.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);header.addView(brand,new LinearLayout.LayoutParams(0,dp(38),1));TextView close=text("×",23,muted);header.addView(close,new LinearLayout.LayoutParams(dp(34),dp(38)));close.setOnClickListener(v->togglePanel());box.addView(header);
        TextView subtitle=text("BEDROCK COMPANION",9,muted);subtitle.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);box.addView(subtitle,new LinearLayout.LayoutParams(-1,dp(24)));
        addAction(box,"OPEN MINECRAFT",this::launchMinecraft);
        addAction(box,"HIDE AURA PANEL",this::togglePanel);
        View gap=new View(this);box.addView(gap,new LinearLayout.LayoutParams(1,dp(10)));
        TextView spotify=text("♫   SPOTIFY",12,Color.WHITE);spotify.setBackground(shape(Color.rgb(83,55,112),11));LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(43));box.addView(spotify,sp);spotify.setOnClickListener(v->showSpotify());
        WindowManager.LayoutParams pp=params(dp(238),-2);pp.gravity=Gravity.TOP|Gravity.START;pp.x=Math.max(dp(8),bubbleParams.x-dp(178));pp.y=bubbleParams.y+dp(62);panel=box;wm.addView(panel,pp);
    }
    private void showSpotify(){
        if(panel!=null){wm.removeView(panel);panel=null;}
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(13),dp(11),dp(13),dp(12));box.setBackground(shape(dark,18));box.setElevation(dp(14));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);TextView title=text("SPOTIFY",14,purple);title.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);header.addView(title,new LinearLayout.LayoutParams(0,dp(38),1));TextView back=text("‹",24,muted);header.addView(back,new LinearLayout.LayoutParams(dp(34),dp(38)));back.setOnClickListener(v->showHome());box.addView(header);
        TextView note=text("MUSIC • SEPARATE TAB",9,muted);note.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);box.addView(note,new LinearLayout.LayoutParams(-1,dp(24)));
        addAction(box,"OPEN SPOTIFY APP",this::launchSpotify);
        addAction(box,"OPEN SPOTIFY WEB",()->{Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse("https://open.spotify.com/"));i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);});
        WindowManager.LayoutParams pp=params(dp(238),-2);pp.gravity=Gravity.TOP|Gravity.START;pp.x=Math.max(dp(8),bubbleParams.x-dp(178));pp.y=bubbleParams.y+dp(62);panel=box;wm.addView(panel,pp);
    }
    private void addAction(LinearLayout parent,String title,Runnable action){TextView b=text(title,11,Color.WHITE);b.setBackground(shape(card,10));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(42));p.topMargin=dp(7);parent.addView(b,p);b.setOnClickListener(v->action.run());}
    private void launchMinecraft(){Intent i=getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");if(i!=null){i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}else Toast.makeText(this,"Minecraft Bedrock is not installed.",Toast.LENGTH_SHORT).show();}
    private void launchSpotify(){Intent i=getPackageManager().getLaunchIntentForPackage("com.spotify.music");if(i!=null){i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);}else{Intent web=new Intent(Intent.ACTION_VIEW,Uri.parse("https://open.spotify.com/"));web.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(web);}}
    @Override public int onStartCommand(Intent i,int flags,int id){return START_STICKY;}
    @Override public void onDestroy(){if(panel!=null){wm.removeView(panel);panel=null;}if(bubble!=null){wm.removeView(bubble);bubble=null;}super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}