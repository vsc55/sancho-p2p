# Development guide, configuration and dependencies

[← Overview](OVERVIEW.md) · [Architecture](ARCHITECTURE.md) · [Classes](CLASSES.md) · [API / Protocol](API.md)

---

## 5.1 Configuration

### 5.1.1 Version (`version.properties`)

`sancho-src/src/sancho/version.properties` contains `version=${project.version}` and is **filtered by
Maven** at build time (a second, filtered `<resource>` in `pom.xml`). At runtime,
`VersionInfo.readBuildVersion()` (`VersionInfo.java`) reads it from the classpath, guards
against the unfiltered `${...}` placeholder and falls back to `"0.9.4-dev"`. **It is not an i18n
bundle.**

### 5.1.2 Application preferences

Two stores coexist:

- **Own store** — a JFace `PreferenceStore` backed by a `sancho.pref` file, owned by the static
  `PreferenceLoader` (`sancho/view/preferences/PreferenceLoader.java`). `initialize()`
  locates/creates the file (CWD or home); `setDefaults()` declares **hundreds** of typed
  defaults (geometry, colors, fonts, sash orientation, bandwidth presets, tab definitions…). Typed
  accessors `loadBoolean/Int/String/Color/Font/Rectangle/StringArray`. Persistence with `saveStore()`.
  The store is a `SettingsStore`: it writes its version in `settingsVersion`, and `open()` copies the file to `backup/` when
  another version wrote it, before `initialize2()` converts anything (the last 5 are kept, and they are exact copies: never
  change them). If the version is newer, it asks first (`askAboutNewer`, with the copies of `SettingsCopies.getCopiesFor` to choose one), except when Sancho only sends links (`-l`). It saves to a temporary file and then moves it. A file that cannot be opened is never overwritten.
  `SettingsCopies` has all the copies, whose type, version and time are only in the name of the file: `sancho-<version>-<time>.pref`,
  `scheduled-sancho-...` and `manual-sancho-...`. `CopyScheduler` makes the scheduled ones, in another thread because the folder can be
  in a computer that does not answer, and only if `hasSameSettings` says that something changed (it compares the values, because the file
  has the date and encrypts the passwords in another way each time). `getRules` says which ones are kept. To go back to one,
  `SettingsStore.restore` writes it, saves nothing else, and `Sancho.restart` opens the program again with the same arguments.
  The passwords (`hm_N_password`, `hm_N_ssh_pass`, `hm_N_ssh_proxy_pass`) are only encrypted in the file: the store has them in clear in
  memory. `PasswordCipher` uses DPAPI in Windows (`WindowsDataProtection`, prefix `{dpapi}`), and AES-GCM with the key of
  `sancho.key` in the others (prefix `{aes}`). A new preference with a password has to be added to `PASSWORD_NAMES`.
- **Core options** — `MLDonkeyPreferenceStore` adapts the live `OptionCollection`; editing a
  "core" page mutates the core, not the local file.

Home directory: `VersionInfo.getHomeDirectory()` = the `homeDirectory` pref if set, else
`user.home/.sancho/` (`VersionInfo.java`). Associated files: `sancho.dls` (download log),
`.lock` (single instance), `exit.log`/`console.msg`.

### 5.1.3 Internationalization (i18n)

- `SResources` (`sancho/view/utility/SResources.java`) loads the `sancho` `ResourceBundle` (base
  `sancho.properties` + 14 locale variants = **15 files** under `sancho-src/src/`).
- Language is chosen **only** by the `locale` preference (or `-f xx_XX`), **never the OS locale**: a
  custom `ResourceBundle.Control` disables the default-locale fallback (`getFallbackLocale`→`null`). Empty locale → English base.
- A `sancho_<locale>.properties` in the home directory **overrides** the jar copy.
- **Encoding constraint:** the `.properties` are decoded as **ISO-8859-1** (standard
  `PropertyResourceBundle`); non-Latin1 characters must be `\uXXXX`-escaped. This is implicit
  (deducible from the standard-`Control` usage), not commented. **When editing a `.properties` file
  with accents, keep it ISO-8859-1 and use `\uXXXX` escapes.**

### 5.1.4 Environment / system properties

