# Plugins

This directory contains the source code and documentation for KitsuneT plugins maintained in this repository.

## Available Plugins

- [Advanced CopyPaste](advanced-copypaste/README.md) — timestamped video links, video-link clipboard history, and integrated client UI.

Each plugin should have its own directory:

```text
plugins/
└── plugin-name/
    ├── src/
    ├── manifest.json
    └── README.md
```

The exact source layout may vary depending on the plugin and its build system.

Compiled `.mtp` packages are distributed through GitHub Releases rather than committed to the repository.

See the KitsuneT plugin documentation and the individual plugin README for build and compatibility details.
