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

The packages install Sancho in `/opt/sancho`. Start it with `/opt/sancho/bin/sancho`.

## macOS

- There is no macOS package for now. The last release that has it is
  [0.9.13](https://github.com/vsc55/sancho-p2p/releases/tag/0.9.13). To use a newer version, build it
  on the Mac: see [Development](../DEVELOPMENT.md).
- The package is not signed, so macOS blocks it the first time. Right-click **Sancho** and choose
  *Open*, or run `xattr -dr com.apple.quarantine /Applications/sancho.app`.

## Update

Install the new version over the old one. Your settings are kept.

*Help → Check for new version* tells you if there is a newer one. To check automatically, turn on
*Tell me when there is a new version* in *Tools → Preferences → Sancho → General*.

## Where the settings are

Sancho keeps its settings in `sancho.pref`, in the `.sancho` folder of your home directory:

- Windows: `C:\Users\<you>\.sancho\`
- Linux and macOS: `~/.sancho/`

If there is a `sancho.pref` in the folder Sancho is started from, it uses that one instead. The passwords
of the cores are saved in this file without encryption, so do not share it.

## Install without questions (Windows)

```powershell
msiexec /i sancho-<version>-win64.msi /qn                    # opens links and .torrent files with Sancho
msiexec /i sancho-<version>-win64.msi /qn REGISTERASSOC=0    # leaves them as they are
msiexec /x sancho-<version>-win64.msi /qn                    # uninstall
```

It installs for all the users of the computer, so it needs an administrator console. There are more
options in the [development guide](../DEVELOPMENT.md#533-native-packaging).