- `-Duser.dir=$ROOTDIR` is set by the jpackage launcher, only on Windows, so the registry page derives the correct
  executable path (`build-app.ps1`). In Linux the launcher leaves `$ROOTDIR` as it is, and Java does not start.
- `jpackage.app-path` is set by jpackage on the installed launcher → the association resolves to the
  real `sancho.exe` (unset under `java -jar`, then it falls back to `user.dir`).
- `SwissArmy.replaceEnvVars` expands `%VAR%` via `System.getenv` in preference paths.
- _Not deducible from code:_ there is no `application.properties`/`.yml` (this is not Spring);
  configuration is the `PreferenceStore` + the filtered `version.properties`.

---

## 5.2 Dependencies

Declared in `pom.xml`.

| Dependency | Version | Purpose |
|---|---|---|
| `org.eclipse.platform:${swt.artifactId}` | 3.124.0 | **SWT** — native widgets; **signed** fragment per OS/arch (profiles in `pom.xml`) |
| `org.sancho.thirdparty:org.eclipse.jface` | 3.31.0-**unsigned** | **JFace** — viewers/dialogs/preferences; **unsigned** because classes are injected into `org.eclipse.jface.viewers` (`local-repo/`, regenerated by `tools/unsign-libs.ps1`) |
| `net.sf.trove4j:trove4j` | 2.1.0 | Primitive collections (`TIntObjectHashMap`, `TIntArrayList`, procedures) — the model's collection backbone |
| `com.github.mwiede:jsch` | 0.2.23 | **SSH** (maintained fork of the abandoned `com.jcraft:jsch`, same package) — tunnel to the core |
| `net.java.dev.jna:jna` | 5.17.0 | Calls **DPAPI** in Windows, to encrypt the saved passwords |

Maven plugins: `maven-compiler-plugin` 3.13.0 (release 17, `-nowarn`), `maven-jar-plugin` 3.4.1
(Main-Class `sancho.core.Sancho`), `maven-shade-plugin` 3.6.0 (uber-jar), `exec-maven-plugin` 3.2.0
(`mvn exec:java`).

---

## 5.3 Developer guide

### 5.3.1 How to build

Requirements: **JDK 17+** and Maven on the PATH.

```bash
# Compile (SWT profile auto-selected by OS/arch)
mvn -o compile -DskipTests

# JAR + self-contained uber-jar (target/sancho-<ver>-all.jar)
mvn -B -ntp clean package
```

Notes:
- The `...org.eclipse.swt.${osgi.platform}` resolution error is **benign**.
- For a clean class build, `rm -rf target/classes` and compile (avoid `mvn clean`, which can fail
  deleting a locked `target/dist/sancho/sancho.exe`).
- Profiles auto-select the SWT fragment (`swt-windows`, `swt-linux-x86_64`, `swt-linux-aarch64`,
  `swt-mac-x86_64`, `swt-mac-aarch64`); override with
  `-Dswt.artifactId=org.eclipse.swt.<ws>.<os>.<arch>`.

### 5.3.2 How to run

```bash
# Via Maven
mvn exec:java

# Uber-jar (needs only a JRE; it is platform-specific)
java -jar target/sancho-<ver>-all.jar

# With arguments (see API.md)
java -jar sancho.jar -H host:4001 -u user -p pass
```

From VS Code it can be launched with F5 (uses the jar / `sancho.core.Sancho` class).

### 5.3.3 Native packaging

`tools/build-app.ps1` (pwsh 7+, jpackage; requires JDK 17+ and Maven — but the Windows `msi`
needs **JDK 25** + **WiX 6**, see the toolchain note below; Linux `deb`→dpkg/fakeroot,
`rpm`→rpmbuild):

```powershell
pwsh -File tools/build-app.ps1 -Type app-image   # portable
pwsh -File tools/build-app.ps1 -Type msi         # Windows installer (custom WiX)
pwsh -File tools/build-app.ps1 -Type deb         # / rpm / dmg / pkg / exe
```

The script gives jpackage the list of Java modules (`--add-modules`), because the names of the days and months in other languages are
in `jdk.localedata`, which is not one of the usual ones. Only the languages of Sancho are included. A new language has to be added to
`$languages`, and a library that needs another module, to the list: `jdeps -s` says which ones it uses.

