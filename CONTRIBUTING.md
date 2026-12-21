# Contributing

Thank you for your interest in contributing to h1nchek-repo!

Contributions, bug reports, suggestions, and improvements are welcome.

## How to Contribute

1. Fork this repository.
2. Create a branch for your changes.
3. Make your changes and test them.
4. Follow the existing project structure and conventions.
5. Submit a Pull Request with a clear description.

## Plugin Development

- Identify the target host (KitsuTube or KitsuneT) before writing code.
- Use the correct plugin API, manifest schema, and package format for that host.
- For KitsuTube, follow the plugin.json schema and .kplugin build process.
- For KitsuneT, follow its own manifest, API, and .mtp packaging requirements.
- Document companion plugin dependencies and installation order.
- Document supported host versions, external dependencies, and known limitations.
- Test against the exact supported host version before describing a feature as stable.
- Do not copy host source code or third-party assets without respecting their licenses.

## Bug Reports

Include the plugin name and version, host application and version, plugin API version if known, reproduction steps, expected and actual behavior, and relevant logs.

## Code of Conduct

Be respectful and constructive. Contributions containing malicious behavior, hidden functionality, or undisclosed data collection will not be accepted.

## Licensing

Do not submit code or assets that you do not have permission to distribute. Accepted contributions are intended to be distributed under the repository's MIT License unless otherwise agreed in writing. Third-party components remain subject to their own licenses.

## Questions

For questions or suggestions, open a GitHub Issue.
