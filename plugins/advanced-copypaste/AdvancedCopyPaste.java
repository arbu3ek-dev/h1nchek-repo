package dev.arbu3ek.advancedcopypaste;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.os.Build;

import cat.kitsune.tube.Host;
import cat.kitsune.tube.Plugin;

public final class AdvancedCopyPaste extends Plugin {
    private static final String ACTION_INVOKE = "dev.arbu3ek.advancedui.ACTION_INVOKE";
    private static final String EXTRA_ACTION_ID = "action_id";
    private static final String ACTION_ID = "advanced-copypaste.copy-timestamp";
    private static final String CORE_PREFS = "advanced_ui_core";
    private static final int MAX_HISTORY = 30;

    private Host host;
    private String videoId;
    private String videoTitle = "YouTube video";
    private long positionMs;
    private boolean hasPlaybackPosition;
    private BroadcastReceiver receiver;

    @Override
    public void onLoad(Host host) {
        this.host = host;
        registerCoreAction();
        registerReceiver();
        host.log("Advanced CopyPaste 0.1.0 loaded.");
    }

    @Override
    public void onScreen(Activity activity) {
        registerCoreAction();
    }

    @Override
    public void onVideo(String id, String title) {
        videoId = id;
        videoTitle = title == null ? "YouTube video" : title;
        positionMs = 0L;
        hasPlaybackPosition = false;
    }

    @Override
    public void onPlayback(String id, boolean playing, long positionMs) {
        if (id != null && id.equals(videoId)) {
            this.positionMs = Math.max(0L, positionMs);
            hasPlaybackPosition = true;
            touchCoreAction();
        }
    }

    @Override
    public boolean onSettings(Activity activity) {
        showHistory(activity);
        return true;
    }

    private void registerCoreAction() {
        SharedPreferences core = host.context().getSharedPreferences(
                CORE_PREFS, Context.MODE_PRIVATE);
        core.edit()
                .putString("action." + ACTION_ID + ".title", "Advanced CopyPaste")
                .putBoolean("action." + ACTION_ID + ".enabled", true)
                .putLong("action." + ACTION_ID + ".last_seen", System.currentTimeMillis())
                .apply();
    }

    private void touchCoreAction() {
        host.context().getSharedPreferences(CORE_PREFS, Context.MODE_PRIVATE)
                .edit()
                .putLong("action." + ACTION_ID + ".last_seen", System.currentTimeMillis())
                .apply();
    }

    private void registerReceiver() {
        IntentFilter filter = new IntentFilter(ACTION_INVOKE);
        receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (!ACTION_INVOKE.equals(intent.getAction())) return;
                if (!ACTION_ID.equals(intent.getStringExtra(EXTRA_ACTION_ID))) return;
                copyCurrentTimestamp();
            }
        };

        try {
            if (Build.VERSION.SDK_INT >= 33) {
                host.context().registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                host.context().registerReceiver(receiver, filter);
            }
        } catch (RuntimeException error) {
            host.log("Could not register Core action receiver: " + error);
        }
    }

    private void copyCurrentTimestamp() {
        String id = videoId != null ? videoId : host.videoId();
        if (id == null || id.trim().isEmpty()) {
            host.toast("No active video");
            return;
        }

        long currentMs = Math.max(0L, hasPlaybackPosition ? positionMs : host.positionMs());
        long seconds = currentMs / 1000L;
        String url = "https://youtu.be/" + id + "?t=" + seconds;

        ClipboardManager clipboard = (ClipboardManager)
                host.context().getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            host.toast("Clipboard unavailable");
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("YouTube timestamp", url));
        saveHistory(id, videoTitle, seconds, url);
        host.toast("Timestamped link copied");
        host.log("Copied timestamped link for " + id + " at " + seconds + "s");
    }

    private void saveHistory(String id, String title, long seconds, String url) {
        SharedPreferences prefs = host.prefs();
        int count = Math.min(MAX_HISTORY - 1, prefs.getInt("history.count", 0));
        for (int i = count; i >= 1; i--) {
            copyEntry(prefs, i - 1, i);
        }
        prefs.edit()
                .putString("history.0.id", id)
                .putString("history.0.title", title)
                .putLong("history.0.seconds", seconds)
                .putString("history.0.url", url)
                .putInt("history.count", Math.min(count + 1, MAX_HISTORY))
                .apply();
    }

    private void copyEntry(SharedPreferences prefs, int from, int to) {
        String id = prefs.getString("history." + from + ".id", null);
        if (id == null) return;
        prefs.edit()
                .putString("history." + to + ".id", id)
                .putString("history." + to + ".title",
                        prefs.getString("history." + from + ".title", "YouTube video"))
                .putLong("history." + to + ".seconds",
                        prefs.getLong("history." + from + ".seconds", 0L))
                .putString("history." + to + ".url",
                        prefs.getString("history." + from + ".url", ""))
                .apply();
    }

    private void showHistory(Activity activity) {
        SharedPreferences prefs = host.prefs();
        int count = prefs.getInt("history.count", 0);
        if (count == 0) {
            new AlertDialog.Builder(activity)
                    .setTitle("Advanced CopyPaste")
                    .setMessage("No copied links yet.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        String[] labels = new String[count];
        for (int i = 0; i < count; i++) {
            String title = prefs.getString("history." + i + ".title", "YouTube video");
            long seconds = prefs.getLong("history." + i + ".seconds", 0L);
            labels[i] = title + "  ·  " + formatTime(seconds);
        }

        new AlertDialog.Builder(activity)
                .setTitle("Copied video links")
                .setItems(labels, (dialog, which) -> recopy(activity, which))
                .setNeutralButton("Clear history", (dialog, which) -> clearHistory())
                .setPositiveButton("Close", null)
                .show();
    }

    private void recopy(Context context, int index) {
        String url = host.prefs().getString("history." + index + ".url", null);
        if (url == null || url.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager)
                context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("YouTube timestamp", url));
        host.toast("Link copied");
    }

    private void clearHistory() {
        SharedPreferences.Editor editor = host.prefs().edit();
        int count = host.prefs().getInt("history.count", 0);
        for (int i = 0; i < count; i++) {
            editor.remove("history." + i + ".id")
                    .remove("history." + i + ".title")
                    .remove("history." + i + ".seconds")
                    .remove("history." + i + ".url");
        }
        editor.putInt("history.count", 0).apply();
        host.toast("History cleared");
    }

    private String formatTime(long seconds) {
        long hours = seconds / 3600L;
        long minutes = (seconds % 3600L) / 60L;
        long remainder = seconds % 60L;
        if (hours > 0L) return String.format("%d:%02d:%02d", hours, minutes, remainder);
        return String.format("%d:%02d", minutes, remainder);
    }
}