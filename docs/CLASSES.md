# Components and data model

[← Overview](OVERVIEW.md) · [Architecture](ARCHITECTURE.md) · [API / Protocol](API.md) · [Development](DEVELOPMENT.md)

> The **main** classes per package are documented (not all 429).

---

## 3.1 Components

### 3.1.1 Package `sancho.core`

Purpose: entry point, core-connection lifecycle and the protocol reader loop.

| Class | Purpose |
|---|---|
| `Sancho` | Entry point (`main`); argument parsing, single instance, splash, `Display`, spawn/connect orchestration, and the app's **global static state** + helpers |
| `CoreFactory` | Base connection manager: opens the TCP socket, creates/authenticates the `MLDonkeyCore`, runs the connect/retry loop on a daemon thread, mediates all dialogs (splash, wizard, password), and observes the core for disconnects |
| `SSHCoreFactory` | Subclass that first opens an **SSH tunnel (JSch)** (local port forward, HTTP/SOCKS proxy) before `super.startCore()`; the concrete factory instantiated by `main` |
| `MLDonkeyCore` | The live connection: reader thread `run()`, handshake, opcode dispatch (`processMessage`), outbound `send`, 777 ms polling `Timer` |
| `MLDonkeyCoreMonitor` | Minimal subclass (mode `-m`): only protocol, "bye" and client statistics |
| `ICore` | Interface (`extends Runnable`): observers, connection state, protocol/version, the 13 collection getters, `send`, `setActiveTab`, `updatePreferences` |
| `Prov` | No-op stub (reconstructed) for GCJ internals; only referenced under an `isGNU()` that is never true on a stock JRE |

**Dependencies:** `sancho.model.mldonkey.*` (collections `processMessage` routes to),
`sancho.model.mldonkey.utility.*` (`MessageBuffer`/`MessageEncoder`), `sancho.utility.*` (observer,
`VersionInfo`, `SwissArmy`), `com.jcraft.jsch` (SSH), `sancho.view.*` (splash, wizard, `BugDialog`, and
— questionable coupling — `instanceof SharesTab`/`TransferTab` in polling).

**Notable public API:**

- `Sancho` (all static): `main(String[])`, `getCore()`, `getCoreFactory()`, `addLink(String)`,
  `send(short[,Object[,…]])`, `pDebug(String)`, `threadException(String,Exception)`, `exit(int)`,
  `hasCollectionFactory()`, `killCoreConsole()`. State: `debug`, `noCore`, `monitorMode`, `automated`,
  `startMinimized/startTray`, `startTime`, `Display`, `CoreFactory`.
- `CoreFactory`: `initialize()`, `connect():int`, `interactiveConnect():int`, `disconnect()`,
  `startCore():int`, `successfulConnect():int`, `run()` (daemon loop), `update(MyObservable,Object,int)`
  (observer), `isConnected()`, `getCore()`, `readPreferences(int)`, mutators
  `setHostPort/setUsername/setPassword/setAutoReconnect/…`. Constants `OK=0`, `CLOSE=1`, `RETRY=2`.
- `SSHTunnel`: the JSch session of a `HostObject` (keys, proxy, local ports). `SSHQuestions` asks the user what JSch needs
  to know, and `SSHMessage` translates its texts, which are always in English.
- `ConnectionTest`: tries a `HostObject` with a connection of its own, for the test buttons of the host manager.
- `SSHCoreFactory`: `initializeSSH():int`, `disconnectSSH()`, `startCore()` (tunnel→super),
  `getHTTPPort():String`, `readPreferences(int,boolean)`; it uses `SSHTunnel`.
- `MLDonkeyCore`: ctor `(Socket, user, pass, pollMode)`, `run()`, `connect()/disconnect()`, 13 getters
  `getFileCollection()/getClientCollection()/…`, `send(short[,…])`, `setActiveTab(AbstractTab)`,
  `updatePreferences()`, state `initialized()`, `semaphore()`, `isConnectionDenied()`, `getLoginLockSeconds()`, `getProtocol()`,
  `getCoreVersion()`. `MAX_PROTOCOL = 45`.

**Thread model:** (1) SWT UI thread; (2) `CoreFactory` daemon connect thread; (3) `MLDonkeyCore` reader
thread; (4) polling `Timer` thread (777 ms); + JSch's internal threads. Background threads marshal to
the UI with `syncExec`/`asyncExec`.

```mermaid
flowchart LR
    Main["Sancho.main"] --> CF["SSHCoreFactory"]
    CF -->|startCore| SOCK["Socket"]
    CF -->|"new MLDonkeyCore(socket)"| CORE["MLDonkeyCore"]
    CORE -. addObserver .-> CF
    CORE -->|"reader thread: run()"| PM["processMessage(opcode)"]
    PM --> COLL["model collections"]
    TIMER["Timer 777ms"] -->|pollForStats / sendUpdate| CORE
```

