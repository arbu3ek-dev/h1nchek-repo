# Advanced UI Core

Advanced UI Core is the shared UI integration layer planned for the KitsuTube plugins in this repository.

## Responsibilities

- Maintain a cross-plugin action registry in app-scoped SharedPreferences.
- Add registered actions to the in-client share surface.
- Dispatch selected actions through a package-scoped Android broadcast.
- Keep feature logic in independent plugins.

## Compatibility

- Host: KitsuTube
- Plugin API: 1
- Target YouTube base: 21.35.448
- Package: .kplugin

## Important limitation

KitsuTube's public plugin API does not expose a native share-menu extension callback. Version 0.1.0 therefore uses an experimental Android View-tree heuristic from onScreen(Activity). It looks for a small set of share-menu labels and attempts to add registered actions to a vertical container.

This is not a stable platform hook. It may fail when YouTube changes its layout, language, labels, or view hierarchy. It has not yet been validated on a running KitsuTube installation. Do not describe the native share-menu integration as production-ready until it has been tested on the target build.

The current implementation targets the in-app YouTube share surface. It does not modify Android's system Sharesheet.

## Action registration contract

Feature plugins register an action in the shared preferences file:

- File: advanced_ui_core
- Title key: action.<action-id>.title
- Enabled key: action.<action-id>.enabled (defaults to true)

Action IDs should be stable, lowercase identifiers such as advanced-copypaste.copy-timestamp.

When the user taps an injected action, Core sends:

- Action: dev.arbu3ek.advancedui.ACTION_INVOKE
- Package: current KitsuTube package
- Extra: action_id

A feature plugin must register a non-exported dynamic BroadcastReceiver for that action and verify the action ID before handling it. Use Context.RECEIVER_NOT_EXPORTED on Android 13+ and the legacy overload on older versions.

## Install order

1. Install Advanced UI Core.
2. Install feature plugins that declare it as a required companion.
3. Restart KitsuTube if the plugin manager requires it.

## Build

From a local KitsuTube source checkout, copy this directory into the repository's plugins directory and run:

    python plugins/build.py plugins/advanced-ui-core

The output is plugins/dist/advanced-ui-core.kplugin.

## Status

Experimental, not device-tested.

The registry contract is defined, but actual menu placement and behavior still require validation against KitsuTube 21.35.448.