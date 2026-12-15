# Nexsim VHDL (JetBrains Plugin)

VHDL language support for JetBrains IDEs (**2026.2+**: IntelliJ IDEA, CLion, RustRover, PyCharm, WebStorm, Rider, GoLand) powered by [`nex-lsp`](https://github.com/matricy/nexsim-releases/wiki/nex-lsp) from [Nexsim](https://nexsim.dev).

> **Early Access — Active Development:** Full IEEE 1076-2008 coverage is not complete yet, so some unimplemented VHDL constructs will surface as informational diagnostics ([Supported Features](https://nexsim.dev/docs/reference/supported-features/) · [Known Limitations](https://nexsim.dev/docs/reference/limitations/)). `nex-lsp` is built on the same VHDL front end as the [Nexsim](https://nexsim.dev) simulator — part of a unified modern EDA toolchain for engineers and AI agents — so language coverage expands across your editor and simulations together with every release.

## Features

- Live multi-error syntax, semantic, and cross-file diagnostics
- Hover documentation, Go to Definition, Find References, Document Highlights, and Rename
- Scope- and package-aware completion, Document Symbols, Semantic Tokens, and Folding Ranges
- VHDL syntax highlighting and comment toggling
- Multi-file workspaces (zero-config `.vhd`/`.vhdl` discovery or `nex.toml`)
- Automatic `nex-lsp` download from GitHub Releases when not configured or on `PATH`

## Getting Started

1. Install **Nexsim VHDL** from JetBrains Marketplace (or download `nexsim-vhdl-*-jetbrains.zip` from [GitHub Releases](https://github.com/matricy/nexsim-releases/releases/latest) and install via **Settings -> Plugins -> ⚙️ -> Install Plugin from Disk...**).
2. Restart your IDE and open any `.vhd` or `.vhdl` file — `nex-lsp` downloads automatically.

## Settings & Actions

- **Settings -> Tools -> Nexsim VHDL** — configure a custom `nex-lsp` binary path or toggle automatic downloads
- **Tools -> Download / Update Nexsim VHDL Language Server** — download the latest `nex-lsp` release and restart
- **Tools -> Restart Nexsim VHDL Language Server** — restart active `nex-lsp` instances

## Links

- [nex-lsp Features & Setup Wiki](https://github.com/matricy/nexsim-releases/wiki/nex-lsp)
- [Supported VHDL Features](https://nexsim.dev/docs/reference/supported-features/)
- [Nexsim Simulator & Docs](https://nexsim.dev)