jpackage's numeric version comes from the `pom` (**plain-incrementing** scheme, e.g. `0.9.6`) because
the MSI major upgrade requires the ProductVersion to **increase** each release (otherwise error 1638).
macOS passes `1.0.0` (it rejects a leading zero).

**Linux packages.** jpackage takes the dependencies from the libraries of the computer that makes the package, and does not see that
SWT needs GTK. So the ones of the `.deb` are written in `packaging/linux/control`, with the names of several versions of Debian and
Ubuntu, and the one of the `.rpm` in `build-app.ps1`. `packaging/linux/postinst` is the template of jpackage for the `.deb` with one more line, for the
systems without a desktop. A new JDK can change its templates: compare them when you change it. To install and open the packages in clean
systems, see [Test Sancho in Linux](LINUX-TESTS.md).

**Silent / unattended MSI install (Windows):**

```powershell
msiexec /i sancho-<ver>-win64.msi /qn                     # silent per-machine install (associations on)
msiexec /i sancho-<ver>-win64.msi /qn REGISTERASSOC=0     # without registering associations
msiexec /i sancho-<ver>-win64.msi /qn INSTALLDIR="C:\Apps\Sancho" /l*v install.log
msiexec /x sancho-<ver>-win64.msi /qn                     # silent uninstall
```

`REGISTERASSOC` (public property): `1` (default) registers the `.torrent`/ed2k/magnet/sig2dat
associations, `0` skips them; in an interactive install it maps to the setup dialog checkbox. The
install is **per-machine** (writes `HKLM`), so a silent install needs an elevated/admin context.
`msiexec` flags: `/qn` no UI, `/qb` basic UI, `/norestart`, `/l*v <file>` full log.

**Multilingual MSI (single installer, auto-selected by OS language).** The `.msi` is one file that
shows its UI in the machine's Windows language — **en** (base) + **de, fr, it, ja, pt (Portugal 2070 +
Brazil 1046), zh, es**. Windows Installer applies the embedded transform whose LCID matches the OS UI
language at install time, falling back to English; there is no language prompt and no per-language
download. Build flow (in `build-app.ps1 -Type msi`, after jpackage):

1. jpackage builds the base **en** MSI with `--temp target/wix-work` (keeping `config/` and the staged
   app image) and `--verbose`, whose log is captured to `target/jpackage-msi.log`.
2. `tools/wix-multilang.ps1` recovers jpackage's **own `wix build` command line** (and working
   directory) from that log and replays it once per culture, changing only `-culture`, `-loc` and
   `-out`. Replaying rather than re-deriving the command matters: jpackage passes ~20 `-d` defines, and
   the `JpProductCode` among them **must** match the base MSI or the transforms are invalid. A shared
   `-cabcache` keeps the ~50 MB cabinet from being recompressed for every language.
3. Each language MSI is diffed against the base with `Database.GenerateTransform` (+
   `CreateTransformSummaryInfo`) — the WindowsInstaller COM equivalent of the WiX 3 `torch`, which
   WiX 4+ removed — producing one `.mst` per language.
4. `tools/wix-embed-transforms.vbs` (WindowsInstaller COM, via `cscript` — no Windows SDK scripts
   needed) embeds each `.mst` as an LCID-named sub-storage and sets the package `Template` language list.

Localization strings live in **two** places, and the split matters:

- `packaging/windows/wix/MsiInstallerStrings_en.wxl` — the base English override, inside jpackage's
  `--resource-dir`. It carries the custom `!(loc.SanchoRegisterAssociationsLabel)` token (the
  associations checkbox in `ShortcutPromptDlg.wxs`) so jpackage's own build resolves it.
- `packaging/windows/wix-lang/MsiInstallerStrings_<culture>.wxl` — the extra languages, **kept OUT of
  `--resource-dir` on purpose**: jpackage auto-discovers every `MsiInstallerStrings_*.wxl` under
  `--resource-dir` and, on finding a locale it does not bundle (e.g. `es`), makes it the primary culture
  and mis-builds. de/ja/zh reuse jpackage's bundled translations; es/fr/it/pt are hand-authored (the
  standard dialog buttons still come free from WiX's `WixUIExtension`).

**To add a language:** drop a `MsiInstallerStrings_<culture>.wxl` in `packaging/windows/wix-lang/` and
add a row to the `$EXTRA` table in `wix-multilang.ps1` (a language may map to several LCIDs, as `pt`
does). Then update the expected-LCID list in the release.yml verification step.

