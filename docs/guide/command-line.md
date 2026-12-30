# Command line

The examples use `sancho`. Depending on how you installed it, that is:

- Windows: `"C:\Program Files\sancho\sancho.exe"`
- Linux: `/opt/sancho/bin/sancho`
- With your own Java: `java -jar sancho-<version>-<system>.jar`

| Option | What it does |
|---|---|
| `-H <host:port>` | Connect to this core |
| `-u <user>` | User name |
| `-p <password>` | Password |
| `-l <link>` | Send a link to the core and exit, without opening the window |
| `-c <file>` | Use this settings file |
| `-j <folder>` | Use this folder for the settings, instead of `.sancho` |
| `-f <xx_XX>` | Language, for example `es_ES` |
| `-n` | Start without connecting to a core |
| `-b` | Without the web browser section |
| `-m` | Only show the speed |
| `-min` | Start minimized |
| `-tray` | Start in the system tray |
| `-d` | Debug: allows a second Sancho, and shows more details of the errors |
| `-v` | Show the version |
| `-?` | Show the help |

## Examples

```bash
# Connect to another computer
sancho -H 192.168.1.10:4001 -u admin -p secret

# Add a download to the core
sancho -l "ed2k://|file|example.iso|123456|0123456789ABCDEF0123456789ABCDEF|/"
```

> A password on the command line can be seen by other users of the computer. It is safer to save the
> connection in the [host manager](connect.md#several-cores).
