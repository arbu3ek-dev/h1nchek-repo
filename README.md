# h1nchek-repo

A collection of custom Android client plugins, tools, and experimental extensions maintained by arbu3ek-dev.

## Overview

The repository keeps plugin source code, manifests, documentation, and release history in one place. Each plugin is maintained as an independent component and has its own host application, package format, requirements, and release cycle.

## Supported ecosystems

| Host | Package | Installation |
|---|---|---|
| KitsuTube | .kplugin | KitsuTube settings → Plugins → Install from file |
| KitsuneT | .mtp | KitsuneT plugin manager |

Do not mix package formats or APIs. Follow the individual plugin documentation.

## KitsuTube plugins

- [Advanced UI Core](plugins/advanced-ui-core/README.md) — shared action registry and experimental in-client UI integration.
- [Advanced CopyPaste](plugins/advanced-copypaste/README.md) — timestamped video links and local copy history; requires Advanced UI Core.

Advanced UI Core currently uses a heuristic View-tree integration because KitsuTube API 1 has no public share-menu extension callback. Its menu placement is experimental and has not yet been device-tested.

## Installation

Download the package from the relevant plugin's GitHub Release and follow its README. Install required companion plugins first.

## Security

Plugins execute inside the host application's process and may have access to resources available to that process. Only install plugins from sources you trust. Review source code, dependencies, and requested permissions before installing.

## Contributing

Contributions are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines. Include the target host, package format, API version, compatibility notes, and test evidence in every plugin contribution.

## Authors

**arbu3ek-dev** — creator and maintainer of h1nchek-repo.

GitHub: [@arbu3ek-dev](https://github.com/arbu3ek-dev)  
Telegram: [@h1nchek](https://t.me/h1nchek)

## License

[MIT](LICENSE)

The repository license applies to original project code. Third-party code and assets remain subject to their respective licenses.