### 3.1.2 Package `sancho.utility`

| Class | Purpose / notable API |
|---|---|
| `MyObservable` | Custom observable (replaces the deprecated `java.util.Observable`). `addObserver` (dedupe), `setChanged/hasChanged`, `notifyObservers([arg[,flags]])`: fires only if `changed`, snapshots under lock, iterates in **reverse order** (`MyObservable.java`) |
| `MyObserver` | Interface: `update(MyObservable observable, Object arg, int flags)` — the extra **`int flags`** carries the change code |
| `ObjectMap` (extends `MyObservable`) | Observable set with deltas. Constants `ADDED=0/UPDATED=1/REMOVED=2`; main map `HashMap` or `WeakHashMap`; side-maps `WeakHashMap` populated only if observed; `getAndClear{Added,Removed,Updated}` drains them |
| `VersionInfo` | Static info: `getName()`→`"sancho"`, `getVersion()` (from `version.properties`, fallback `0.9.4-dev`), `getOSPlatform()`, `getSWTPlatform()`, `hasTray()` (win32/fox/gtk), `getHomeDirectory()`, URLs of the home page, GitHub Releases and GitHub Issues |
| `SwissArmy` | Static grab-bag: human-readable sizes (`calcStringSize`, `stringSizeToLong` with a TB-overflow fix), times, rates/percents, link regexes (`parseLinks`), `replaceEnvVars` (`%VAR%`), MD4 hex, process spawning (`execInThread`), link sending (`sendLink`/`sfdl2ed2k`), and the **`disableUTF8`** flag (hidden console-decoding switch — keep it; see project memory) |
| `TrustedSites` | `https` connections to addresses that the user gives (`HttpsDownload`, `LinkRipper`): the checks of Java plus the exceptions of the user. `httpsTrustedSites` has `host:port\|fingerprint;`, with `*` for any certificate; `httpsTrustAll` accepts all. A refusal is an `UntrustedSiteException`, which `CertificateDialog.ask` shows. `VersionChecker` does not use it, so that it always needs a valid certificate |
| `HttpsDownload` | Brings what the core cannot because it has no `https`: the `.torrent` of a link (`sendLink`), which it sends like a local file, and a `server.met` (`ServerMet` reads it), whose servers it sends with the console command `n`, which does not connect to each one. It works in its own thread, except with `-l`. `ConsoleMessage` tells it when the core says that an `http` address of `sendLink` leads to `https` |
| `PasswordCipher` | Encrypts the passwords that `SettingsStore` writes, and reads them again. `{dpapi}`: with `WindowsDataProtection`; `{aes}`: AES-GCM with the key of `sancho.key` in the home directory. `decrypt` fails if another user or computer encrypted them |
| `DownloadLog` | The file of the download history, `sancho.dls`: adds a line in UTF-8, and reads the ones of old versions, in windows-1252 |
| `WindowsDataProtection` | `CryptProtectData` and `CryptUnprotectData` of Windows, through JNA. `isAvailable()` is false in the other systems |

### 3.1.3 Package `sancho.view` (UI)

#### `MainWindow` (`sancho/view/MainWindow.java`)

GUI root and **event loop**; `implements ShellListener, MyObserver, DisposeListener`. Builds: the menu
bar (`MenuBar`), a navigation cool bar (`CToolBar`), a `SashForm` with a `pageContainer` in a
**`StackLayout`** (one page per tab) and the `StatusLine` (`setText`, and `showNotice` for a text that leaves after 8 s and brings back the previous one); tray (`Minimizer`/`MinimizerTray` per
`VersionInfo.hasTray()` + pref). Registers tabs (`ALL_TAB_IDS`, 9 entries) via a reorderable
`IDSelector`. As a `CoreFactory` observer, all callbacks go through `asyncExec` and dispatch by argument
type (`File`→completed dialog, `Boolean`→connect/disconnect fan-out to every tab, `String`→status
line, `RefusedRequest`→status line notice). Global keys: `Ctrl+Shift+←/→` cycles tabs, `Ctrl/Alt+1..9` jumps, `Ctrl+T` sends torrents from
disk.

Subpackage `sancho.view.mainWindow`: `MenuBar` (File/View/Tools/Help menus, rebuilt on `menuShown`),
`CToolBar`, `Minimizer`, `MinimizerTray`.

#### Tabs (all extend `sancho.view.utility.AbstractTab`)

