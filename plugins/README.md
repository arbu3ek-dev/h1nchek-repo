# Plugins

Each plugin lives in its own directory and must document its host application, plugin API, package format, dependencies, and build process.

## KitsuTube

- [Advanced UI Core](advanced-ui-core/README.md) — shared UI action registry and experimental in-client share-surface integration.
- [Advanced CopyPaste](advanced-copypaste/README.md) — timestamped links and local history. Requires Advanced UI Core.

KitsuTube packages use the .kplugin format. Build them against the matching KitsuTube source checkout and API.

## KitsuneT

KitsuneT plugins use the separate .mtp format and KitsuneT plugin API. They must be documented and built independently; do not reuse KitsuTube manifests or binaries.

## Suggested layout

    plugins/
    ├── advanced-ui-core/
    │   ├── AdvancedUiCore.java
    │   ├── plugin.json
    │   └── README.md
    └── advanced-copypaste/
        ├── AdvancedCopyPaste.java
        ├── plugin.json
        └── README.md

Compiled packages are distributed through GitHub Releases rather than committed to the repository.