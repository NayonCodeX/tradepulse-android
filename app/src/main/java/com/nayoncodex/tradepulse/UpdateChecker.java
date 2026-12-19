package com.nayoncodex.tradepulse;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Lightweight update check.
 * Reads version.json from the GitHub repo (raw) on a background thread,
 * at most once every 6 hours unless forced. If a newer versionCode exists,
 * posts a notification (once per new version) and reports via callback.
 * No polling, no foreground service — zero idle cost.
 */
public class UpdateChecker {

    public interface Callback {
        void onResult(boolean updateAvailable, String versionName, String notes, String apkUrl, boolean error);
    }

    private static final String VERSION_URL =
            "https://raw.githubusercontent.com/NayonCodeX/tradepulse-android/main/version.json";
    private static final long CHECK_INTERVAL_MS = 6L * 60 * 60 * 1000; // 6 hours
    private static final String PREFS = "update_check";
    private static final String CHANNEL_ID = "tradepulse_updates";

    public static void check(Context ctx, boolean force, Callback cb) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        long now = System.currentTimeMillis();
        if (!force && now - prefs.getLong("last_check", 0) < CHECK_INTERVAL_MS) {
            return; // recently checked — skip, keep app fast
        }
        prefs.edit().putLong("last_check", now).apply();

        new Thread(() -> {
            boolean error = false;
            boolean available = false;
            String versionName = "";
            String notes = "";
            String apkUrl = "";
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(VERSION_URL).openConnection();
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestProperty("Cache-Control", "no-cache");
                StringBuilder sb = new StringBuilder();
                try (BufferedReader r = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) sb.append(line);
                }
                conn.disconnect();

                JSONObject json = new JSONObject(sb.toString());
                int remoteCode = json.optInt("versionCode", 0);
                versionName = json.optString("versionName", "");
                notes = json.optString("notes", "");
                apkUrl = json.optString("apkUrl", "");
                available = remoteCode > installedVersionCode(ctx);

                if (available && prefs.getInt("notified_code", 0) != remoteCode) {
                    prefs.edit().putInt("notified_code", remoteCode).apply();
                    notifyUpdate(ctx, versionName, notes, apkUrl);
                }
            } catch (Exception e) {
                error = true; // offline / server issue — stay silent unless manual check
            }
            if (cb != null) {
                final boolean fAvailable = available, fError = error;
                final String fVersion = versionName, fNotes = notes, fUrl = apkUrl;
                new Handler(Looper.getMainLooper()).post(
                        () -> cb.onResult(fAvailable, fVersion, fNotes, fUrl, fError));
            }
        }).start();
    }

    private static int installedVersionCode(Context ctx) {
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0);
            return (int) info.getLongVersionCode();
        } catch (Exception e) {
            return 0;
        }
    }

    private static void notifyUpdate(Context ctx, String versionName, String notes, String apkUrl) {
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "TradePulse আপডেট", NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription("নতুন ভার্সন এলে জানানো হবে");
        nm.createNotificationChannel(channel);

        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl));
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String text = notes.isEmpty() ? "ট্যাপ করে নতুন ভার্সন ডাউনলোড করো" : notes;
        Notification notification = new Notification.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("TradePulse আপডেট আছে — v" + versionName)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        nm.notify(1001, notification);
    }
}
