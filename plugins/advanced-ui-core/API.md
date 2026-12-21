# Advanced UI Core — feature plugin API

This document is the contract for plugins that integrate with Advanced UI Core.

## Register an action

Use the host application context and the shared preferences file:

    SharedPreferences core = host.context().getSharedPreferences(
            "advanced_ui_core", Context.MODE_PRIVATE);

    core.edit()
            .putString("action.advanced-copypaste.copy-timestamp.title",
                    "Advanced CopyPaste")
            .putBoolean("action.advanced-copypaste.copy-timestamp.enabled", true)
            .apply();

The action ID must be unique across installed plugins. Keep it stable between releases.

## Receive action events

Register a dynamic receiver for dev.arbu3ek.advancedui.ACTION_INVOKE. On Android 13 and later, register it as not exported. On older Android versions, use the legacy registration overload. Always check the action_id extra before handling an event.

The broadcast is package-scoped. Do not expose a receiver to other applications.

## Remove or disable an action

Set action.<action-id>.enabled to false, or remove both the title and enabled keys when the feature plugin is unloaded.

## Guarantees and non-guarantees

- The preference keys and broadcast action are the Core 0.1 contract.
- Action order is not guaranteed.
- The current View-tree injection is heuristic and may not find the share surface.
- Core does not guarantee that the host UI is available when an action is dispatched.
- Feature plugins must handle missing video IDs, stale playback positions, and unavailable UI gracefully.