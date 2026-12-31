# Version history & provenance

[← Overview](OVERVIEW.md) · [Architecture](ARCHITECTURE.md) · [Classes](CLASSES.md) · [API](API.md) · [Development](DEVELOPMENT.md)

> Per-release change detail is in [`../CHANGELOG.md`](../CHANGELOG.md) and on the
> [Releases](https://github.com/vsc55/sancho-p2p/releases) page (both authoritative). This page
> records the version lineage and the decompilation provenance.

## 6.1 Provenance

`sancho-src/src` on `main` is **not** authentic source. It was recovered by decompiling the last
published `0.9.4-59` binary (Vineflower) and then ported to modern SWT/JFace. It includes features that
were recovered by decompilation with no preserved authentic source (web browser, network stats, file
comments; the decompiled IRC client was later removed). For the genuine early source, use the
`0.9.4-23` tag.

**Reconstruction caveats:**

- The GCJ-only `Prov` bootstrap is a no-op stub.
- `MyMenuManager` / dynamic field-editor clearing use reflection over JFace internals.
- The removed SWT Mozilla backend is mapped to Edge on Windows.

## 6.2 Version lineage

Sancho used a `0.9.4-NN` snapshot scheme, later switched to plain-incrementing versions
(`0.9.5`, `0.9.6`, …). `main` always holds the newest modernized build.

| Version | What it is | Where |
| --- | --- | --- |
| `0.9.4-23` | Early **authentic** hand-written source | [`0.9.4-23`](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-23) tag — `git checkout 0.9.4-23` |
| `0.9.4-59` | Last **published** binary (source lost); recovered by decompilation | [`0.9.4-59`](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-59) tag / `decompiled-0.9.4-59` branch |
| `0.9.4-60` | First **modernized** build: decompiled `-59` ported to modern SWT/JFace + JDK 17, plus bug fixes | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-60) |
| `0.9.4-61` | Maintained **JSch** fork + CI build check | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-61) |
| `0.9.4-62` | **Cross-platform** release artifacts (Windows / Linux / macOS) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-62) |
| `0.9.4-63` | Self-contained **uber-jar** (one-file `java -jar`) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-63) |
| `0.9.4-64` | Dropped `gnu-regexp` for the JDK's `java.util.regex` | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-64) |
| `0.9.4-65` | Release pipeline off deprecated Node-20 artifact actions | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-65) |
| `0.9.4-66` | macOS external-link fix, platform-code cleanup, Dependabot | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-66) |
| `0.9.4-67` | Windows **`.msi` installer** (optional association prompt + silent-install support) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-67) |
| `0.9.4-68` | Cleaner build output (shade + checksum warnings), serialized release runs | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-68) |
| `0.9.4-69` | Startup toolbar fix, real build version in the title, Edge web browser on Windows | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-69) |
| `0.9.4-70` | Latent-bug sweep (core spawn, Linux links, sort contracts, leaks), local stable sort, pure `java.util.regex` | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-70) |
| `0.9.4-71` | Virtual-table render fix (stale/duplicate/stuck rows), IRC nick + connect-dialog fixes | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-71) |
| `0.9.4-72` | Audit sweep: tree render, UI-freeze fixes, numeric overflows, ~6 dialog defaults, IRC, browser/DnD, tray & protocol-parsing regressions, cross-platform (macOS ⌘, Linux preview/tray) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-72) |
| `0.9.4-73` | Working localization: translations bundled in the jar, language picker fixed, dialog buttons + Preferences window + stray strings routed through i18n, all 14 locales updated (es_ES 100%) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-73) |
| `0.9.4-74` | Audit fixes: DecimalFormat data race, Windows-registry crash, Download-Complete parse crash, chunk-image cache leak, ETA sort + robustness guards | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-74) |
| `0.9.4-75` | **IRC client removed** (drops the abandoned `pircbot` dependency); decompiler cleanup begun — inner classes merged back + descriptive variable names across `sancho.core`/`utility`/`model` + JFace viewers; per-user Windows association via `reg.exe` | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-75) |
| `0.9.4-76` | **Decompiler cleanup finished** — every split `$` inner-class file merged and all `varN` renamed tree-wide; update check moved to the **GitHub releases API** (+ interactive Help-menu check); Preferences dialog i18n/UX (localized `Core:` sections, translated/relabelled buttons, dependent checkboxes); configurable advanced-search formats | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-76) |
| `0.9.4-77` | Silent-failure fixes: installed-MSI Windows association now writes its `.reg` to a writable temp dir (+ warning on failure), failed screenshot save reports an error dialog | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.4-77) |
| `0.9.5` | **Plain incrementing version scheme** (drops the `0.9.4-<build>` suffix); fixes installers refusing to upgrade an existing install (the internal version was frozen at `0.9.4`, so the MSI ProductVersion never rose) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.5) |
| `0.9.6` | **Windows associations: status + startup check** — the *Windows Registry* page shows each protocol/`.torrent` association's current state (Sancho / another app, user vs. machine); a startup check offers to create missing ones (or stop asking); toggle in Preferences | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.6) |
| `0.9.7` | **Documentation & housekeeping** — new `docs/` technical documentation set (Mermaid diagrams) + slimmed user-focused README; pruned the legacy `appimage/` bundle; removed a dead preference key; fixed the VS Code workspace encoding (default UTF-8, ISO-8859-1 only for `.properties`) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.7) |
| `0.9.8` | **Bug/UX fixes** — clicking a client/download row no longer crashes (`IndexOutOfBoundsException`) or loses its right-click menu (lazy-table selection resolved from the rendered `TableItem`); detail-dialog field labels no longer clip; column-selector + Link Ripper windows are resizable; dropped useless `String.intern()` from the hot display formatters/label providers (22 files) | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.8) |
| `0.9.9` | **Multilingual Windows MSI** — one installer that shows its UI in the machine's Windows language (en/de/es/fr/it/ja/pt/zh), auto-selected via embedded language transforms; the associations checkbox is now localized too | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.9) |
| `0.9.10` | **Installer toolchain modernized** — WiX 3.14 (end-of-life) → WiX 6 and jpackage JDK 21 → 25; the custom installer sources are WiX 4+ syntax and the multilingual step no longer needs the removed `light`/`torch`. The MSI also shrank 67.8 → 53.3 MB | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.10) |
| `0.9.11` | **Stale associations are detected again** — an association left pointing at an uninstalled Sancho reported as correctly registered, so the app could neither show nor repair it (and, being under `HKCU`, it hid the machine-level entry a reinstall writes); the startup check now offers to recreate it | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.11) |
| `0.9.12` | **UI fixes** — section buttons no longer paint a black/white box behind the 32-bit icons (Transfers/Search/Console) when active or hovered; the tray icon no longer opens a half-built empty window when double-clicked during the startup splash | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.12) |
| `0.9.13` | **Transfers-tree crash fixed** — removing a download source could throw "Widget is disposed" out of the event loop and kill the app: `CustomTreeViewer.myClear()` touched `TreeItem`s left stale in its caches by SWT's own row recycling, the one map reader in the class that did not check `isDisposed()` | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.13) |
| `0.9.14` | **GUI protocol 42** — when the core reports that logins are temporarily locked after too many failed attempts, the login dialog says so and for how long instead of "Invalid login!", and automatic reconnection counts down to the end of the lock; cores speaking protocol 41 or older behave as before | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.14) |
| `0.9.15` | **GUI protocol 43, Core options page and file details fixes** — when the core reports that it refused a request, the status bar says so; the "Core" options pages open again when the core sends an option without its description and default value (they failed with a `NullPointerException`); the Pause/Resume, Cancel and Commit buttons of the file details window follow the state the core reports instead of changing on click, so a refused request no longer leaves them wrong | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.15) |
| `0.9.16` | **Errors and warnings stand out in the console** — the lines in which the core reports an error or refuses a request are shown in bold orange, and its warnings in bold yellow, with both colors in the display preferences; the status bar also has its own texts for refused changes to the friends list; no more error window at login when the core already has friends, and "Add server.met" remembers the last link used instead of suggesting a dead address | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.16) |
| `0.9.17` | **GUI protocol 44, users and groups** — a new window in the Tools menu to add, edit, rename and delete the users and groups of the core and to change passwords; users who are not administrators can change their own data. The owner and the group of a download are chosen from the same lists. It needs a core that speaks protocol 44 | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.17) |
| `0.9.18` | **Links to the home page and bug reports** — *Help → Homepage*, the *About* window and the web browser tab open the new documentation site instead of the original one, which no longer exists; *Help → Feedback* and the error window open the issues of this project instead of an email to the original author; *Help → Donate* is gone | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.18) |
| `0.9.19` | **Reconnection fix and `sig2dat:` notice** — going back to Servers, Shares or Rooms after a reconnection no longer fails with "Widget is disposed"; Sancho says when a `sig2dat:` link cannot be sent because the core does not have the Fasttrack network | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.19) |
| `0.9.20` | **Shares and uploads by permission, and refused commands in the status bar** — the Shares tab and the uploads panel of Transfers are hidden for users whom the core does not let see them, for whom they were always empty (needs GUI protocol 44); when the core refuses a console command sent by a button, such as *Reshare directories*, the status bar says so, not only the console; "Remaining" no longer goes negative when the core reports more data than the size of the file; *Users and groups* is only in the menu of administrators, and the other users have *Edit profile*, for their mail and password; the members of a group are chosen in the group; any shared file has details, with its hashes, a button to copy the ed2k link and the users who are downloading it; the windows have the new common look (users and groups, the ones that ask for a value, the details, the ones of the Tools and Help menus, the first start, the host manager, the preferences, the questions and the notices); the host manager can connect to the selected core; when there is no connection, the notice says why and lets you try again or change it; restoring the default options no longer changes the ports at random; deleting a history asks first; `https://` addresses of `.torrent` files work, also in the link extractor, because Sancho downloads them for the core, and a site with a certificate that is not valid can be allowed; the status bar says if the core cannot use any tracker of a new torrent; a file brought from the core can no longer be saved out of the chosen folder; the error report no longer has the folder of the settings | [Release](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.20) |
