package com.nayoncodex.tradepulse;
import android.app.Service;import android.content.Intent;import android.graphics.Color;import android.graphics.PixelFormat;import android.graphics.drawable.GradientDrawable;import android.os.Build;import android.os.IBinder;import android.view.Gravity;import android.view.MotionEvent;import android.view.View;import android.view.WindowManager;import android.webkit.WebSettings;import android.webkit.WebView;import android.widget.Button;import android.widget.LinearLayout;import android.widget.TextView;
public class OverlayService extends Service{
 WindowManager wm;LinearLayout panel;WebView web;boolean open=false;int dx,dy;float tx,ty;long down;
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);
  Button btn=new Button(this);btn.setText("🤖");btn.setTextSize(24);btn.setTextColor(Color.WHITE);
  GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(Color.parseColor("#2563eb"));btn.setBackground(g);
  TextView label=new TextView(this);label.setText("TradePulse বট — ট্যাপে খুলবে");label.setTextColor(Color.WHITE);label.setBackgroundColor(Color.parseColor("#cc0b1020"));label.setPadding(16,8,16,8);
  web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);web.loadUrl("https://tradepulse-nayoncodex.vercel.app/");web.setVisibility(View.GONE);
  panel.addView(btn,new LinearLayout.LayoutParams(160,160));panel.addView(label);panel.addView(web,new LinearLayout.LayoutParams(900,1200));
  int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
  WindowManager.LayoutParams p=new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.WRAP_CONTENT,type,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  p.gravity=Gravity.TOP|Gravity.START;p.x=40;p.y=300;
  btn.setOnTouchListener((v,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN){dx=p.x;dy=p.y;tx=e.getRawX();ty=e.getRawY();down=System.currentTimeMillis();return true;}
   if(e.getAction()==MotionEvent.ACTION_MOVE){p.x=dx+(int)(e.getRawX()-tx);p.y=dy+(int)(e.getRawY()-ty);wm.updateViewLayout(panel,p);return true;}
   if(e.getAction()==MotionEvent.ACTION_UP){if(System.currentTimeMillis()-down<250&&Math.abs(e.getRawX()-tx)<20){open=!open;web.setVisibility(open?View.VISIBLE:View.GONE);if(open)web.reload();}return true;}return false;});
  wm.addView(panel,p);}
 public void onDestroy(){if(panel!=null)wm.removeView(panel);super.onDestroy();}
}
