# Overview for developers

> Technical documentation for the **Sancho** project, produced by analysing the source code.
> Every statement is derived from the code; anything that **cannot** be deduced from the code is
> flagged explicitly as _"Not deducible from code"_.

To install and use Sancho, see the [guide](README.md). The technical documentation has these parts:

| Document | Contents |
|---|---|
| **OVERVIEW.md** (this) | Project overview: goal, functionality, technologies, requirements |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Package structure, modules, design patterns, general and execution flow, improvement areas |
| [CLASSES.md](CLASSES.md) | Components by package and class, and the data model (entities, collections, wire DTOs, enumerations) |
| [API.md](API.md) | MLDonkey protocol (opcodes), command-line arguments and outbound HTTP calls. **There is no REST API** |
| [PROTOCOL.md](PROTOCOL.md) | Every message of the MLDonkey GUI protocol, with its fields in order |
| [DEVELOPMENT.md](DEVELOPMENT.md) | Configuration, dependencies and how to build, run, test and extend |
| [LINUX-TESTS.md](LINUX-TESTS.md) | How to install and open the Linux packages in clean systems, with Docker |
| [HISTORY.md](HISTORY.md) | Version lineage and decompilation provenance |

Diagrams use [Mermaid](https://mermaid.js.org/).

---

## 1. Project overview

### 1.1 Goal

Sancho is a **desktop GUI** for the **MLDonkey** P2P core. It is not a P2P client itself: it is a
front-end that connects to an already-running MLDonkey core (local or remote) through MLDonkey's
**binary GUI protocol** over TCP, and displays and controls downloads, searches, servers, chat
rooms, friends, shared files and statistics.

It is a **preservation / modernization** project: the source was recovered by **decompiling** the
last published binary (version `0.9.4-59`, with Vineflower) and ported to **JDK 17+** and modern
**SWT/JFace**, with bug fixes. Origin documented in `pom.xml` and in [HISTORY.md](HISTORY.md).

- _Not deducible from code:_ the actual on-screen appearance of each tab (the code only reveals the
  column/i18n-key wiring, not the rendered look).

### 1.2 Main functionality

| Area | Description | Tab / module |
|---|---|---|
| Transfers | Downloads (tree with per-chunk availability), their sources/clients, uploads, pending slot requests, comments, sub-files | `TransferTab` |
| Search | Simple / advanced / audio queries against the core; results per query | `SearchTab` |
| Servers | Known servers and users of the selected server | `ServerTab` |
| Shares | Shared / uploaded files | `SharesTab` |
| Statistics | Live bandwidth graphs, per-network statistics | `StatisticTab` |
| Console | MLDonkey text console (commands + scrollback) | `ConsoleTab` |
| Friends | Friend list, their browsed dirs/files, private messages | `FriendsTab` |
| Rooms | Chat rooms, users and per-room chat | `RoomsTab` |
| Web browser | Embedded browser with favorites and drag-to-download | `WebBrowserTab` |
| Status | Version, speeds, totals, networks, disks and ports of the core, and the notices of the status bar, for administrators | `StatusTab` |
| Completed downloads | History of finished downloads (dialog) | `downloadComplete/*` |
| Users and groups | Accounts of the core (protocol 44): users, groups, passwords, owner of a download | `accounts/*` |

Cross-cutting features: core connection over **direct TCP or an SSH tunnel**; **optional local core
spawn**; **Windows associations** (`.torrent`, `ed2k:`, `magnet:`, `sig2dat:`); **sending links** to
a running core without opening the GUI (`sancho -l <link>`); **update check** against GitHub
Releases; **internationalization** in 15 languages; **system tray**.

### 1.3 Technologies used

| Technology | Version | Use |
|---|---|---|
| Java | **17+** (release 17; CI builds with JDK 25) | Language and runtime (`pom.xml`) |
| SWT | 3.124.0 | Native widgets (signed fragment per OS/arch) (`pom.xml`) |
| JFace | 3.31.0 **unsigned** | Viewers/preferences (local unsigned artifact; see Architecture) (`pom.xml`) |
| GNU Trove | 2.1.0 | Primitive collections (`TIntObjectHashMap`, …) (`pom.xml`) |
| JSch (mwiede fork) | 0.2.23 | SSH tunnel to the core (`pom.xml`) |
| JNA | 5.17.0 | Encryption of the saved passwords in Windows, with DPAPI (`pom.xml`) |
| Maven | — | Build; `maven-shade` for the uber-jar; per-OS/arch profiles |
| jpackage + WiX 6 | JDK (MSI needs JDK 25) | Native packaging (MSI/DEB/RPM/DMG/app-image) (`tools/build-app.ps1`) |
| GitHub Actions | — | CI (`build.yml`), multi-platform releases (`release.yml`) and this site (`docs.yml`) |

Protocol: MLDonkey's **binary GUI protocol**, little-endian, up to version `45`
(`MLDonkeyCore.MAX_PROTOCOL = 45`).

### 1.4 Requirements

- **JRE/JDK 17 or newer** to run (17+ to build; the Windows `.msi` specifically needs **JDK 25**, see below).
- A reachable **MLDonkey core** (local or remote) for the app to be useful; a local one can also be
  launched from the GUI if the `coreExecutable` preference is set (`Sancho.java`). With
  `-n`/`noCore` it starts without a core.
- For SSH to the core: SSH keys/credentials (uses `~/.ssh/known_hosts`, `id_ed25519`/`id_ecdsa`/`id_rsa`/`id_dsa`, or the key chosen in the connection).
- For Windows associations and the MSI: Windows; the MSI is built with JDK 25 + WiX 6.
- _Not deducible from code:_ which specific MLDonkey core versions each protocol number maps to (the
  code only fixes `MAX_PROTOCOL = 45`).

---

For architecture, class, protocol and development detail, follow the links in the table above.
