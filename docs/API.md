# API, protocol and external interfaces

[← Overview](OVERVIEW.md) · [Architecture](ARCHITECTURE.md) · [Classes](CLASSES.md) · [Development](DEVELOPMENT.md)

---

## 4.1 Is there an API?

**There is no in-app REST/HTTP API or served endpoints.** Sancho is a **desktop application**, not a
service: it exposes no ports or routes. Its "interfaces" are:

1. The **binary MLDonkey GUI protocol** it speaks as a _client_ to the core (TCP).
2. The **command-line arguments**.
3. Two **outbound HTTP calls** to GitHub (update check).
4. The **Windows registry import** (associations), explained in the [guide](guide/links.md).

- _Not deducible from code:_ no formal MLDonkey protocol spec lives in this tree; each opcode's layout
  is only inferable from the **order of `read*`/`send` calls**.

---

## 4.2 MLDonkey GUI protocol

TCP client, **little-endian**, version negotiated up to `44` (`MLDonkeyCore.MAX_PROTOCOL = 44`).

### 4.2.1 Framing

Each wire message: `[int32 length][int16 opcode][payload]`.

```mermaid
flowchart LR
    subgraph Msg["Wire message"]
        L["int32 length (LE)"] --> O["int16 opcode (LE)"] --> P["payload bytes"]
    end
    R["MessageBuffer.readMessage()"] -.reads.-> Msg
    W["MessageEncoder.send(opcode, args)"] -.writes.-> Msg
```

- **Reading** — `MessageBuffer.readMessage()` (`sancho/model/mldonkey/utility/MessageBuffer.java`)
  reads the 4-byte length (LE), loads the payload and returns the `getUInt16()` opcode; a cursor walks
  the array.
- **Writing** — `MessageEncoder.send(opCode, Object[] args)` (`.../utility/MessageEncoder.java`)
  serializes into a `ByteArrayOutputStream`, prepends the 6-byte header `[int32 len][int16 opcode]` and
  flushes to the socket.

### 4.2.2 Wire primitives

`MessageBuffer` readers (all LE):

| Type | Method | Note |
|---|---|---|
| uint8 / bool | `getByte`/`getInt8`, `getBool` | |
| uint16 | `getUInt16` | |
| int32 / signed | `getInt32`, `getSignedInt32` | sign is protocol-dependent |
| uint64 | `getUInt64` | 8 bytes |
| float | `getFloat` | **transmitted as a string** (lossy) |
| string | `getString` | uint16 length (or `65535`→int32); **UTF-8** and `intern()`ed |
| lists | `getStringList`, `getInt32List` | uint16 count + elements |
| IP | `getIP` | 4 raw bytes |
| MD4 | `getMd4` | 16 bytes; all-zero → `null` |
| tags | `getTagList` | see `Tag` |

Writing (`MessageEncoder`): `byte[]` raw; `Object[]` as `[uint16 count]` + elements; scalars via
`appendObject` (`Byte`, `Number` → 2/4/8 bytes LE, `String` → uint16 + UTF-8).

### 4.2.3 Opcodes

