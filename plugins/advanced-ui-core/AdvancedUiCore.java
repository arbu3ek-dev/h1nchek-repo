package dev.arbu3ek.advanceduicore;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;
import java.util.Locale;

import cat.kitsune.tube.Host;
import cat.kitsune.tube.Plugin;

/**
 * Experimental UI integration layer for KitsuTube API 1.
 * The public plugin API has no native share-menu callback, so this uses a
 * guarded View-tree heuristic. Validate it against the exact host build.
 */
public final class AdvancedUiCore extends Plugin {
    public static final String PREFS_NAME = "advanced_ui_core";
    public static final String ACTION_INVOKE = "dev.arbu3ek.advancedui.ACTION_INVOKE";
    public static final String EXTRA_ACTION_ID = "action_id";
    private static final String VIEW_MARKER = "advanced-ui-core:injected";
    private static final long REGISTRATION_TTL_MS = 24L * 60L * 60L * 1000L;
    private static final String[] SHARE_LABELS = {
            "share", "поделиться", "copy link", "копировать ссылку"
    };

    private Host host;
    private ViewTreeObserver attachedObserver;
    private ViewTreeObserver.OnGlobalLayoutListener layoutListener;

    @Override
    public void onLoad(Host host) {
        this.host = host;
        host.log("Advanced UI Core 0.1.0 loaded; UI hook is experimental.");
    }

    @Override
    public void onScreen(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final View decor = activity.getWindow().getDecorView();
        ViewTreeObserver observer = decor.getViewTreeObserver();
        if (attachedObserver != null && attachedObserver.isAlive() && layoutListener != null) {
            attachedObserver.removeOnGlobalLayoutListener(layoutListener);
        }
        attachedObserver = observer;
        layoutListener = () -> injectRegisteredActions(activity, decor);
        if (observer.isAlive()) observer.addOnGlobalLayoutListener(layoutListener);
        injectRegisteredActions(activity, decor);
    }

    private void injectRegisteredActions(Activity activity, View root) {
        if (activity.isFinishing() || root == null) return;
        ViewGroup target = findShareContainer(root);
        if (target == null) return;

        SharedPreferences prefs = activity.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        Map<String, ?> values = prefs.getAll();

        for (Map.Entry<String, ?> entry : values.entrySet()) {
            String key = entry.getKey();
            if (!key.startsWith("action.") || !key.endsWith(".title")) continue;
            if (!(entry.getValue() instanceof String)) continue;

            String actionId = key.substring("action.".length(),
                    key.length() - ".title".length());
            String title = (String) entry.getValue();
            if (actionId.isEmpty() || title.trim().isEmpty()) continue;
            if (!prefs.getBoolean("action." + actionId + ".enabled", true)) continue;
            long lastSeen = prefs.getLong("action." + actionId + ".last_seen", 0L);
            if (lastSeen == 0L || System.currentTimeMillis() - lastSeen > REGISTRATION_TTL_MS) {
                continue;
            }

            String marker = VIEW_MARKER + ":" + actionId;
            if (containsMarker(target, marker)) continue;

            Button button = new Button(activity);
            button.setText(title);
            button.setAllCaps(false);
            button.setTag(marker);
            button.setOnClickListener(view -> dispatch(activity, actionId));

            int height = (int) (48 * activity.getResources().getDisplayMetrics().density);
            ViewGroup.LayoutParams params = new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, height);
            try {
                target.addView(button, params);
                host.log("Registered UI action attached: " + actionId);
            } catch (RuntimeException error) {
                host.log("Could not attach UI action " + actionId + ": " + error);
            }
        }
    }

    private ViewGroup findShareContainer(View root) {
        TextView anchor = findShareLabel(root);
        if (anchor == null || !(anchor.getParent() instanceof ViewGroup)) return null;

        ViewGroup candidate = (ViewGroup) anchor.getParent();
        for (int depth = 0; depth < 6; depth++) {
            if (candidate instanceof LinearLayout
                    && ((LinearLayout) candidate).getOrientation() == LinearLayout.VERTICAL
                    && candidate.getChildCount() >= 2) {
                return candidate;
            }
            if (!(candidate.getParent() instanceof ViewGroup)) break;
            candidate = (ViewGroup) candidate.getParent();
        }
        return (ViewGroup) anchor.getParent();
    }

    private TextView findShareLabel(View view) {
        if (view instanceof TextView) {
            CharSequence value = ((TextView) view).getText();
            if (value != null) {
                String text = value.toString().trim().toLowerCase(Locale.ROOT);
                for (String label : SHARE_LABELS) {
                    if (text.equals(label) || text.startsWith(label + " ")) {
                        return (TextView) view;
                    }
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = findShareLabel(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private boolean containsMarker(ViewGroup group, String marker) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (marker.equals(child.getTag())) return true;
            if (child instanceof ViewGroup && containsMarker((ViewGroup) child, marker)) {
                return true;
            }
        }
        return false;
    }

    private void dispatch(Context context, String actionId) {
        Intent intent = new Intent(ACTION_INVOKE);
        intent.setPackage(context.getPackageName());
        intent.putExtra(EXTRA_ACTION_ID, actionId);
        context.sendBroadcast(intent);
        host.log("Dispatched UI action: " + actionId);
    }
}