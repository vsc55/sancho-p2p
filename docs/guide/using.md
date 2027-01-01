# Everyday use

The buttons at the top change between the sections of Sancho. You can also press `Ctrl+1` to `Ctrl+9`.
Most of the actions are in the menu that opens when you **right-click** a row.

| Section | What it has |
|---|---|
| Transfers | Downloads, where they come from, and who is downloading from you. That last part is hidden if the core does not let you see it |
| Search | Searches and their results |
| Servers | The servers the core knows, and their users |
| Shares | The files you share, with their details in the right-click menu. Hidden if the core does not let you list or add them |
| Console | The text console of the core. With a core of GUI protocol 44 or newer, only for administrators |
| Statistics | Speed graphs and numbers for each network |
| Friends | Your friends, their files and private messages |
| Rooms | Chat rooms |
| WebBrowser | A web browser inside Sancho |
| Status | How the core is: version, speeds, networks, disks and ports, and the last notices. With a core of GUI protocol 44 or newer, only for administrators |

## Downloads

![The list of downloads](../img/transfers.png)

Right-click one or more downloads to pause, resume or cancel them, change their priority, rename them or
see their details. If your core does not move the finished downloads to their final folder by itself, *Commit selected*
does it.

*File details* has the progress, the sources and the hash. Its other tabs have the names that the sources give to the
file, where you can rename it, its comments and the files inside it:

![The details of a download](../img/download-details.png)

*Edit MP3 tags*, only for MP3 files, changes the title, the artist, the album and the other tags.

*Web services → ed2k statistics*, in the same menu, opens a page with the servers that have the file, its names and its
sources. It only works for files of the eDonkey network, and the page belongs to others. You can add more sites in the
preferences.

To choose the columns, right-click the title of the list (*Downloads*) and open *Choose columns...*.

### Add a download

