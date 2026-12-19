package com.nayoncodex.tradepulse;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class MainActivity extends Activity {
    WebView web;
    Button toggle;
    boolean on = false;

    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        toggle = new Button(this);
        toggle.setText("🤖 ভাসমান বট চালু করো");
        toggle.setOnClickListener(v -> {
            if (!on) {
                if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                    startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName())));
                    Toast.makeText(this, "অন্য অ্যাপের ওপরে দেখানোর অনুমতি দাও", Toast.LENGTH_LONG).show();
                    return;
                }
                startService(new Intent(this, OverlayService.class));
                on = true;
                toggle.setText("⏹ ভাসমান বট বন্ধ করো");
            } else {
                stopService(new Intent(this, OverlayService.class));
                on = false;
                toggle.setText("🤖 ভাসমান বট চালু করো");
            }
        });
        row.addView(toggle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        Button updateBtn = new Button(this);
        updateBtn.setText("🔄 আপডেট");
        updateBtn.setOnClickListener(v -> checkUpdate(true));
        row.addView(updateBtn, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(row, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("https://tradepulse-nayoncodex.vercel.app/");
        root.addView(web, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(root);

        // Ask notification permission (Android 13+) so update alerts can show
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        // Automatic update check (throttled to once per 6 hours, background thread)
        checkUpdate(false);
    }

    private void checkUpdate(boolean manual) {
        UpdateChecker.check(this, manual, (available, versionName, notes, apkUrl, error) -> {
            if (isFinishing()) return;
            if (available) {
                new AlertDialog.Builder(this)
                        .setTitle("🔄 নতুন আপডেট — v" + versionName)
                        .setMessage(notes.isEmpty() ? "TradePulse-এর নতুন ভার্সন এসেছে।" : notes)
                        .setPositiveButton("আপডেট করো", (d, w) ->
                                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl))))
                        .setNegativeButton("পরে", null)
                        .show();
            } else if (manual) {
                Toast.makeText(this,
                        error ? "আপডেট চেক করা গেল না — ইন্টারনেট দেখো"
                              : "সর্বশেষ ভার্সনই আছে ✅",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
