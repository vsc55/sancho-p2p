# Sancho

[![Build](https://github.com/vsc55/sancho-p2p/actions/workflows/build.yml/badge.svg)](https://github.com/vsc55/sancho-p2p/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/vsc55/sancho-p2p?display_name=tag&sort=date)](https://github.com/vsc55/sancho-p2p/releases)
[![Downloads](https://img.shields.io/github/downloads/vsc55/sancho-p2p/total)](https://github.com/vsc55/sancho-p2p/releases)
[![License](https://img.shields.io/badge/license-CPL--1.0-blue)](LICENSE)
![Java](https://img.shields.io/badge/Java-17%2B-orange?logo=openjdk&logoColor=white)
![Platforms](https://img.shields.io/badge/platform-Windows%20%7C%20Linux%20%7C%20macOS-informational)

**Sancho** is a Java/SWT desktop GUI for the **MLDonkey** peer-to-peer client
(eDonkey2000, Kademlia, BitTorrent and more), originally developed by
Rutger M. Ovidius in the mid-2000s. It monitors and controls an MLDonkey core:
transfers, search, servers, friends, shares, the users and the status of the core,
and a built-in web browser.

**📖 Documentation: <https://vsc55.github.io/sancho-p2p/>**

![The main window of Sancho](docs/img/transfers.png)

This repository (`sancho-p2p`) **revives** it — the source has been recovered and
ported to build and run on a **current JDK (17+)** against modern SWT/JFace, with
reproducible Maven builds, native packages for **Windows and Linux**, and
automated releases.

## ✨ Features

- **Downloads and shared files** with their details: who sends you each download and who takes
  each shared file, the chunks, the names, the comments and the hashes.
- **Search** in all the networks of the core, and links and `.torrent` files that go straight to it.
- **Status of the core:** version, speeds, networks, disks, ports and the last notices.
- **Users and groups** of the core. Each user sees what the core lets them use.
- **Remote cores**, also through an SSH tunnel, with a password or a private key.
- **Settings kept safe:** saved passwords are encrypted, and there are copies when the version
  changes and scheduled ones.
- **15 languages.** It works with cores that speak GUI protocol 16 or newer.

What each part does is in the [user guide](docs/README.md).

## ⚙️ Status

- ✅ Builds and runs on **JDK 17+** against **SWT 3.124 / JFace 3.31**; CI builds on
  **Linux and Windows**.
- ✅ Every tag publishes native packages via `jpackage` — Windows `.msi` + portable `.zip`,
  Linux `.deb` + `.rpm` (plus a plain jar) — with **VS Code** F5 run
  config and a reproducible **Maven** build.
- 📄 Changes are tracked in **[CHANGELOG.md](CHANGELOG.md)**; downloads are on the
  **[Releases](../../releases)** page.

It is **not affiliated** with the original authors' (inactive) project, and no
guarantees of compatibility, security or correctness are provided.

## ⬇️ Download & install

Grab the latest build from the **[Releases](../../releases)** page:

| Platform | File | Install / run |
| --- | --- | --- |
| Windows (installer) | `sancho-<ver>-win64.msi` | Run it — installs to Program Files with Start-menu/desktop shortcuts and (optional) `.torrent`/`ed2k`/`magnet`/`sig2dat` associations. Multilingual: the setup UI follows your Windows language (en/de/es/fr/it/ja/pt/zh) |
| Windows (portable) | `sancho-<ver>-win64.zip` | Unzip anywhere, run `sancho.exe` (portable, bundled JRE) |
| Debian / Ubuntu | `sancho-<ver>-linux-x86_64.deb` | `sudo apt install ./sancho-*.deb` |
| Fedora / RHEL | `sancho-<ver>-linux-x86_64.rpm` | `sudo dnf install ./sancho-*.rpm` |
| macOS (Apple Silicon), only up to `0.9.13` | `sancho-<ver>-macos-arm64.dmg` | Open the `.dmg`, drag **Sancho** to Applications |
| With your own JRE | `sancho-<ver>-<platform>.jar` | `java -jar sancho-<ver>-<platform>.jar` — self-contained, one file (pick your platform) |

The native packages bundle their own Java runtime; the `sancho-<ver>-<platform>.jar`
is a self-contained uber-jar (all dependencies inside) that needs only an installed
JRE. The macOS `.dmg` is **unsigned**, so Gatekeeper will warn — right-click →
**Open** the first time (or `xattr -dr com.apple.quarantine /Applications/sancho.app`).
There is no macOS package for now: the last release that has it is
[0.9.13](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.13).
Sancho needs a reachable **MLDonkey core**: see [Connect to a core](docs/guide/connect.md).

## 🏷 Version history

Sancho used a `0.9.4-NN` snapshot scheme, now plain-incrementing (`0.9.5`, `0.9.6`, …).
`main` always holds the newest modernized build.

- **Per-release changes:** [CHANGELOG.md](CHANGELOG.md) and the [Releases](../../releases) page
  (authoritative, up-to-date).
- **Version lineage & decompilation provenance:** [docs/HISTORY.md](docs/HISTORY.md) — note that
  `sancho-src/src` on `main` is **not** authentic source (recovered by decompiling the `0.9.4-59`
  binary); for genuine early source use the `0.9.4-23` tag.

## 📦 Contents

- `sancho-src/` — Java source tree (see the version note above)
- `docs/` — user guide and technical documentation; `mkdocs.yml` turns it into the website
- `pom.xml` — Maven build
- `local-repo/` — signature-stripped JFace (see dependencies)
- `tools/` — `build-app.ps1` (native packages), `wix-multilang.ps1` (languages of the `.msi`),
  `unsign-libs.ps1`, `linux-test/` (tests of the Linux packages) and `docs/` (website)
- `packaging/` — app icons and what each package needs (Windows installer, Debian control files)
- `.github/workflows/` — build, release and website automation
- `appimage/` — AppDir used to build the legacy Linux AppImage
- `CHANGELOG.md`, `ToDo.md`, `LICENSE`

## 📚 Documentation

Read it on the **[website](https://vsc55.github.io/sancho-p2p/)**, which has a search box, or here in
**[docs/](docs/)**:

| Document | Contents |
| --- | --- |
| [User guide](docs/README.md) | Install, connect, how it works, everyday use, every option, users and groups, links, examples, command line, troubleshooting |
| [docs/OVERVIEW.md](docs/OVERVIEW.md) | Overview for developers: goal, functionality, technologies, requirements |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Package structure, design patterns, general & execution flow, improvement areas |
| [docs/CLASSES.md](docs/CLASSES.md) | Components by package/class and the data model |
| [docs/API.md](docs/API.md) | MLDonkey protocol (opcodes), command-line arguments (no REST API) |
| [docs/PROTOCOL.md](docs/PROTOCOL.md) | Every message of the MLDonkey GUI protocol, with its fields in order |
| [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) | Configuration, dependencies, and how to build/run/test/extend |
| [docs/LINUX-TESTS.md](docs/LINUX-TESTS.md) | How to install and open the Linux packages in clean systems, with Docker |
| [docs/HISTORY.md](docs/HISTORY.md) | Version lineage and decompilation provenance |

## 🔧 Building

Requires **JDK 17+** and Maven; the pom auto-selects the SWT fragment for your OS/arch
(verified in CI on Windows and Linux). Building the Windows `.msi` installer
additionally needs **JDK 25** and **WiX 6** — see
[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for the packaging toolchain.

```bash
mvn clean package    # -> target/sancho-<version>.jar (+ the self-contained -all uber-jar)
mvn exec:java        # run
```

Native packages (MSI / DEB / RPM / DMG / app-image) are built with `jpackage`:

```powershell
pwsh tools/build-app.ps1 -Type msi      # or deb / rpm / dmg / app-image
```

Full build detail — VS Code F5 setup, the unsigned-JFace/`local-repo` strategy, native
packaging, silent MSI install, CI/CD and the legacy AppImage — is in
**[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md)**.

## 🔗 File & protocol associations (Windows)

Sancho can register `.torrent` files and the `ed2k:` / `magnet:` / `sig2dat:` / `sfdl:`
protocols so double-clicking one hands it straight to the MLDonkey core
(`sancho.exe -l "%1"`, `S_DLLINK`) without opening the full GUI:

- **MSI installer:** a setup checkbox (on by default) registers them; skip it silently with
  `msiexec /i sancho-<ver>-win64.msi /qn REGISTERASSOC=0`.
- **Any build:** *Preferences → Windows registry* shows each association's current
  state (Sancho / another app, user vs. machine) and registers **per-user** (`HKCU`, no
  elevation) or, with *"Register for all users"*, machine-wide (`HKLM`, needs admin).
- On Windows, Sancho **checks associations at startup** and offers to create any that are
  missing (a checkbox turns the check off).

The steps are in the [guide](docs/guide/links.md). Silent-install options and the internals are in
[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) and [docs/API.md](docs/API.md#43-command-line-arguments).

## 🖥 Running

- **Windows:** `sancho.exe` (from a Release or `tools/build-app.ps1`), or
  `java -jar target/sancho-<version>-all.jar`.
- **Linux / macOS:** `mvn clean package` picks your platform's SWT automatically;
  run with `mvn exec:java` or `java -cp target/classes:<deps> sancho.core.Sancho`.

Sancho needs a reachable **MLDonkey core** to do anything useful; configure the
host/port and login in the window of the first start, or later in *Tools → Host manager*.

## 🧩 Original software & license

Sancho was originally developed by **Rutger M. Ovidius (2004–2005)** and
distributed under the **Common Public License (CPL)**. The original site is gone
but preserved via the Internet Archive:
<https://web.archive.org/web/20190304231314/http://sancho.awardspace.com/>

Bundled/used third-party components remain under their own licenses: Eclipse
SWT/JFace (EPL/CPL), GNU Trove (LGPL), JSch (BSD-style) and JNA (Apache 2.0 / LGPL). See
[LICENSE](LICENSE) and [sancho-src/CPL.txt](sancho-src/CPL.txt).
The upstream project's original changelog (2004–2006) is preserved at
[`appimage/usr/bin/distrib/ChangeLog`](appimage/usr/bin/distrib/ChangeLog).
