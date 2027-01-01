# Examples

Complete tasks, step by step. The files and the addresses are made up, except the ones of Debian.

## Download the image of a Linux

1. In the web page of the distribution, look for its **BitTorrent** download and copy the address of the `.torrent` file. For
   Debian, they are in `https://www.debian.org/CD/torrent-cd/`.
2. In Sancho, open *File → Input link* and paste it. It can start with `https://`.
3. It appears in *Transfers*. If it stays without sources, look at the notice of the status bar: maybe the core cannot use
   its trackers.
4. When it is complete, it is in the `incoming` folder of the core.
5. In *Shares*, right-click it and open *File details* to see its hash. Compare it only with one of the same type: the web
   page usually gives SHA-256, which the core does not have. To be sure, check the file with a program of your system:

    ```bash
    sha256sum debian-13.2.0-amd64-netinst.iso                  # Linux
    certutil -hashfile debian-13.2.0-amd64-netinst.iso SHA256  # Windows
    ```

## Find several pages of links at once

If a page has many links, use the globe of the status bar, [Extract links from a page](using.md#extract-links-from-a-page):
write its address, press *Search*, choose the ones that you want and press *Download selected*.

## A core on a NAS or another computer

At home, in a network that you trust:

1. In the computer of the core, allow yours. In its console or its web page:

    ```text
    set allowed_ips "127.0.0.1 192.168.1.20"
    save
    ```

2. Set a password for the user `admin`, if it does not have one.
3. In Sancho, open *Tools → Host manager*, press *Add* and write the address of the core, for example `192.168.1.10`, the port
   `4001`, and your user.
4. Press *Test connection*, and then *Connect*.
5. To open the finished files from your computer, share the `incoming` folder in the NAS, and write it in
   [*Folder of the downloads*](options.md#file-explorer): `\\nas\incoming\files`.

## The same core, from outside your home

Never open the port 4001 in the router. Use SSH:

1. In the router, send a port to the one of SSH of the computer of the core.
2. In the host manager, tab *Server*: host `home.example.org`, port `4001`, and your user of the core.
3. Tab *SSH tunnel*: turn on *Connect through an SSH tunnel*, and write the user of that computer and its key or its password.
4. *Test tunnel*, *Test connection* and *Connect*.

More in [Connect through SSH](connect.md#connect-through-ssh).

## A user for each person of the family

1. Log in as an administrator, and open *Tools → Users and groups*.
2. In *Groups*, add `family`, without *Its members are administrators*.
3. In *Users*, add one for each person, with the group `family`. In *Downloads at once* you can set a limit.
4. Each person connects with their own user. They see their downloads and the ones of their groups, and can change their own
   password in *Tools → Edit profile*.

All the details are in [Users and groups](users.md).

## Go slower during the day

With the presets of [Bandwidth](using.md#bandwidth):

1. Right-click the speeds of the status bar and open *Bandwidth settings*.
2. Write the values for the day, for example 200 of download and 20 of upload, press *New...* and call it `Day`.
3. Do the same with `0` and `0`, and call it `Night`.
4. From then on, right-click the speeds and choose `Day` or `Night`.

### A button to go slower

The core has two pairs of limits, and the command `bw_toggle` changes from one to the other:

1. In *Preferences → Core → Bandwidth*, write the slow limits in `max_hard_upload_rate_2` and `max_hard_download_rate_2`.
2. In *Preferences → Sancho → Console*, write `bw_toggle` in *Command 6*, and `6` in *Visible buttons*.
3. The button **6** of the console changes the speed each time that you press it.

## See a video before it is complete

**The core is on this computer.** In *Preferences → Sancho → Downloads → Preview*:

- *Program*: `C:\Program Files\VideoLAN\VLC\vlc.exe`
- *Temporary folder of the core*: `C:\mldonkey\temp`

**The core is on another one.** Write the same program, and turn on *Open it from the http server of the core*.

Then right-click the download and choose *Preview*. If you want it with a double click, change *Double click on a file* to
*Preview*. Only what is already downloaded can be seen, and many players need the start of the file.

## Only see what matters

In a long list of downloads, [tabs with filters](views.md#tabs-of-a-list) help. For example:

| Tab | Its filter |
|---|---|
| `Torrents` | *Show → BitTorrent* |
| `Paused` | *Show → Paused* |
| `Isos` | `\.iso$` in the box of the title |

## Send links without opening Sancho

From a console or a script:

```bash
sancho -l "ed2k://|file|example.iso|123456|0123456789ABCDEF0123456789ABCDEF|/"
```

It uses the default connection. To send several, use one command for each. See [Command line](command-line.md).

## The downloads are slow

Look at these, in this order:

1. **Sources.** In *File details*, if *Availability* is low, there are few users with the file. Only waiting helps.
2. **Limits.** In *Status*, compare the speed with its limit. Remember that
   [the download depends on the upload](core-options.md#bandwidth).
3. **Ports.** In *Servers*, the column *Id* should say *high*. See [Open the ports](core-options.md#open-the-ports).
4. **Trackers.** For a torrent, write `vd` and its number in the console, such as `vd 12`. It lists its trackers, and why one
   is not used.
5. **Too much at once.** Pause some downloads, or lower `max_concurrent_downloads`.