| Tab | Shows |
|---|---|
| `TransferTab` | Downloads as a **tree** (file + per-chunk availability), their sources/clients, uploads, pending, comments, sub-files. `FileDetailDialog` shows the clients of a download with the same `ClientTableView`, in a `FileClientsViewFrame` with its own list of them, because an `ObjectMap` tells each change to only one table. `setUploadsHidden` hides uploads and pending if `AccountCollection.canSeeUploads` says that the user cannot see them |
| `SearchTab` | Query editors (`SearchTab_Simple/_Advanced/_Audio` ← `ASearchTab`, which creates the fields and copies the common ones between tabs; the last two through `ASearchTab2`, with the limits of size, sources and results) + results per query (`ResultTableView`) |
| `ServerTab` | Known servers + users of the selected server. `AddServerDialog` adds one by its address, in a network that has servers |
| `SharesTab` | Shared/uploaded files (`UploadTableView`). `SharedFileCollection.updateUploaderCounts` counts the clients that download each one, by network and name, when the list of uploaders arrives (opcode 55). `MainWindow.updateTabs` removes it if `AccountCollection.canUseShares` says that the user can neither list nor add them (`TAB_PERMISSIONS` has the tabs that need a permission). `SharedFileDetailDialog` asks for the clients that download a file (opcode 57) while it is open, and finds them by network and name; `FileUploadersViewFrame` is their table. `ShareFolderDialog` shares a folder of the core, or stops sharing it |
| `StatisticTab` | Bandwidth graphs (`GraphCanvas`) + per-network tables |
| `ConsoleTab` | MLDonkey text console; its text is in a `ConsoleBuffer` of `MainWindow`, which it shares with the one of the status bar (`StatusConsole`) and which highlights the lines of errors, refused requests and warnings. The chats use the same class `Console`, each one with its own buffer. SWT shares the text of several `StyledText`, but not its styles, so the buffer sets them in each one. Both are hidden if `AccountCollection.canUseConsole` says so; `ConsoleMessage` still reads the texts and shows its notices. Both are a `CoreConsole`, which proposes the commands and the options of the core while the user writes: `CoreCommands` asks for them with `longhelp`, once in each connection and only when the user writes, `CommandProposals` finds what matches the line, and `ProposalPopup` paints it in a window that never takes the keyboard |
| `FriendsTab` | Friends + their dirs/files + private messages |
| `RoomsTab` | Rooms (one `CTabItem` per room) + users + chat |
| `WebBrowserTab` | Embedded browser (favorites, drag-to-download) |
| `StatusTab` | How the core is, for administrators (`AccountCollection.canSeeStatus`): version, speeds and limits (`StatusTile`), totals and full disk (`DiskSpace`), and below them `StatusPages`, with a table for each page over `StatusTable`: `VolumesTable`, and the ones that can be sorted, over `SortedStatusTable`: `ActiveNetworksTable`, `PortsTable` and `NoticesTable`. It observes `ClientStats` and `NetworkCollection`, and only works while it is the active tab. `CoreInfo` (`sancho.model.mldonkey`) asks the core for the uptime, the disks and the ports with console commands, through `ConsoleMessage.ask`, whose answers do not go to the console: when the tab opens, the disks again every 5 minutes, and with the button. `CoreDetailsDialog` shows the answer to the command `sysinfo`, which it only sends when it opens and with *Refresh*. All in `sancho.view.status` |
| `downloadComplete/*` | Completed-download history (dialog, not a main tab) |

`WebBrowserTab_win32` is deliberately disabled (32-bit COM signatures incompatible with 64-bit SWT);
the portable `WebBrowserTab` is always used (`MainWindow.java`).

#### The JFace MVC quartet (base in `sancho.view.viewer`)

Every table/tree is composed of:

| Role | Base | Responsibility |
|---|---|---|
| **View** | `GView` → `GTableView` / `GTreeView` | Owns the `StructuredViewer`, column metadata, sorter, filters, the auto-sizing dynamic column, the menu. `createContents()` is the **template method** for wiring |
| **ContentProvider** | `GTableContentProvider` → `GTableContentProviderOM` | `IStructuredContentProvider` + `ILazyContentProvider` + `MyObserver`; `getElements` pulls keys from an `ObjectMap`; `onUpdate` reacts (add/update/remove) **inside `asyncExec`**, deferring when the view is invisible |
| **LabelProvider** | `GTableLabelProvider` | `ITableLabelProvider` + `ITableColorProvider`; per-feature `getColumnText(elem, col)`; alternating row colors |
| **Sorter** | `GSorter` | `ViewerSorter` with a custom **stable merge sort** (tolerates live-mutating values that would break TimSort); typed comparators (`compareInts/Longs/Percents/Strings/Addrs/ClientStates`) |
| **MenuListener** | `GTableMenuListener` | `IMenuListener` + `ISelectionChangedListener`; menus (clipboard, UID-link submenu, web-services, select-all) and keys (Ctrl+A, Delete, F2) |