> **Toolchain:** the Windows installer is built with **JDK 25** + **WiX 6** (the `wix` dotnet tool:
> `dotnet tool install --global wix --version 6.0.2`, plus `wix extension add --global
> WixToolset.Util.wixext/6.0.2` and `.../WixToolset.UI.wixext/6.0.2` — jpackage passes those with
> `-ext`, and extensions are registered per wix version). The custom `.wxs` files are WiX 4+ syntax,
> so an older JDK whose jpackage drives WiX 3 (`candle`/`light`) will not build them.
>
> **Why 6.0.2 and not 7:** WiX 7 refuses to run until its _Open Source Maintenance Fee_ EULA is
> accepted (`error WIX7015`), which a public CI build cannot do; 6.0.2 is the newest usable release.
>
> Also note PowerShell's COM cannot set MSI indexed record properties (`StringData(i)=x` →
> `DISP_E_TYPEMISMATCH`), which is why the transform embedding is done in VBScript.

**AppImage (legacy):** an AppImage of the older (pre-modernization) build can be generated from the
`appimage/` AppDir — `./appimagetool-x86_64.AppImage Sancho.AppDir/` → `Sancho-x86_64.AppImage`. Kept
for preservation only; the maintained Linux artifacts are the `.deb`/`.rpm`/app-image above.

#### The icon of Sancho

`ProgramIcon` draws it. The files that the installers and the documentation need (`packaging/windows/sancho.ico`,
`packaging/macos/sancho.icns`, `packaging/linux/sancho.png`, `docs/img/logo.png` and the ones in `appimage/`) are made
with that drawing. After changing it, build the jar and run:

```bash
java -cp target/sancho-<version>-all.jar tools/MakeIcons.java
```

### 5.3.4 How to run tests

- **There are no unit tests in the tree.** No `src/test`, no test dependencies (JUnit/TestNG) in
  `pom.xml`; builds use `-DskipTests`.
- The existing automated verification is an **MSI smoke-test** in CI (`.github/workflows/release.yml`):
  silent install, checks the `.exe` and the association registry keys, uninstalls, and reinstalls with
  `REGISTERASSOC=0`. A preceding step also **verifies the MSI is multilingual** (reads the `Template`
  summary language list and counts the embedded transform sub-storages against the expected set).
- The Linux packages are installed and opened in Docker containers with `tools/linux-test/run.sh`, by hand: see
  [Test Sancho in Linux](LINUX-TESTS.md).
- The CI regression check is a `mvn clean package` on Linux (`build.yml`).
- _Not deducible from code:_ any manual test strategy beyond the above.

### 5.3.5 CI/CD

| Workflow | Trigger | Does |
|---|---|---|
| `build.yml` | push to `main` (ignores `**.md`, `appimage/**` and the documentation; skips `Release …` commits), PRs, manual | `mvn -B -ntp clean package` on Ubuntu/JDK 25 (regression guard) |
| `release.yml` | push of tag `v*` or `[0-9]*`; `test*` tag or manual = dry run | Creates the release with `CHANGELOG.md` notes, a Win/Linux matrix (macOS is commented out for now, because GitHub does not assign a runner to it; JDK 25; Windows also installs the WiX 6 dotnet tool) packaging the multilingual MSI + ZIP/DEB/RPM + uber-jars, a multilingual-MSI check + MSI smoke-test, and uploads 6 assets |
| `docs.yml` | push to `main` or PR that touches `docs/`, `CHANGELOG.md`, `mkdocs.yml` or `tools/docs/`, manual | Builds the documentation site and, from `main`, publishes it on GitHub Pages (see §5.3.7) |

**Dry-running a packaging change:** push a tag starting with `test` (`git tag -f test && git push -f origin test`).
The whole matrix builds and the MSI is generated, multilingual-checked and smoke-tested exactly as for a
real release, but no GitHub Release is created or uploaded to — the packages are attached to the workflow
run as artifacts (`packages-<os>`, kept 14 days) instead. A manual `workflow_dispatch` run behaves the same.

**Publishing a release:** bump `<version>` in `pom.xml`, turn `## [Unreleased]` in `CHANGELOG.md` into
`## [x.y.z] — date`, commit, `git tag x.y.z`, push branch + tag → triggers `release.yml`.

