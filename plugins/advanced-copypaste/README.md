# Advanced CopyPaste

Advanced CopyPaste adds a dedicated action to the KitsuTube in-app share surface through Advanced UI Core.

## Features

- Copy the current video's URL with its playback timestamp.
- Keep a local history of up to 30 copied links.
- Re-copy an item from the history screen.
- Clear the history.
- No floating overlay.

## Requirements

- KitsuTube plugin API 1
- YouTube base 21.35.448
- Advanced UI Core 0.1.0 or later

Install Advanced UI Core first, then Advanced CopyPaste. The feature plugin registers its action through the Core shared-preferences contract and receives action events through a package-scoped, non-exported broadcast receiver.

## Important status note

The feature logic and Core integration contract are implemented in source. The actual button placement depends on Advanced UI Core's experimental View-tree heuristic. It has not yet been verified on a running KitsuTube 21.35.448 installation, so this is not a tested release.

## Build

From the KitsuTube source checkout:

    python plugins/build.py plugins/advanced-copypaste

The output is plugins/dist/advanced-copypaste.kplugin.

## Data

Copied-link history is stored locally in the plugin's own SharedPreferences. No network requests or external analytics are used.