```mermaid
flowchart LR
    MODEL[("ObjectMap / model collection")]
    CP["ContentProvider (MyObserver)"]
    LP["LabelProvider"]
    S["Sorter (stable merge sort)"]
    ML["MenuListener"]
    V["View: GTableView / GTreeView"]

    MODEL --> CP
    CP -. observes .-> MODEL
    CP --> V
    LP --> V
    S --> V
    ML --> V
    V --> JF["CustomTableViewer / CustomTreeViewer (virtual)"]
```

Support: `viewer/actions` (~24 `Action`s), `viewer/filters` (`AbstractViewerFilter` +
State/Network/FileExtension/Word/Refine, serialized to prefs as ints). A `ViewFrame` sets the model
collection as input (`onConnect → gView.setInput()`); the content provider registers as a `MyObserver`
of the `ObjectMap`; core-thread mutations fire callbacks → `asyncExec` → incremental `add/update/remove`
on the virtual table. A table of the main window goes inside another window with a `DialogTableViewFrame`
(`FileClientsViewFrame`, `FileUploadersViewFrame`).

#### Injected JFace (`org.eclipse.jface.viewers`)

- `ICustomViewer` — common interface (`get/setColumnIDs`, `setInput`, `updateDisplay`, `clearAll`).
- `CustomTableViewer extends TableViewer implements ICustomViewer` — **virtual/lazy** table with its own
  `parentToItemMap`, selection marshalling, and `myClear`/`replace` fixes for stale/duplicate rows.
- `CustomTreeViewer extends TreeViewer` — analogous tree with expansion tracking
  and cell editors.

