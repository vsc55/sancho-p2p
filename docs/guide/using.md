# Everyday use

If you are new to MLDonkey, read [How it works](how-it-works.md) first: it explains what the core does and what Sancho does.
There are complete tasks in [Examples](examples.md), and the tabs, columns, filters and keys are in
[Customize the window](views.md).

## The tabs

The buttons at the top change between the sections of Sancho. You can also press `Ctrl+1` to `Ctrl+9`.
Most of the actions are in the menu that opens when you **right-click** a row.

| Section | What it has |
|---|---|
| [Transfers](#downloads) | Downloads, where they come from, and who is downloading from you. That last part is hidden if the core does not let you see it |
| [Search](#search) | Searches and their results |
| [Servers](#servers) | The servers the core knows, and their users |
| [Shares](#shared-files) | The files you share, with their details in the right-click menu. Hidden if the core does not let you list or add them |
| [Console](#console) | The text console of the core. With a core of GUI protocol 44 or newer, only for administrators |
| [Statistics](#statistics) | Speed graphs and numbers for each network |
| [Friends](#friends) | Your friends, their files and private messages |
| [Rooms](#rooms) | Chat rooms |
| [WebBrowser](#web-browser) | A web browser inside Sancho |
| [Status](#status) | How the core is: version, speeds, networks, disks and ports, and the last notices. With a core of GUI protocol 44 or newer, only for administrators |

## Downloads

![The list of downloads](../img/transfers.png)

Right-click one or more downloads to pause, resume or cancel them, change their priority, rename them or
see their details. If your core does not move the finished downloads to their final folder by itself, *Commit selected*
does it.

*File details* has the progress, the sources and the hash. Its other tabs have its clients, its name and the ones that the
sources give to the file, where you can rename it, its comments and the files inside it:

![The details of a download](../img/download-details.png)

*Clients* has the ones that have the file, with their program, what they are doing and what they have sent and taken. The
title of the tab says how many are connected and how many there are. The ones that are sending you something are the first:

![The clients of a download](../img/download-clients.png)

It is the same table as the one of clients in the Transfers tab, with the same menu: right-click a client to see its
details or to add it to your friends. Its columns, its order and its filter are its own: what you change here does not
change the other one.

*Edit MP3 tags*, only for MP3 files, changes the title, the artist, the album and the other tags.

*Web services → ed2k statistics*, in the same menu, opens a page with the servers that have the file, its names and its
sources. It only works for files of the eDonkey network, and the page belongs to others. You can add more sites in the
preferences.

To choose the columns, right-click the title of the list (*Downloads*) and open *Choose columns...*.

### The menu of a download

| Entry | What it does |
|---|---|
| *Commit selected*, *Commit as* | Moves a complete download to its final folder, with its name or with another one |
| *File details*, *Comments* | The windows with its data, and what other users say about it |
| *Add mirror* | Another address with the same file, for the `http`, `ftp` and `ssh` downloads |
| *Pause*, *Resume*, *Cancel* | *Cancel* deletes what was already downloaded, and asks first |
| *Priority* | From *very high* to *very low*. The core gives more to the ones with a higher one. *absolute* and *relative* are for a number |
| *Preview* | Opens it before it is complete. See [Preview](options.md#preview) |
| *Rename* | One of the names that the sources give to the file, or another one |
| *Edit MP3 tags* | Only for MP3 files |
| *Connect all* | Tries to connect to all its sources now |
| *Verify chunks* | Checks again what is downloaded. Use it if the disk has had a problem |
| *Update fileInfo* | Asks the core for its data now |
| *Search similar* | Searches its name |
| *Copy to clipboard* | Its link as `ed2k`, `sig2dat` or `magnet`, alone or ready for a web page (HTML) or a forum (BBCode) |
| *Owner and group...* | Of which user it is. See [Users and groups](users.md#owner-and-group-of-a-download) |
| *Web services* | Web pages to look it up |

![The question before a download is cancelled](../img/cancel-download.png)

### The buttons of the list

In the title of the downloads, from left to right: open the [folder of the downloads](options.md#file-explorer), commit all
the complete ones, show the clients, and close or open all the branches.

### Who you are connected to

![The downloads with their clients, and the uploaders](../img/transfers-clients.png)

*Toggle clients table* shows the clients of the download that you choose, between the downloads and the uploaders. Each one has its
program, what it has sent you and the parts that it has. To have them at the right, as before, right-click the title of the table
and choose *Flip sash*. Double-click a download to see them below it, in the same list.

Below are the **Uploaders**, the ones who download from you. The red button stops updating that list, for a slow connection.

Right-click a client for *Client details*, *Add as friend*, or to ask for the list of its files. Many clients do not let
others see it.

### Add a download

- **From a link:** *File → Input link*, and paste an `ed2k`, `magnet` or `sig2dat` link, or the address of
  a `.torrent` file. `sig2dat` links need a core with the Fasttrack network. The core cannot use `https://`
  addresses: Sancho downloads the `.torrent` file from this computer and sends it. Other files cannot be
  downloaded from an `https://` address. If the certificate of the site is not valid, Sancho asks you
  (see [Preferences](preferences.md#https-certificates)).
- **From a file:** *File → Load .torrent files*, or `Ctrl+T`.
- **From the web browser:** see [Links and .torrent files](links.md).
- **From a search:** double-click a result.
- **From an address of `http`, `ftp` or `ssh`:** the **+** button of the status bar, for a file that is not a torrent. It needs
  the network FileTP:

    ![The window to download from an address](../img/add-http.png)

- **By dropping it** on the list. See [Drag and drop](views.md#drag-and-drop).

If the status bar says that the core cannot use the trackers of a new torrent, it will have few sources or none:
the core only uses `http` and `udp` trackers.

If the disk of the core is full, the status bar has *Disk full* until there is space again:

![The status bar with the disk of the core full](../img/disk-full.png)

Hold the pointer over it, or click it, to see what happens. The downloads are queued, and go on by themselves when there
is space. See [Troubleshooting](troubleshooting.md#disk-full).

*Tools → Download history* lists the downloads that are already complete. *Delete history...* empties the list; the
files are not touched.

## Shared files

![The shared files](../img/shares.png)

The list has what you have uploaded of each file, how many times it has been asked for, how many users are downloading it now,
and its hash. For a torrent, the hash is its identifier (infohash). Click the title *Downloading* to see first the files with more
users. It is updated every 5 seconds, and a user who has just arrived can take a little more to be counted. What you download
is shared when it is complete. To share other files:

1. Press the **+** button, *Share a new directory*:

    ![The window to share a folder](../img/share-folder.png)

2. Write a folder **of the computer of the core**. *Browse...* looks in yours, so use it only if they are the same.
3. Choose *What is shared*:

    | Value | What it shares |
    |---|---|
    | `only_directory` | The files of that folder, without the ones inside it |
    | `all_files` | Also the ones of the folders inside it |
    | `directories` | Each folder inside it as one thing, as a torrent with several files |
    | `mp3s` | The `.mp3` files of less than 10 MB, also in the folders inside it |
    | `avis` | The `.avi` files of more than 500 MB, also in the folders inside it |
    | `incoming_files` | Like `all_files`, and the finished downloads of one file are saved there |
    | `incoming_directories` | Like `directories`, and the finished downloads of several files are saved there |

4. With *Priority*, the files of a folder go before the others.

The red button stops sharing a folder. It does not delete the files. The last one, *Reshare directories*, looks for new files
now: the core does it by itself every 30 minutes.

*Compute torrent*, in the menu of a file, makes a `.torrent` of it, with the address of its tracker and a comment. It needs
BitTorrent:

![The window to create a torrent](../img/compute-torrent.png)

### The details of a shared file

Right-click a file and open *File details*:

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

*Search type* is where to search: *Remote*, in the networks; *Local*, in what the core has already seen; *Subscribe* keeps the
search open for the new results.

### The results

![The results of a search](../img/search-results.png)

Each search has its tab. Double-click a result to download it. The ones in green are files that you already have. Hold the
pointer over one to see its data, or open *Result details* in its menu:

![The details of a result](../img/result-details.png)

- *Avail* is how many users have the file. With more, it is faster and more likely to be what it says.
- The **Delete** key takes results out of the list.
- The buttons of the title close all the tabs, ask more servers (*Extend searches*) and stop receiving results.
- The box at the right filters the results. See [Filter a list](views.md#filter-a-list).

## Servers

![The list of servers](../img/servers.png)

Only some networks have servers, such as eDonkey. The core connects to them by itself. The tabs at the bottom are for the
connected ones and for all.

Right-click a server to connect to it, disconnect, remove it or mark it as preferred. *Blacklist server* removes it, and it is
not added again. *Get server users* fills the list below, if the server answers.

The column *Id* says if the others can connect to you: with *high*, yes. With *low*, [open the
ports](core-options.md#open-the-ports).

The buttons of the title remove the old servers, and add one or a list of them:

![The window to add a server](../img/add-server.png)

*Add server.met* gets a list of servers from an address. There is no address by default: type one you trust, and
Sancho remembers it. With an `http://` address, the core keeps it and updates the list by itself. With `https://`,
Sancho downloads it only once.

![The window to add a list of servers](../img/add-server-met.png)

## Console

![The console, with an error in orange and a warning in yellow](../img/console.png)

You can type any MLDonkey command here, and Sancho [proposes them](#commands-while-you-write); `?` lists the main ones. The button at the right of the status bar opens another console
at the bottom, to see it from any tab. Both always have the same text. Lines where the core refuses something or reports
an error are orange, and its warnings, such as a full disk, are yellow. You can change both colors in
*Tools → Preferences → Appearance*.

The two consoles move on their own: if you go up to read something, a new text does not take you to the end.
*Clear*, in the right-click menu, empties both.

### Commands while you write

![The commands that have "share" in their names](../img/console-commands.png)

Over the line there is a list of the commands that match what you have written, first the ones that start with it. Each one
has its parameters and what it does. The core sends the list, so it is in English and only has the commands of that core.

| Key | What it does |
|---|---|
| `Tab` | Completes the command. It never sends it |
| `↑`, `↓` | Choose another one. Without the list, they bring back the commands that you have sent |
| `Enter` | Sends what you have written. If you have chosen one with the arrows, it only completes it |
| `Esc` | Closes the list. Again, it empties the line |

You can also click a command. After its name, the list changes to its parameters, with the one that you are writing in
bold: `<…>` is necessary, `[…]` is optional, and `|` separates the values to choose from.

After `set` and `voo`, the list has the options of the core with their values, except the passwords. After `help`, it has
the commands again.

To turn it off, use [Preferences → Sancho → Console](options.md#sancho-console).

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

## Statistics

![The speed graphs and the networks](../img/statistics.png)

At the left, what each network has downloaded and uploaded. At the right, the speed of the last minutes, with the one of now in
the white box. The networks that send more numbers have their own tab at the top, for example with the clients of eDonkey by
program.

The graphs only have what has happened since Sancho was opened. Double-click one to change how it is drawn: with
shades, with bars or with a line.

### Graph history

In *Statistics*, right-click the title of a graph and open *Graph by hours*. Each hour has two bars, the average and the
maximum. *Delete graph history...* empties it, and asks first.

## Friends

![The list of friends](../img/friends.png)

A friend is a user of eDonkey that you want to keep: the core connects to them, keeps a place for them to download from you, and
you can send them messages.

- **Add one:** *Add as friend*, in the menu of a client, or *Add friend by IP*, with the address and the port (usually 4662).
- **Talk:** double-click the friend. When somebody writes to you, the status bar says *New message!*. Click it to read it.
- **See their files:** *Request client files*. If the friend allows it, their folders and files appear at the right, and you
  can download them.

The messages are not encrypted.

## Rooms

Some networks have chat rooms. If one of yours has them, they are in the list. Right-click a room and choose *Set: Open* to
go in, or *Set: Closed* to leave. Its tab has the conversation and the users who are there, and you can add any of them as a
friend. With eDonkey and BitTorrent the list is empty.

## Web browser

*WebBrowser* opens web pages inside Sancho. The difference with yours is that the `ed2k`, `magnet` and `sig2dat` links, and the
`http` addresses of `.torrent` files, go directly to the core.

- Write an address and press Enter.
- The buttons with a number are your [favorite pages](options.md#buttons): there are none until you write them. Right-click the title for another tab, and for the favorites that
  you have imported from your browser.
- On Windows it uses Microsoft Edge (WebView2).

## The menus

| Menu | What it has |
|---|---|
| *File* | Add links and `.torrent` files, connect and disconnect, *Kill core* and exit |
| *View* | The tabs, and which ones you see |
| *Tools* | *Download history*, *Users and groups* or *Edit profile*, *Host manager*, *Preferences*, and [others](views.md#other-entries-of-the-tools-menu) |
| *Help* | This guide, tell us about a problem, look for a new version, and *About* |

> *Kill core* closes MLDonkey for everyone. You cannot start it again from Sancho, unless Sancho has its program.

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