- **From a link:** *File → Input link*, and paste an `ed2k`, `magnet` or `sig2dat` link, or the address of
  a `.torrent` file. `sig2dat` links need a core with the Fasttrack network. The core cannot use `https://`
  addresses: Sancho downloads the `.torrent` file from this computer and sends it. Other files cannot be
  downloaded from an `https://` address. If the certificate of the site is not valid, Sancho asks you
  (see [Preferences](preferences.md#https-certificates)).
- **From a file:** *File → Load .torrent files*, or `Ctrl+T`.
- **From the web browser:** see [Links and .torrent files](links.md).
- **From a search:** double-click a result.

If the status bar says that the core cannot use the trackers of a new torrent, it will have few sources or none:
the core only uses `http` and `udp` trackers.

If the disk of the core is full, the status bar has *Disk full* until there is space again:

![The status bar with the disk of the core full](../img/disk-full.png)

Hold the pointer over it, or click it, to see what happens. The downloads are queued, and go on by themselves when there
is space. See [Troubleshooting](troubleshooting.md#disk-full).

*Tools → Download history* lists the downloads that are already complete. *Delete history...* empties the list; the
files are not touched.

## Shared files

In the Shares tab, right-click a file and open *File details*:

- **Information:** size, format and hashes, how much has been uploaded and how many requests it has had.
- **Downloading now:** the users who are downloading it. The core only says the name of the file, so with two
  shared files of the same name the list is the same for both.
- **Subfiles:** the files inside, for a torrent with several.

![The users who are downloading a shared file](../img/shared-file.png)

The numbers and the list are updated every 5 seconds. *Copy ed2k link* is for sharing the file with others. In the details
of a torrent, *Torrent identifier (infohash)* is not the hash of the file, so it cannot be used to check it.

## Search

![The search section](../img/search.png)

Type the words and press *Search* or the Enter key. Words can be combined with `AND`, `OR` and `ANDNOT`; without
any of them, all the words are searched.

- **Simple:** the type of file, the network and the type of search.
- **Advanced:** also the format, the size, the minimum sources and the maximum results.
- **Audio:** the title, the artist, the album, the bitrate and the format, with the same limits.

What you type goes with you when you change the tab. *Clear* empties all the fields.

## Servers

Right-click a server to connect to it, disconnect, remove it or mark it as preferred.

*Add server.met* gets a list of servers from an address. There is no address by default: type one you trust, and
Sancho remembers it. With an `http://` address, the core keeps it and updates the list by itself. With `https://`,
Sancho downloads it only once.

## Console

![The console, with an error in orange and a warning in yellow](../img/console.png)

You can type any MLDonkey command here; `?` lists them. The button at the right of the status bar opens another console
at the bottom, to see it from any tab. Both always have the same text. Lines where the core refuses something or reports
an error are orange, and its warnings, such as a full disk, are yellow. You can change both colors in
*Tools → Preferences → Appearance*.

The two consoles move on their own: if you go up to read something, a new text does not take you to the end.
*Clear*, in the right-click menu, empties both.

## Status

![The status of the core](../img/status.png)

The top has the address and the version of the core, how long it has been running, and the free space of its fullest disk,
with a warning under 10 %. Then:

- **Download** and **Upload** are the speeds of now, with the limit if there is one.
- **Downloads** counts the ones in progress, not the paused ones or the ones that wait. Under it, how many there are in the
  list, and the ones that are complete but not saved in their folder yet.
- **Uploads** counts the users who are downloading from the core now. Under it, the shared files. It has a `-` if you have
  turned off the update of the uploads in *Transfers*.
- What has been downloaded and uploaded **since the core started**. It goes back to zero when the core starts again.

If the disk of the core is full, it says so at the top, with what happens meanwhile. *No warnings of a full disk* means
that the core has not said so, and that its free space is not known.

Below there are four pages:

- **Active networks**, with the servers each one is connected to. Some networks do not use servers, and the core does not
  count the traffic of all of them: those have a `-`.
- **Volumes**: the disks of the core, with how full each one is and the folders that it has. The core does not say which
  folders are in the same disk, so Sancho puts together the ones with the same figures.
- **Services and ports**: what the core listens to. They are the ones of its settings: the core does not check if they can
  be reached from the Internet.
- **Notices**: the ones that the status bar has shown since you opened Sancho. An error is something that you asked for and
  was not done. Write a part of the text, or choose a type, to see only those. Right-click to copy them. They are lost when
  Sancho closes.

Click the name of a column to sort by it, except in the volumes.

![The notices of the status bar](../img/status-notices.png)

![The disks of the core](../img/status-volumes.png)

The volumes are updated every 5 minutes while the tab is open, and the ports only when you ask: use *Refresh*.

*Show core details* asks the core for a text about itself, always in English: its version, how long it has been running,
its ports and the space of its disks. You can copy it, for example to report a problem, but look at it first: it has the
names of folders and users of the core.

## Bandwidth

Right-click the speeds, at the right of the status bar, and open *Bandwidth settings*:

![The window of the bandwidth](../img/bandwidth.png)

The speeds are in KB/s, and `0` is no limit. A **preset** has the values of the window with a name: after you create one
with *New...*, you can apply it from the same menu. The three that come with Sancho can be renamed, but not deleted.
*Choose options...* changes which options of the core are in the window.

These limits are the ones of the core, for everyone who uses it. It can refuse them if you are not an administrator.

## Extract links from a page

The globe of the status bar opens a window that looks for links in a web page:

![The links found in a page](../img/extract-links.png)

Type the address and press *Search*. It finds the links that Sancho can download and the `.torrent` files. Choose some of
them and press *Download selected*, or *Download all*.

## Graph history

In *Statistics*, right-click the title of a graph and open *Graph by hours*. Each hour has two bars, the average and the
maximum. *Delete graph history...* empties it, and asks first.

## When the core refuses something

If you are not allowed to do something, or an option has an invalid value, the status bar at the bottom
shows it for a few seconds. This needs a core with GUI protocol 43 or newer. With older ones, look in the
console. Buttons that send a console command, such as *Reshare directories* in the Shares tab, show it with
any core.

The *Notices* page of the Status tab keeps these and the rest of the notices. When Sancho is not in front, they also go to
the notifications of the system. Click one to open Sancho. It needs the tray icon; to turn it off, use *Show the notices in
the notifications of the system when Sancho is not in front*, in *Preferences → Sancho → General*. If you do not see any in
Windows, look in the settings of Windows, in *System → Notifications & actions*: *Get notifications from apps and other
senders* has to be on.