**Issue forms:** `.github/ISSUE_TEMPLATE/` has the forms that GitHub shows for a new issue. The error window of
Sancho opens `bug_report.yml` by its name, so do not rename that file.

### 5.3.6 How to add new functionality

**Add a new table/view (the most common case):** replicate the **MVC quartet** (see
[CLASSES.md §3.1.3](CLASSES.md#313-package-sanchoview-ui)) in a new `sancho.view` subpackage:

1. `XxxTableView extends GTableView` — define `columnIDs`/`columnLabels`/`columnDefaultWidths`,
   `createColumns`, and return the content/label/sorter/menu provider.
2. `XxxTableContentProvider extends GTableContentProviderOM` — `getElements` from the model
   collection's `ObjectMap`; react in `onUpdate` (add/update/remove) **always inside `asyncExec`**.
3. `XxxTableLabelProvider extends GTableLabelProvider` — `getColumnText(elem, colIndex)`.
4. `XxxTableSorter extends GSorter` — `_compare(...)` per column (use the typed comparators:
   `compareInts/Longs/Percents/Strings/Addrs/…`).
5. `XxxTableMenuListener extends GTableMenuListener` — context menu / keys.
6. Mount it in a `ViewFrame` inside a tab (`AbstractTab`), or register a new tab in
   `MainWindow.addTab` + `ALL_TAB_IDS`.

**Project rules (important):**

- **Never introduce decompiler `var1`/`var2`/… variable names** in new or edited code: use descriptive
  names. When re-merging/rewriting a class, rename **all** its `varN`. (See
  [ToDo.md](../ToDo.md).)
- **`.properties` with accents: ISO-8859-1 + `\uXXXX` escapes** (see §5.1.3). Do not edit them with
  tools that rewrite to UTF-8.
- UI marshalling: any widget update from the core thread must be inside `asyncExec` and re-check
  `isDisposed()`.
- New i18n keys: add them at least to `sancho.properties` (English base) and `sancho_es_ES.properties`. The other
  locales are complete since 0.9.20 (translated with AI, not reviewed): a key that they do not have is shown in English.
  If you change the meaning of an English text, change its translations too. `p.node.section.*` (the sections of the
  core) are only in the locales: in English the name comes from the core.

**Add support for a new protocol opcode:** a `case` in `MLDonkeyCore.processMessage`
(`sancho/core/MLDonkeyCore.java`) routing to the matching collection, and/or a `send((short)N, …)`
for the outbound direction. Prefer using/adding the constant in `OpCodes` over a literal.

### 5.3.7 Documentation site

The pages in `docs/` are published at <https://vsc55.github.io/sancho-p2p/> with
[MkDocs](https://www.mkdocs.org/) and the [Material](https://squidfunk.github.io/mkdocs-material/)
theme. The same files are readable on GitHub. To see the site while you edit (Python 3.12+):

```bash
python -m venv target/docs-venv
target/docs-venv/Scripts/pip install -r tools/docs/requirements.txt    # Linux/macOS: bin/ instead of Scripts/
target/docs-venv/Scripts/python -m mkdocs serve                        # http://127.0.0.1:8000/sancho-p2p/
```

Before you commit, `python -m mkdocs build --strict` must finish without warnings. It checks every link
between pages, including the anchors, and `docs.yml` runs the same command. The result goes to `site/`,
which Git ignores.

- **User pages** are in `docs/guide/`, and **images** in `docs/img/`. Screenshots use made-up example data:
  never publish one with the real files, addresses or users of somebody.
- **A new option** of the preferences needs its row in `docs/guide/options.md`, with its default value, and a new picture of
  its tab.
- **A new page** must be added to `nav` in `mkdocs.yml`.
- **Home page:** `docs/README.md`, which is also what GitHub shows when you open the folder.
- **Changelog page:** `tools/docs/hooks.py` creates it from `CHANGELOG.md`, so there is nothing to copy.
  In the site, that file also turns the links to files outside `docs/` into links to GitHub.
- **Diagrams** are Mermaid blocks, which the browser draws, so `--strict` does not find their errors: open the page to
  check them. In a `sequenceDiagram`, do not write `;` in the texts, because it ends the instruction.
- **Versions** of MkDocs and the theme are fixed in `tools/docs/requirements.txt`.
