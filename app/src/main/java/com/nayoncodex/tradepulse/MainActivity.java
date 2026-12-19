package com.nayoncodex.tradepulse;
import android.app.Activity;import android.content.Intent;import android.net.Uri;import android.os.Build;import android.os.Bundle;import android.provider.Settings;import android.view.ViewGroup;import android.webkit.WebSettings;import android.webkit.WebView;import android.webkit.WebViewClient;import android.widget.Button;import android.widget.LinearLayout;import android.widget.Toast;
public class MainActivity extends Activity{
 WebView web;Button toggle;boolean on=false;
 protected void onCreate(Bundle b){super.onCreate(b);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
  toggle=new Button(this);toggle.setText("🤖 ভাসমান বট চালু করো");
  toggle.setOnClickListener(v->{if(!on){if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));Toast.makeText(this,"অন্য অ্যাপের ওপরে দেখানোর অনুমতি দাও",Toast.LENGTH_LONG).show();return;}startService(new Intent(this,OverlayService.class));on=true;toggle.setText("⏹ ভাসমান বট বন্ধ করো");}else{stopService(new Intent(this,OverlayService.class));on=false;toggle.setText("🤖 ভাসমান বট চালু করো");}});
  root.addView(toggle,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
  web=new WebView(this);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);web.setWebViewClient(new WebViewClient());web.loadUrl("https://tradepulse-nayoncodex.vercel.app/");
  root.addView(web,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1));
  setContentView(root);}
 public void onBackPressed(){if(web.canGoBack())web.goBack();else super.onBackPressed();}
}