Why the injection and the unsigned JFace: see
[ARCHITECTURE §2.4](ARCHITECTURE.md#24-the-orgeclipsejfaceviewers-injection-deliberate-coupling).

#### Preferences (`sancho.view.preferences`)

- `PreferencesDialog extends HeaderDialog` — the window: the list of pages, the header of the selected one and
  the buttons. A page is created the first time that it is shown, and only the created ones are saved. The list only has the
  pages that are visible (`isVisible`, false for a network that is off), and *Save* and *Apply* need a page with changes
  (`hasChanges`). Both are checked again each time that a field tells that it was edited.
- `SettingsStore extends PreferenceStore` — the file `sancho.pref`: the version that wrote it, its copies in `backup/` and
  how it is saved without losing the old one.
- `SettingsCopies` — the copies of that file: their names, which ones there are, and the rules to keep the scheduled ones.
  `CopyScheduler` makes these when Sancho opens, when it closes and every so often.
- `CopiesPreferencePage` — the page of the copies: when they are made, and the saved ones. `CopyTimeline` draws them in a line of
  time.
- `CPreferencePage` — base of the pages: icon, title, child pages and the list of its `PreferenceField`s.
- `PreferenceTab` — a tab, or a page without tabs, with fields in groups: `addGroup`, `addCheck`, `addNumber`,
  `addText`, `addProgram`, `addFolder`, `addChoice`, `addColors`, `addFont`, and `addLine`, `addInterval` and `addCounts` for several
  short fields side by side. A label with `(*)` adds the note of the
  restart, and a text in parentheses at the end of the label of a number, such as `(seconds)`, goes after the
  number. `withHelp(key)` before one of them adds an `InfoButton` with more help.
- `PreferenceSections` — a long tab divided in sections, each one a `PreferenceTab`, with the row of buttons of
  `SectionBar` (`sancho.view.utility.dialogs`).
- `PreferenceField` — the value of a preference in its control. It only saves what the user changed.
  `PreviewProgramsField` is the one with the preview programs of each extension.
- `RootPreferencePage` — General/Downloads/Search/Console/Statistics/Servers/Rooms/Browser tabs.
  `DisplayPreferencePage` — colors and fonts.
- `MLDonkeyPreferencePage` — the pages of the core, made from its options and grouped by section or network, and
  the one with all the options and a filter. The icons of the sections and the networks are here.
- `NetworkList` — the list of the page *Networks* of the core: a row for each network, with the parts of Donkey below it and the ones
  that the core does not include at the end. `NetworkOption` has the option, the name, the icon and the text of each one.
- `CertificatesPreferencePage` — the `https` sites allowed with a certificate that is not valid (`TrustedSites`).
- `WinRegPreferencePage` (only on Windows, or with `-d`) — Windows associations (protocols and
  `.torrent`), per-association status and a startup check; backed by `WinRegAssociations` (SWT-free registry logic)
  and `AssociationChecker` (startup prompt from `MainWindow.java`).
- `MLDonkeyPreferenceStore extends PreferenceStore` — **adapter** over the live `OptionCollection`.
- `SavedOptions` — waits for the answer of the core to the options that were just saved, and opens a notice with the
  ones that it refused and `RestartDialog` with the ones that wait for a restart.

#### Connections (`sancho.view.utility.setupWizard`)

- `HostObject` — a saved connection (`hm_<i>_*` preferences), with `loadAll` and `saveAll`. The first one is the
  default.
- `HostFormDialog extends FormDialog` — base with the fields of a connection, in two tabs: the core and the SSH
  tunnel. The ones of the tunnel are disabled if it is not used.
- `SetupWizardDialog` — the steps of the first start (preference `initialized`). `ConnectionsDialog` — *Tools →
  Host manager*, also shown when a connection fails. `HostList` is its list of connections, at the left.

#### Users and groups (`sancho.view.accounts`)

The entry of the *Tools* menu is chosen each time the menu opens (`MenuBar.updateAccountsItem`, from
protocol 44). Administrators get `AccountsDialog` (*Users and groups*), which lists the users and groups of
the core; the other users get `ProfileDialog` (*Edit profile*), for their own mail and password. Both close
when the connection is lost. Each change has its own window over `AccountRequestDialog`,
which stays open until the core answers so that a refused request can be corrected: `AccountDialog`,
`ProfileDialog`, `PasswordDialog`, `RenameAccountDialog`, `DeleteAccountDialog`, `GroupDialog` and
`EditGroupDialog`. The last one also changes the members: the core keeps the groups in each user, so it sends one
request for each user that comes or goes, one after the other, and the own user last.
`FileOwnerDialog` is the *Owner and group* entry of the menu of a download, and chooses from the same
lists. Protocol:
[API §4.2.6](API.md#426-users-and-groups).

These windows have the common look of `sancho.view.utility.dialogs`, which all of them have now
(see [the list in ToDo.md](https://github.com/vsc55/sancho-p2p/blob/main/ToDo.md#common-look-of-the-windows)):

- `HeaderDialog` — base of the windows: header with icon, title and explanation, content, and a button that
  says what it does. `rememberBounds` keeps the size and position in a preference. `Tone.DANGER` is for the windows that delete something: red icon, and Enter cancels.
- `FormDialog` — over it, for the windows with fields: validation, the line that says what is wrong, and the
  usual fields (text, folder, number, slider). `validate()` returns an empty text for what is only missing.
- `DetailDialog` — over `HeaderDialog` too, for the windows that show details: facts that can be copied, titles,
  tables, and only *Close*. `AbstractDetailDialog` (`sancho.view.transfer`) adds the bars of chunks and the live
  update. `ChunkBar` paints those bars and the ones of the table with the real pixels of the screen.
- `TextDialog` and `HostDialog` — ask for one text, or for a host and a port, without a class for each case.
- `QuestionDialog` — a question with buttons that say what they do. It can have a text, a list of names, a table to
  choose one of its rows, a check and a third button. `ConfirmDialog` is the red one, before something that cannot be undone, and `NoticeDialog` only
  tells something. They replace `MessageBox` and JFace's `MessageDialog`.
- `ConnectionProblemDialog` (`sancho.view.utility.setupWizard`) — why there is no connection: try again, change the
  connection or leave. While the login is locked it counts the time that is left. `CoreFactory` opens it.
- `BandwidthDialog` — the limits of the core and the saved options (`BandwidthPreset`). `addToMenu` builds the
  bandwidth menu of the tray, the status bar and the drop box.
  `BandwidthOptionsDialog` chooses which options of the core it has.
- `CancelDownloadsDialog` (`sancho.view.transfer`) — the question before downloads are cancelled, for the menu and for the
  details of a file. `PriorityDialog` (`sancho.view.transfer.downloads`) — the priority of downloads, or how much to change it.
- `DiskItem` (`sancho.view.statusline`) — *Disk full* in the status bar, with what `DiskSpace` (`sancho.model.mldonkey`)
  understands from the texts of the core. It waits a moment before its notice, because the old texts come first.
- `NoticeHistory` (`sancho.view.status`) — the notices of the status bar since Sancho started, 500 at most. Each `Notice`
  (`sancho.core`) has a `NoticeType`: an error if something that was asked has not been done. `MainWindow` has
  it, because it must be there without the tab. `StatusLine.showNotice` adds each one, and gives it to
  `Minimizer.showNotice`: `MinimizerTray` shows it in the notifications of the system (`ToolTip` of the tray icon) if no
  window of Sancho is active and `systemNotices` is on. The ones that come in the same second go together.
  `Notice.format` splits a text with its value at the end (`What happens: {0}`) into the title and the text of the
  notification. If it cannot, or the title does not fit, the title is the type of the notice.
- `VersionDialog` — there is a newer release. `VersionChecker` opens it.
- `DialogIcon` — the icons, drawn as lines so that they are sharp at any size.
- `LineIcon` (`sancho.view.utility`) — a picture made with the lines of `DialogIcon`, for the places that need one
  (tables, menus, tabs, tool bars). It is calculated for each display scaling, and can have a mark at the bottom right.
- `InterfaceIcons` — which icon and color each key of `SResources.getImage` has: actions, states and types of file. A new
  icon goes here, not in a picture file.
- `ProgramIcon` — the icon of Sancho, drawn for each size. `tools/MakeIcons.java` makes with it the files of the
  installers and the documentation ([DEVELOPMENT §5.3.3](DEVELOPMENT.md#533-native-packaging)).
- `EnumExtension` (`sancho.model.mldonkey.enums`) — the type of a file by its extension, with its icon.
- `Splash` and `Banner` — the start window, and the logo with the name that it shares with `AboutDialog`. They are drawn too.
- `NetworkIcon` — the icon of a network with its color and the mark of its state. `EnumNetwork` says which icon and color
  each network has.
- `UnderlineTabRenderer` — the tabs inside a window.
- `InfoButton` — an "i" next to an option that shows more help about it, such as examples. It works with the
  pointer, a click or the space key.

#### i18n (`SResources`)

Single string/image registry. `getString(key)` (returns the key on a miss); registry populated in a
static initializer from the `sancho` `ResourceBundle`. Language by the `locale` pref / `-f` (never the
OS). `ImageRegistry` with the icons: `InterfaceIcons` and `NetworkIcon` draw the ones of the interface, `ProgramIcon` the
one of Sancho, and only the country flags and the logos of other programs are files (`view/img`). Encoding
details in [DEVELOPMENT §5.1.3](DEVELOPMENT.md#513-internationalization-i18n).

---

## 3.2 Data model

Package `sancho.model.mldonkey`. The model is mutated by `MLDonkeyCore`'s **single reader thread** and
observed by the UI.

### 3.2.1 Base hierarchy

| Base | Role |
|---|---|
| `AObject` (`AObject.java`) | Minimal object (only `ICore core`). Non-observable: used by `Server`, `Result`, `Room`, `User`, `Network`, `SharedFile` |
| `AObjectO` (`AObjectO.java`) | Observable: `extends MyObservable implements IObject`. Used by `Client` and `File` |
| `ACollection_Int` | Observable collection: `extends MyObservable`, wraps a Trove `TIntObjectHashMap` (id→object) |
| `ACollection_Int2` | Adds added/removed/updated delta tracking with `WeakHashMap` |
| `IObject` / `ICollection` | `read(MessageBuffer)`+`deleteObservers()` / `dispose()` |

```mermaid
classDiagram
    class MyObservable
    class AObject
    class AObjectO
    class ACollection_Int
    class ACollection_Int2
    class ObjectMap

    MyObservable <|-- AObjectO
    MyObservable <|-- ACollection_Int
    MyObservable <|-- ObjectMap
    ACollection_Int <|-- ACollection_Int2

    AObject <|-- Server
    AObject <|-- Result
    AObject <|-- Room
    AObject <|-- User
    AObject <|-- Network
    AObject <|-- SharedFile
    AObjectO <|-- Client
    AObjectO <|-- File

    ACollection_Int <|-- ClientCollection
    ACollection_Int <|-- ResultCollection
    ACollection_Int2 <|-- FileCollection
    ACollection_Int2 <|-- ServerCollection
    ACollection_Int2 <|-- SharedFileCollection
```

**Protocol-version factories** (never `new` at call sites):

- `CollectionFactory` — picks the entity subclass by `protocolVersion` (`getFile()` → `File41/…/File18/
  File`, etc.) and also owns/caches every collection. `MLDonkeyCore` makes one for each connection.
- `UtilityFactory` — picks protocol variants of wire helpers (`Addr38/34/Addr`, `Kind39/Kind`,
  `HostState21/HostState`).

This lets the app talk to cores of protocol 16–45.

### 3.2.2 Entities

| Entity | Base | Represents | Key fields |
|---|---|---|---|
| `File` | `AObjectO` + `MyObserver` | A download | `id`, `md4`, `name/names[]`, `size`, `downloaded`, `rate`, `percent`, `sources/activeSources`, `chunks/chunkAges[]/avail`, `priorityEnum`, `fileStateEnum`, `networkEnum`, `eta`, `clientWeakMap` (sources). Bitmask `changedBits` + `notifyChangedProperties()` |
| `Client` | `AObjectO` | A peer/source | `id`, `name`, `kind` (`Kind`), `stateEnum` (`EnumHostState`), `enumClientType` (SOURCE/FRIEND/CONTACT), `networkEnum`, `rating`, `avail` (fileId→availability), `clientFilesMap`. Constants `CONNECTED/DISCONNECTED/TRANSFERRING_ADD/REM/…` as `flags` |
| `Server` | `AObject` | An eDonkey/overnet server | `id`, `addr` (`Addr`), `port`, `name/description`, `numFiles/numUsers`, `score`, `stateEnum`, `preferred`, `userMap`, `networkEnum` |
| `Result` | `AObject` + `IObject_UID` | A search hit (near-immutable) | `id`, `md4`, `names[]`, `size`, `format/type`, parsed tags (`tag_bitrate/length/codec/availability`), `rating` (`EnumRating`), flags `containsFake/Pornography/Profanity` |
| `Room` | `AObject` | A chat room | `id`, `name`, `roomState` (`EnumRoomState`), `networkEnum`, `userMap` |
| `User` | `AObject` | A user | `id`, `md4`, `name`, `addr`, `port`, `serverId`, `tags[]` (shared by reference between `Server.userMap` and `Room.userMap`) |
| `Network` | `AObject` | A P2P network | `id`, `name`, `enabled`, `enumNetwork`, `uploaded/downloaded` (uint64); predicates `hasServers/hasRooms/hasUpload/hasChat/isSearchable` |
| `SharedFile` | `AObject` + `IObject_UID` + `IPreview` | A shared file | `id`, `md4`, `name`, `size`, `bytesUploaded` (uint64), `requests` |

Each entity has per-version subclasses (`File18…File41`, `Server28/29/32/40`,
`Client19/20/21/23/33/35`, `Result25/27`, `Network18/41`, `SharedFile25/31/37/41`). Non-entity objects:
`ClientStats`, `ConsoleMessage`, `Option`, and payloads `Tag`, `ClientMessage`, `RoomMessage`,
`SearchWaiting`, `NetworkStat*`.

### 3.2.3 Collections (the `ACollection_Int` pattern)

Each collection wraps a `TIntObjectHashMap` (core id → object); `synchronized final` accessors
(`get/put/remove/size/clear`). **The collection *is* the observable** that tables subscribe to.

- **Iteration = Trove visitor/procedure pattern** (no `Iterator`): `forEachValue(TObjectProcedure)` /
  `forEachEntry(TIntObjectProcedure)`; `execute(...)` returns `true` to continue, `false` for **early
  stop** (aggregators like `SharedFileCollection.CalculateTotalSize`). `retainEntries(TIntObjectProcedure)`
  prunes in place (returning `false` **removes**) — used by the core's "clean tables"
  (`ClientCollection.clean`, `ServerCollection.clean`).
- **Delta layer `ACollection_Int2`**: three `WeakHashMap`s (added/removed/updated), populated only if
  observed; the view drains them with `getAndClear*`. Extended by `FileCollection`, `ServerCollection`,
  `SharedFileCollection`. `ClientCollection`/`ResultCollection` extend the base.
- **Notification**: mutators do `setChanged(); notifyObservers()`. `FileCollection.sendUpdate()`
  **throttles** to `updateDelay*777 ms` and only if `hasChanged()` (pulsed by the core's `Timer`).
  `FileCollection` keeps `hashList` of active MD4s so `Result.isDownloading()` is cheap.

Concrete collections: `FileCollection`, `ClientCollection`, `ServerCollection`, `ResultCollection` (the
most complex: flat result map + per-search map with `ObjectMap` and cross indexes), `RoomCollection`,
`UserCollection`, `SharedFileCollection`, `NetworkCollection`, `OptionCollection`,
`DefineSearchesCollection`.

`AccountCollection` does not follow the pattern: it holds the users and groups of the core itself
(`Account`, `AccountGroup`; `User` is a user of a server or room). The core sends the whole list each time,
and each change is answered with an `AccountResult`, which reaches the observers as the argument.

`OptionCollection` uses `RestartOptions` to know which changed options wait for a restart of the core. The core
does not say which ones need it, so the list is fixed in that class. It keeps the first value that the core
sent, and compares the uptime in the BitTorrent stats to tell a restart from a lost connection.

### 3.2.4 Wire DTOs (`sancho.model.mldonkey.utility`)

| DTO | Role |
|---|---|
| `MessageBuffer` / `MessageEncoder` | Read/write the binary format (see [API §4.2](API.md#42-mldonkey-gui-protocol)) |
| `OpCodes` | Opcode constants (barely used: the code uses literals) |
| `Tag` | Typed name/value tuple; `read` branches on `EnumType` (STRING/U_INT16/U_INT8/IPADDRESS/PAIR/int) |
| `Addr` / `Addr34` / `Addr38` | IPv4 (4 bytes) or hostname + optional country code; `Comparable` for sorting |
| `Kind` / `Kind39` | Client locator: DIRECT (addr+port) vs FIREWALLED (hostname+md4) |
| `HostState` / `HostState21` | State byte → `EnumHostState` + rank (queue position) |
| `FileState` | `EnumFileState` + optional abort reason |
| Others | `Format`/`Format_OGx`, `Query`/`SearchQuery`, `RoomMessage`, `ClientMessage`, `RefusedRequest`, `SearchWaiting`, `NetworkStat*` |

### 3.2.5 Enumerations (`sancho.model.mldonkey.enums`)

All extend `AbstractEnum` (`int value` bit-flag + localized `name`; `getIntValue()` = log2). **Not Java
`enum`s** — classes with static singletons and `byteToEnum`/`intToEnum`/`stringToEnum` decoders.

| Enum | Represents |
|---|---|
| `EnumHostState` | Client/server connection state (NOT_CONNECTED, CONNECTING, CONNECTED_DOWNLOADING, CONNECTED_AND_QUEUED, BLACKLISTED, …) |
| `EnumFileState` | Download state (DOWNLOADING, PAUSED, DOWNLOADED, SHARED, CANCELLED, NEW, ABORTED, QUEUED) |
| `EnumClientType` | SOURCE / FRIEND / CONTACT |
| `EnumClientMode` | DIRECT / FIREWALLED |
| `EnumNetwork` | P2P network (DONKEY, SOULSEEK, GNUT/GNUT2, OV, BT, FT, OPENNP, DC, MULTINET, FILETP) + prefixes/icons |
| `EnumPriority` | Priority VERY_LOW…VERY_HIGH (-20…20) |
| `EnumRating` | Result rating (EXCELLENT…LOW, FAKE) |
| `EnumExtension` | File-type category (AUDIO/VIDEO/ARCHIVE/…); `TreeMap` extension→category |
| `EnumFormat` | Media container (AVI/MP3/OGX/GENERIC) |
| `EnumRoomState` | OPEN / CLOSED / PAUSED |
| `EnumMessage` | Message scope SERVER/PUBLIC/PRIVATE |
| `EnumQuery` | Search AST nodes (AND/OR/ANDNOT/KEYWORDS/MINSIZE/FORMAT/MP3_*) |
| `EnumTagType` / `EnumType` | Tag/option payload types (overlap — a smell) |
| `AbstractEnum` | Shared base (not itself an enum) |

### 3.2.6 Entity / collection relationships

```mermaid
flowchart TB
    K(["MLDonkey core"]) -->|opcodes| PM["MLDonkeyCore.processMessage"]
    CFAC["CollectionFactory (one per connection, per-version)"]
    PM --> CFAC

    CFAC --> FC["FileCollection (id to File)"]
    CFAC --> CC["ClientCollection (id to Client)"]
    CFAC --> SC["ServerCollection (id to Server)"]
    CFAC --> RC["ResultCollection (searchId to Result)"]
    CFAC --> RMC["RoomCollection (id to Room)"]
    CFAC --> UC["UserCollection (id to User)"]
    CFAC --> SFC["SharedFileCollection (id to SharedFile)"]
    CFAC --> NC["NetworkCollection (id to Network)"]

    FC --> F["File"]
    CC --> Cl["Client"]
    SC --> Sv["Server"]
    RMC --> Rm["Room"]
    UC --> Us["User"]

    F -->|observes| Cl
    Sv -->|userMap| Us
    Rm -->|userMap| Us
    F -.->|"isDownloading via hashList"| RC
```

Opcode routing: op 46/52/53 → `FileCollection`; 15/16/18 → `ClientCollection`; 13/26 →
`ServerCollection`; 4/5/6 → `ResultCollection`; 23/24/31/32 → `RoomCollection`; 21 → `UserCollection`;
34/35/48 → `SharedFileCollection`; 20/59 → `NetworkCollection`. See the [GUI protocol reference](PROTOCOL.md).

**Observation flow:** the core writes fields → `object.setChanged()/notifyObservers(arg, flags)` and/or
`collection.setChanged()+addToUpdated` → throttled `sendUpdate()` → incremental JFace table refresh
(inside `asyncExec`).

- _Not deducible from code:_ the exact byte layout of each opcode (only inferable from the `read*`
  order); which specific core version each protocol number maps to (only `MAX_PROTOCOL = 45` is stated).
