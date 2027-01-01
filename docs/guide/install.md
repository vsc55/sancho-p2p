# Install

Download the file for your system from the
[latest release](https://github.com/vsc55/sancho-p2p/releases/latest).

| System | File | How to install it |
|---|---|---|
| Windows | `sancho-<version>-win64.msi` | Run it. It adds the shortcuts and, if you want, opens links and `.torrent` files with Sancho |
| Windows, portable | `sancho-<version>-win64.zip` | Unzip it anywhere and run `sancho.exe` |
| Debian, Ubuntu | `sancho-<version>-linux-x86_64.deb` | `sudo apt install ./sancho-<version>-linux-x86_64.deb` |
| Fedora, RHEL | `sancho-<version>-linux-x86_64.rpm` | `sudo dnf install ./sancho-<version>-linux-x86_64.rpm` |
| macOS (Apple Silicon), only up to 0.9.13 | `sancho-<version>-macos-arm64.dmg` | Open it and drag **Sancho** to Applications |
| Any, with your own Java | `sancho-<version>-<system>.jar` | `java -jar sancho-<version>-<system>.jar` |

Only the `.jar` needs Java installed (version 17 or newer). The other packages include it.

Sancho does not download anything by itself: it needs a running MLDonkey core. See
[Connect to a core](connect.md).

## Linux

The packages install Sancho in `/opt/sancho` and add it to the menu of the desktop, with the Internet programs. You can also start
it with `/opt/sancho/bin/sancho`.

They install GTK 3 too, if you do not have it. The Browser tab also needs WebKitGTK: the `.deb` recommends it, so `apt` installs it
unless you have turned that off. In Fedora it is the package `webkit2gtk4.1`.

The packages of 0.9.19 do not start, and older ones may not either: use 0.9.20 or newer, or the `.jar`.

## macOS

- There is no macOS package for now. The last release that has it is
  [0.9.13](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.13). To use a newer version, build it
  on the Mac: see [Development](../DEVELOPMENT.md).
- The package is not signed, so macOS blocks it the first time. Right-click **Sancho** and choose
  *Open*, or run `xattr -dr com.apple.quarantine /Applications/sancho.app`.

## Update

Install the new version over the old one. Your settings are kept, and the first time that you open it, Sancho makes a copy
of them (see [Go back to the version before](#go-back-to-the-version-before)).

*Help → Check for new version* tells you if there is a newer one. To check automatically, turn on
*Tell me when there is a new version* in *Tools → Preferences → Sancho → General*.

## Go back to the version before

The first time that Sancho opens the settings of another version, it copies `sancho.pref` as it is, before it changes
anything. The copies are in the `backup` folder, beside `sancho.pref`. The name has the version that wrote the settings, and the
day and the time of the copy, for example `sancho-0.9.20-2027-02-10_18-30-05.pref`. Versions before 0.9.20
did not write their number in the file, so Sancho cannot know which one it was, and those copies are called
`sancho-unknown-version-...`. Sancho keeps the last 5. They are apart from the [scheduled copies](preferences.md#copies-of-the-settings),
which can be used to go back too.

```mermaid
flowchart TD
    A["You open Sancho"] --> B{"Which version saved<br/>the settings?"}
    B -- "This one" --> G["Sancho opens"]
    B -- "An older one" --> C["Copies them, as they are,<br/>to the backup folder"]
    B -- "A newer one" --> Q{"Asks what to do"}
    Q -- "Use the copy" --> R["Keeps the newer ones in backup,<br/>and uses the copy"]
    Q -- "Open anyway" --> C
    Q -- "Quit" --> X["Nothing changes"]
    C --> F["Encrypts the passwords<br/>and converts what has changed"]
    R --> G
    F --> G
```

If the copy cannot be made, Sancho says so and goes on: see
["Your settings could not be copied"](troubleshooting.md#your-settings-could-not-be-copied).

To go back:

1. Close Sancho and uninstall it. In Windows, the installer does not put an older version over a newer one.
2. Install the version that you want, from the [releases page](https://github.com/vsc55/sancho-p2p/releases), and open it.
3. If it is 0.9.20 or newer, it sees that the settings are from a newer version, and asks:

![The question when the settings are from a newer version](../img/newer-settings.png)

| Button | What it does |
|---|---|
| Use the copy | Goes back to the settings of the copy. The newer ones are kept in `backup` |
| Open anyway | Opens the newer settings, after making a copy. What that version does not know is not used, and something may not work |
| Quit | Closes Sancho without changing anything |

If there are several copies that can be used, choose one in the list:

- It has the ones of the version that you opened and the ones of the versions before it, with their type, the day and the time. The
  [scheduled and the manual ones](preferences.md#copies-of-the-settings) are in it too.
- The last copy of the version that you opened is selected or, if there is none, the last one of the closest version before.
- The copies of newer versions are not in the list, because this one may not understand them.

With only one copy, there is no list: the question says its name. Without any, the button *Use the copy* is not there.

**Versions before 0.9.20 do not ask**, and cannot read the encrypted passwords. Before you open one of them, copy the file
`sancho-unknown-version-...` from `backup` to the folder above, with the name `sancho.pref`.

To go back to a copy of this same version, see [Go back to a copy](preferences.md#go-back-to-a-copy).

What you changed in the settings after the copy is not in it. The settings of the core are not in the copy either: they are in
the computer of the core, and Sancho does not change them when it is updated.

## Where the settings are

Sancho keeps its settings in `sancho.pref`, in the `.sancho` folder of your home directory:

- Windows: `C:\Users\<you>\.sancho\`
- Linux and macOS: `~/.sancho/`

If there is a `sancho.pref` in the folder Sancho is started from, it uses that one instead.

| In the folder | What it is |
|---|---|
| `sancho.pref` | The options of Sancho and the connections |
| `backup` | The copies of `sancho.pref`: `sancho-...` of other versions, `scheduled-sancho-...` and `manual-sancho-...`. The last two can be [in another folder](preferences.md#keep-them-in-another-place) |
| `sancho.key` | Only in Linux and macOS: the key of the saved passwords |
| `sancho.dls` | The history of the finished downloads |

### The saved passwords

The passwords of the connections (the core, the SSH tunnel and its proxy) are encrypted in `sancho.pref`:

- **Windows:** with your Windows account. Only you can read them, and only on that computer.
- **Linux and macOS:** with the key of the file `sancho.key`, in the `.sancho` folder, which only your user can read. Anyone who has
  both files can read the passwords, so do not share `sancho.key`.

The encryption protects the passwords if somebody sees or receives the file. It does not protect them from a program that
you run with your own user. If you do not want to save one, turn on *Ask for the password when connecting*.

On another computer, or with another user, Sancho cannot read them: it says so, and you write them again.

![The notice when the passwords are from another computer](../img/passwords-not-read.png)

Versions before 0.9.20 saved the passwords without encryption. They are encrypted the first time that you open the new version, but
the copy in the `backup` folder is exact, so it still has them as they were. When you are sure that you are not going back to that
version, delete the copy.

## Install without questions (Windows)

```powershell
msiexec /i sancho-<version>-win64.msi /qn                    # opens links and .torrent files with Sancho
msiexec /i sancho-<version>-win64.msi /qn REGISTERASSOC=0    # leaves them as they are
msiexec /x sancho-<version>-win64.msi /qn                    # uninstall
```

It installs for all the users of the computer, so it needs an administrator console. There are more
options in the [development guide](../DEVELOPMENT.md#533-native-packaging).