Defined in `sancho/model/mldonkey/utility/OpCodes.java` (two namespaces whose values overlap between
directions). **Caveat:** the `OpCodes` constants are essentially unused; the actual dispatch
(`processMessage`) and the `send`s use **numeric literals**, a maintenance risk (see
[ARCHITECTURE §2.7](ARCHITECTURE.md#27-improvement-areas)).

#### Incoming (core → GUI, `R_*`)

| Opcode | Constant | Effect (collection / action) |
|---:|---|---|
| 0 | `R_CORE_PROTOCOL` | `readCoreProtocol`: negotiate protocol, build `CollectionFactory`, send password/version, start `Timer` |
| 1 | `R_OPTIONS_INFO` | options + `notifyInitialized` |
| 4 / 5 / 6 | `R_RESULT_INFO` / `R_SEARCH_RESULT` | `ResultCollection` |
| 15 / 16 / 18 | `R_CLIENT_INFO` | `ClientCollection` |
| 19 | `R_CONSOLE` | console |
| 20 / 59 | `R_NETWORK_INFO` / `R_STATS` | `NetworkCollection` / network stats |
| 21 | — | users |
| 23 / 24 / 31 / 32 | `R_ROOM_INFO` … | rooms |
| 26 / 13 | `R_SERVER_INFO` | `ServerCollection` |
| 27 | — | `ClientMessage` (private message; notified directly) |
| 34 / 35 / 48 | `R_SHARED_FILE_INFO` | `SharedFileCollection` |
| 46 | `R_FILE_DOWNLOAD_UPDATE` | `FileCollection.update` |
| 47 | `R_BAD_PASSWORD` | login rejected / disconnect. Since protocol 42 it carries an `int32` (see §4.2.4) |
| 49 | — | client statistics (bandwidth) |
| 51 | `R_CLEAN_TABLES` | prune clients/servers/files |
| 52 / 53 | — / `R_DOWNLOADING_LIST` | file add / full list |
| 58 | — | MLDonkey version string |
| 60 | — | `RefusedRequest`: the core refused a request. Since protocol 43 (see §4.2.5) |
| 61 / 62 | — | `AccountCollection`: users and groups, and the result of a change. Since protocol 44 (see §4.2.6) |

#### Outgoing (GUI → core, `S_*`)

| Opcode | Constant | Use |
|---:|---|---|
| 0 | `S_CORE_PROTOCOL` | announce GUI protocol version (44) |
| 8 | `S_DLLINK` | **download by link** (ed2k/magnet/sig2dat/torrent) |
| 9 | `S_REMOVE_SERVER` | remove server |
| 13 | `S_SAVE_FILE_AS` | save as |
| 14 | `S_ADD_CLIENT_FRIEND` | add friend |
| 20 | `S_CONNECT_ALL` | connect to all |
| 23 | `S_SWITCH_DOWNLOAD` | pause/resume |
| 28 / 29 | `S_SET_OPTION` / `S_CONSOLE_MESSAGE` | option / console command |
| 34 | `S_GET_FILE_LOCATIONS` | request sources |
| 42 | `S_SEARCH_QUERY` | run search |
| 50 / 51 | `S_DOWNLOAD` / `S_SET_FILE_PRIO` | download / priority |
| 52 | `S_PASSWORD` | login `{password, username}` |
| 64 / 65 | `S_INTERESTED_IN_SOURCES` / `S_GET_VERSION` | handshake |
| 69–78 | — | manage users and groups. Since protocol 44 (see §4.2.6) |

Examples of sends from entities (with **literals**): `File.saveFileAs` → `send((short)13,…)`
(`File.java`); `Server.setState` maps to 22/9/21 (`Server.java`); `FileCollection.dllink` →
`send((short)8, link)` (`FileCollection.java`).

### 4.2.4 Authentication

Login is opcode 52 with `{password, username}` during the handshake (`MLDonkeyCore.sendPassword`). `notifyInitialized()` marks `initialized` when the core replies with options/stats; if it
never initializes, `checkIfDenied()` marks `connectionDenied`. **The password travels in clear** over
the socket (only mitigated by the SSH tunnel).

The core rejects a login with opcode 47. Since protocol 42 the message carries an `int32` (LE): the
seconds until the core accepts logins again, or `0` if only the password was wrong.
`MLDonkeyCore.onBadPassword` reads it only when the negotiated version is 42 or higher and
the message is long enough; a missing or negative value counts as `0`. When it is above `0`,
`CoreFactory` shows a "temporarily locked" dialog instead of the invalid-login one, and automatic
reconnection uses it as its countdown. With older cores the message is empty.

### 4.2.5 Refused requests

Since protocol 43 the core answers a refused request with opcode 60 (`RefusedRequest`):

| # | Type | Content |
|---:|---|---|
| 1 | `int16` | opcode of the refused request |
| 2 | `int16` | reason: `0` other, `1` no permission, `2` option that can't be changed while the core runs, `3` invalid option value |
| 3 | `int32` | number of the item (download, server, network, client), `-1` if none |
| 4 | string | option name, or empty |
| 5 | string | the reason in English, ready to show. It can have several lines, which Sancho joins |

The status bar shows it for a few seconds (`StatusLine.showNotice`), translated through the `refused.*`
keys. Sancho shows field 5 as it comes when it does not know the reason, the request or the item, so new
reasons need no new protocol version; new fields can only be added at the end. Refusals of opcodes 25, 34
and 37 are ignored, because Sancho sends some of those requests on its own. The core also sends the text
to the console (opcode 19), which is all that older versions get.

A refused option (field 4) has no opcode 1, so `OptionCollection.getRefusal` keeps the reason for the notice of the
preferences. Sancho translates these texts of field 5, one for each line:

- `Can't set <option>: the <TCP or UDP> port <n> is already in use`
- `Can't set <option>: the <TCP or UDP> port <n> is already used by the option <option>`
- the same two with `of <port option>` after the number, when the option turns on a network
- `Can't set <option>: the value is not a valid port`
- `Can't set <option>: this core was built without this network`

Also the one of a torrent that the core shares already: `Torrent <name> is already downloaded, and this core shares
it`. For a torrent of a web site it only comes in the console, after `WARNING: download <n> (<file>): `.

If the torrent is still in the queue, there is no opcode 60. The console has `Error: Torrent <name> is already in download
queue`, only for who sent the file, or `WARNING: download <n> (<file>): A torrent with this name is already in the download
queue` for the one of a web site. `ConsoleMessage` shows both in the status bar (`refused.queuedTorrent`).

The core repeats its last console texts in each connection. A `WARNING: download <n>` is only shown in the status bar
if that download has come before (opcode 52), as the core does with a new one, and the ones about trackers also need it to
be at most 60 seconds old.

Console commands (opcode 29) have no opcode 60: the core answers them only in the console, with the command
(`Eval command: reshare`) and a text that starts with "You are not allowed to". `ConsoleMessage` recognizes
it and shows it in the status bar too, translated through the `refused.command*` keys if it knows the command.

The core also says only in the console that its disk is full. `DiskSpace` keeps what it cannot do, and `DiskItem` shows it
in the status bar (`sl.disk.*`):

| Text | When |
|---|---|
| `WARNING: <folder> is full, MLDonkey <action>` | when it happens, and every `hdd_send_warning_interval` hours |
| `WARNING: <folder> has enough space again, MLDonkey <action>` | once |
| `Temp directory is full, ...`, `Base directory is full, ...`, `Logfile directory is full, ...` | when connecting, if it is full, before the repeated texts |

The action says what it is about: `queues all downloads` and `unqueues all downloads`, `base directory ...` (settings and
lists), `logdirectory ...`, or `shuts down`, which has no second text. With `hdd_send_warning_interval = 0`, or without
`smtp_server` or `smtp_port`, only the texts of the last row come, so Sancho cannot know that there is space again until
the next connection.

If a complete download does not fit in any folder of the finished ones, there are two texts, and `ConsoleMessage` shows any of
them in the status bar (`sl.disk.incoming`):

| Text | When |
|---|---|
| `Failure: could not commit download <n> (<file>): all incoming directories are full` | once, to the users who can see the download |
| `WARNING: <folder> is full, all incoming dirs are full, can not commit download <n>` | at most once every `hdd_send_warning_interval` hours for all the downloads, and only with `smtp_server` and `smtp_port` |

The core tries again every 10 seconds, or only with opcode 13 if `auto_commit` is off. Nothing says later that it was saved, except
its state (opcode 52, *shared*), so the texts are not shown if the download is not there or is shared already.

### 4.2.6 Users and groups

Protocol 44 adds the requests to manage the users and groups of the core (`AccountCollection`, the
*Users and groups* and *Edit profile* windows of the *Tools* menu). In the tables, `bool` is one byte, and a list is an `int16` count
followed by its items.

| Opcode | Request | Content |
|---:|---|---|
| 69 | list | none. The core answers with opcode 61, and sends it again after each change |
| 70 | add user | `int32` request, name, password, list of groups, default group, mail, commit dir, `int32` maximum downloads |
| 71 | edit user | `int32` request, name, list of groups, default group, mail, commit dir, `int32` maximum downloads |
| 72 | change password | `int32` request, name, current password, new password |
| 73 | rename user | `int32` request, name, new name |
| 74 | delete user | `int32` request, name, user who gets the downloads (empty: refuse if there are any) |
| 75 / 76 | add / edit group | `int32` request, name, `bool` administrators |
| 77 | delete group | `int32` request, name |
| 78 | rename group | `int32` request, name, new name |

An empty default group means none, and `0` maximum downloads means no limit. Opcode 71 replaces all the
values or none. The current password of opcode 72 is only needed to change your own; for another user it
goes empty.

**Opcode 61, the list:**

1. `bool`: whether you can manage users. If not, the lists only have your own user and groups, and the
   counts of the groups are `-1`.
2. string: your own user name.
3. List of users: name, `bool` administrator, `bool` built in, list of groups, default group, mail,
   commit dir, `int32` maximum downloads, `int32` downloads.
4. List of groups: name, `bool` administrators, `bool` built in, `int32` members, `int32` downloads.

**Opcode 62, the result.** There is exactly one for each request 70–78, before the new list: `int32`
request, `int16` opcode of the request, `int16` code, string name, string text in English.

| Code | Meaning | Code | Meaning |
|---:|---|---:|---|
| 0 | done | 10 | no such group |
| 1 | other | 11 | the group already exists |
| 2 | no permission | 12 | invalid group name |
| 3 | the user already exists | 13 | group with members or downloads |
| 4 | no such user | 14 | built-in group |
| 5 | invalid user name | 15 | the default group is not one of the user's |
| 6 | invalid password | 16 | invalid value |
| 7 | wrong current password | 17 | too many wrong passwords |
| 8 | user that can't be deleted or renamed | 18 | done, but not saved to disk |
| 9 | the user has downloads | | |

Sancho translates the codes through the `ac.error.*` keys and shows the text of the core for the ones it
does not know, so new codes need no new protocol version. These requests produce no opcode 60 and no
console text.

- Names have 1 to 64 bytes, without control characters, quotes, backslashes or colons, and without spaces
  at the ends. A group can't be called `none`. Passwords have 1 to 256 bytes, without control characters.
- `User` and `user` are the same name, for users and for groups: the case is only kept for display, and
  changing only the case of a name is allowed (`AccountCollection.findTakenName`).
- A user who is not an administrator can only change their own password and mail (`ProfileDialog`). Opcode 71
  has all the values, so the others have to be sent back unchanged, or the result is 2.
- The commit dir is always added to the incoming folder, also if it starts with a slash. Only an
  administrator can use `..` in it.
- When a user leaves a group (opcode 71), their downloads of that group go to the default group of the same
  request, or to none if it is empty. Administrators can leave their last group of administrators, and then
  cannot undo it; the user `admin` never loses the permission.
- A request never ends the session that sends it. Changing the password or the name of a user, or deleting
  them, ends their other sessions.
- When you change your own name or password, `CoreFactory.changeLogin` keeps the new one for reconnecting
  and updates the saved hosts that used the old one.
- The core sends the list to those who asked for it, so `MLDonkeyCore` asks for it right after the login.
- The owner and the group of a download still change with the console commands `chown` and `chgrp`
  (`File41`), followed by opcode 37 to get the file again. `FileOwnerDialog` only offers what the core
  accepts: only an administrator can change the owner, an administrator or the owner can change the
  group, and the group has to be one of the groups of the owner. The commands can't escape quotes, so a
  name with both kinds of quotes is not offered.
- **The passwords travel in clear**, as in the login (§4.2.4).

---

## 4.3 Command-line arguments

Parsed in `sancho.core.Sancho` (`main`→`parseArgs`, `Sancho.java`). Flags accept a `-x` **or**
`/x` prefix (`argCheck`). A bare non-flag argument is treated as a **link** to send to the
core.

### Value flags (`parseDouble`)

| Flag | Value | Effect |
|---|---|---|
| `-c` | `<file>` | Preference file (`PreferenceLoader.setPrefFile`) |
| `-j` | `<directory>` | Home/preferences directory (`setHomeDirectory`) |
| `-l` | `<link>` | Add ed2k/magnet/sig2dat/torrent link to send |
| `-r` / `-R` | `<value>` | `PreferenceLoader.jvm` (**not listed in** `printHelp`) |
| `-f` | `<xx_XX>` | Force locale (`setLocaleString`) |
| `-h` / `-H` | `<host:port>` | Core host:port (`coreFactory.setHostPort`) |
| `-u` / `-U` | `<user>` | Username |
| `-p` / `-P` | `<password>` | Password |

### Boolean flags (`parseSingle`)

| Flag | Effect |
|---|---|
| `-?` | Help and exit |
| `-v` / `-V` | Version and exit |
| `-d` | **Debug** (bypasses the instance lock; stack trace instead of `BugDialog`) |
| `-b` | No browser tab |
| `-m` | Monitor mode (bandwidth only) |
| `-n` | No core (`noCore`) |
| `-min` | Start minimized |
| `-tray` | Start in the tray |

### Examples

```bash
# Normal GUI
java -jar sancho-<ver>-<plat>.jar

# Connect to a remote core
java -jar sancho.jar -H 192.168.1.10:4001 -u admin -p secret

# Send a link to a running core WITHOUT opening the GUI (automated mode)
sancho -l "ed2k://|file|example.iso|123456|ABCDEF...|/"

# This is how the Windows associations invoke it:  sancho.exe -l "%1"
```

When links are passed, the app enters **automated mode**: connect, send, exit (`Sancho.java`).

---

## 4.4 Outbound HTTP calls (update check)

Not an in-app API, but **consumption** of the GitHub Releases API:

| Use | URL | Source |
|---|---|---|
| Latest release (JSON) | `https://api.github.com/repos/vsc55/sancho-p2p/releases/latest` | `VersionInfo.getReleasesApiURL()` |
| Releases page (browser) | `https://github.com/vsc55/sancho-p2p/releases` | `VersionInfo.getReleasesPage()` |
| Home page (browser) | `https://vsc55.github.io/sancho-p2p/` | `VersionInfo.getHomePage()` |
| Issues (browser) | `https://github.com/vsc55/sancho-p2p/issues` | `VersionInfo.getBugPage()` |

The checker (`sancho.view.utility.VersionChecker`) GETs the JSON with a `User-Agent` and `Accept:
application/vnd.github+json`, extracts `tag_name` with a regex and **compares it by equality** with the
current version (it does not order versions): if they differ, it reports a new version.

