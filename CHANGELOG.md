# Changelog

Notable changes to this preservation/modernization of **Sancho**.
Format loosely based on [Keep a Changelog](https://keepachangelog.com/).

The upstream project's original changelog (2004–2006) is preserved at
[`appimage/usr/bin/distrib/ChangeLog`](appimage/usr/bin/distrib/ChangeLog). The
authentic early **0.9.4-23** source lives at the `0.9.4-23` tag
(`git checkout 0.9.4-23`).

## [Unreleased]

### Added

- **The console proposes the commands while you write.** A list over the line shows the commands that match, with their
  parameters and what each one does. After a command, it shows its parameters, with the current one in bold. After `set` and
  `voo`, it proposes the options of the core with their current values. `Tab` completes without sending anything. The list
  comes from the core, so each one shows its own commands, in English. It can be turned off in *Preferences → Sancho →
  Console*.

### Fixed

- **Sancho stopped with an error when you took away your own permission of administrator.** It happened with an administrator
  by a group who left that group, in the window of the group or of the user, if the answer of the core came after the windows
  had closed.

## [0.9.20] — 2027-01-02

### Added

- **Edit profile.** Users who are not administrators have this entry in the Tools menu instead of *Users and
  groups*, to change their own mail and password. It also shows their groups, default group, folder and
  limit of downloads, which only an administrator can change.
- **Members of a group.** The window to edit a group has the list of users, to choose who belongs to it
  without opening each user. It also works with the group `mldonkey`. It warns if a user is left without a
  default group, or if you would stop being an administrator.
- **Details of any shared file.** *File details*, in the menu of the Shares tab, was only there for the ones
  with several files inside. It now shows the size, uploads, requests, format and hashes of any of them, and
  has a button to copy the ed2k link.
- **Who is downloading a shared file.** Its details have a tab with the users who are downloading it now. The
  list, the uploads and the requests are updated every 5 seconds while the window is open.
- **Who downloads and hash in the list of shared files.** Two new columns in the Shares tab: how many users are downloading each
  file now, and its hash, or the identifier of a torrent. Click *Downloading* to see first the files with more of them.
- **Download from the details.** The details of a search result and the files of a client have a *Download*
  button.
- **Rename and delete bandwidth options.** The window of the bandwidth has the buttons for it. The three that
  come with Sancho cannot be deleted.
- **Copy in the *Debug* window.** Copies the whole text.
- **Encrypted passwords.** The passwords of the connections were saved in `sancho.pref` as plain text. They are now encrypted: in
  Windows with your account, and in Linux and macOS with a key in a file that only your user can read. The ones that you had are
  encrypted the first time. On another computer they have to be written again.
- **Copy of the settings when you change the version.** The first time that Sancho opens the settings of another version, it
  keeps a copy of them as they are, in the `backup` folder beside `sancho.pref`, before it changes anything. The last 5 are kept.
  If they are from a newer version, it asks if you want to go back to a copy, which you can choose, open them anyway or quit.
  The guide says how to go back to the version before. The copies are exact, so the ones of the versions before 0.9.20 have the
  passwords without encryption.
- **Scheduled copies of the settings.** Sancho copies its settings when it closes and every 4 hours, if something has changed. The new
  page *Copies* of the preferences has when they are made (also when it opens, or every so many hours, days or weeks), which ones
  are kept (the last ones, and one of each day, week and month) and another folder for them, for example in another disk. They do not
  affect the copies of a version change. Its *Saved copies* tab shows all of them in a line of time and in a table, to make one
  now, delete them, or go back to one: Sancho restarts with it, and keeps the settings that you had.
- **Notice of the torrents without useful trackers.** The core only uses `http` and `udp` trackers. If it says
  that a new torrent has none, the status bar shows it, with the name and if it can still find sources.
- **Notice of the torrents that you have already.** If the core says that a torrent is downloaded already and that it
  shares it, the status bar shows it.
- **Notice of a full disk.** When the core says that its disk is full, the status bar has *Disk full* for as long as it
  lasts, and explains what happens: the downloads are queued, or the core does not save its settings. It was only in the
  console, which the users who are not administrators no longer have. It also says when a download is complete but does not
  fit in the folder of the finished ones.
- **Options that the core cannot use (GUI protocol 45).** From this version of the protocol, the core says which of its options do
  nothing in it, such as the ones of a network that it does not include. The preferences show them disabled, with the reason, and the
  bandwidth window does not offer them. Only for administrators; with older cores everything works as before.
- **Status tab.** How the core is, at a glance: its address and version, the speeds with their limits, the downloads and
  the uploads in progress, the shared files, what it has downloaded and uploaded since it started, how long it has been running, and the free space
  of its fullest disk. Below are its active networks, its volumes, with how full each one is and the folders that it has, and
  its services and ports. *Show core details* has the text with everything. Only for administrators; with a core older
  than GUI protocol 44, for everybody. It is the last tab, and *View → Tab selector* can move or hide it.
- **History of the notices.** The *Notices* page of the Status tab keeps the ones that the status bar has shown, which are
  there for only a few seconds. Each one is information, a warning or an error. They can be filtered by text and by type, and
  sorted with a click on a column. They are lost when Sancho closes.
- **Notices in the notifications of the system.** When Sancho is not in front, its notices also go to the notifications of
  Windows, or the ones of your system. The title says what has happened, or how many notices there are if several come
  together. Click one to open Sancho. It needs the tray icon, and can be turned off in *Preferences → Sancho → General*.
- **`server.met` from an `https://` address.** Sancho downloads the list and sends the servers to the core. It is
  only once: with an `http://` address the core keeps it and updates the list by itself.
- **Certificates that are not valid.** When an `https://` site has one, for example a server of your own network
  that signs its own, Sancho shows the certificate and you can allow the site, as in a web browser. It asks again
  if the certificate changes. The new page *https certificates* of the preferences has the list of allowed sites,
  and an option to accept any certificate.
- **Connect from the host manager.** *Connect* saves the connections and goes to the selected one. Before, the
  window could only save them, and then you had to use the File menu.
- **Private key of the SSH tunnel.** The *SSH tunnel* tab has a field to choose its file. Before, Sancho could only use
  the keys `id_rsa` and `id_dsa` of the `.ssh` folder, and the window did not say so. Without a file, it now tries
  `id_ed25519` and `id_ecdsa` too.
- **Test a connection.** The host manager and the first start have *Test connection*, which logs in to the core, directly
  or through the tunnel, and *Test tunnel*. They say what is wrong, and do not change the current connection.

### Changed

- **List of networks in the preferences of the core.** *Core → Networks* has the name of each network, with its icon and what it is
  for, instead of `enable_donkey`, `enable_servers`... Servers, Kademlia and Overnet are below Donkey, because they do nothing
  without it: while it is off they cannot be changed, and they keep their values. The networks that the core does not include are
  together at the end. *All the options* still has the names of the core.
- **Only the pages of the networks that are on.** In the preferences, the page of a network goes when you turn it off in *Core →
  Networks* and comes back when you turn it on, with Kademlia and Overnet below Donkey. Its options keep their values, and are
  still in *All the options*. The pages have the same names as the list: Gnutella2 and DirectConnect.
- ***Save* and *Apply* only when there is something to save.** In the preferences they are disabled until you change something in any
  page, and again if you undo it or after you apply it.
- **Clients table below the downloads.** It was at their right, where neither of the two tables had room for its columns. If you have
  moved it, it stays where you put it.
- **Icon of the connected clients.** It was a question mark. It is now a user with a check mark.
- **Users and groups only for administrators.** The entry is no longer in the menu for the other users, nor
  when you are not connected or the core is older than GUI protocol 44 (it was there, but disabled). If an
  administrator loses the permission with the window open, it closes.
- **No Shares tab or uploads panel without permission.** The core sends the shared files only to users who
  can list or add them, and the uploads (at the bottom of Transfers) only to users who can see them, so for
  the others both were always empty. They are now hidden, and come back if the user gets the permission.
  This needs a core with GUI protocol 44; with older ones they stay.
- **Console only for administrators.** The tab and the button of the status bar are hidden for the other users, because
  the core also sends them texts that are not theirs. What Sancho tells them in the status bar is still there, and now
  also says when a torrent is already in the download queue, which was only in the console. It comes back if the user
  gets the permission. This needs a core with GUI protocol 44 too. If the user had chosen only hidden tabs, Transfers
  is shown.
- **New look for the windows of users and groups, for the ones that ask for a value** (rename, add a
  server or a friend, share a folder, priority, password of the core...), **for the ones with
  details, for the ones of the Tools and Help menus** (bandwidth, columns, colours, core log, link
  extractor, history, about...) **and for the first start, the host manager and the preferences.** They
  have a header that says what the window is for, and the button says what it does (*Add*, *Save*,
  *Delete*...) instead of *Ok*. In most of them, *Save* is only enabled when something changes. In the windows
  that delete something, the Enter key cancels.
- **Complete guide.** It has every option of Sancho, with its value when it is new and a picture of each page; the most
  useful options of the core; how Sancho and the core work, with diagrams; how to customize the window; and examples step by
  step. The tabs that were missing are there too. All the pictures are new.
- **New icon of Sancho.** The two arrows are still there, now with simple lines like the other icons. It is sharp at
  any size: in the title of the windows, the task bar, the tray, the installers and the documentation.
- **New icons.** The menus, the tool bars, the tabs, the tables and the status bar have the same style of icons as the
  windows, and they are sharp with any display scaling. Green is for what adds or is right, red for what deletes or is
  wrong, and amber for what waits. The active tab is green. Each network has its icon and color, and the mark for a
  network without servers, or with few, is still there. The country flags and the logos of other programs are the same.
- **Icons of the files.** Each type of file has its own icon: video, sound, picture, document, archive, disc image,
  program or torrent. Before, it was the one of the program of Windows that opens it, which was blurred with a display
  scaling over 100 %. Many current formats are now recognised, such as `webm`, `opus`, `docx`, `epub`, `xz`, `webp` or
  `deb`, also in the filter of the downloads by type.
- **New start window and *About*.** They keep the logo and the lettering of Sancho, now on white and sharp with any
  display scaling. The start window has the icons of the tabs, which turn green as each one is ready.
- **Search panel.** The *Simple*, *Advanced* and *Audio* tabs have icons, with each name above its field and the filters in
  two columns, and the minimum and the maximum size are together. An empty filter says so, for example *Any*. What you
  type, the network and the types go with you when you change the tab, the Enter key searches from any field, and *Clear*
  empties them all. The help about `AND`, `OR` and `ANDNOT` is in the **i** next to the name. In a low window there is a
  scroll bar.
- **One text for the two consoles.** The tab and the console at the bottom always show the same, also what you type, and
  *Clear* empties both. Before, what the core said while no console was open was only in the first one that you opened, and
  a closed one lost what came in the meantime. Each one has its own scroll: if you go up to read something, a new text no
  longer takes you to the end, and if you are at the end, you stay there when the size of the console changes.
- **Web services.** The menu of a file, and the information of a search result, have *ed2k statistics*: the servers that
  have the file, its names, its sources and its history, from [ed2k-stats](https://ed2k.shortypower.org/). Bitzi, Filehash,
  Razorback2 and Emugle are no longer there: they have closed, and some of their addresses now belong to others. The
  sites that you add in the preferences are still in the menu.
- **More errors stand out in the console.** The texts that say that an address cannot be used are also in orange.
- **Questions and notices.** They have the same look, and their buttons say what they do instead of *Yes* and *No*.
  To cancel several downloads, the question has the list of them. The one to kill the core says what happens.
- **When Sancho cannot connect.** The notice says why, with the address, and has *Try again*, *Change connection...*
  and *Quit*. Before, *Yes* always opened the list of connections. With a wrong password, *Try again* asks for
  another one. While the access is locked, the time that is left goes down, and *Try again* is enabled at the end.
  If you cancel the list of connections, Sancho goes back to the notice instead of closing.
- **Simpler SSH tunnel.** The host and the port of a connection are always the ones of the core. Before, with a tunnel
  they had to be `127.0.0.1` and a local port, and the ones of the core were in the other tab. Sancho now chooses the
  local ports, and the SSH server can be empty if it is the computer of the core. The saved connections are converted,
  but an older version of Sancho does not understand the new ones with a tunnel.
- **Questions of the SSH tunnel.** They are in the language of Sancho, and say what to look at before you go on: the
  fingerprint of the server, or that its key is not the one of the last time. They were always in English.
- **They check what you type.** The windows for an address say how it has to start, and when a server is not
  found or the destination folder does not exist, the window stays open to correct it.
- **Details of a download, in tabs.** The information, the names of the file, the comments and the files inside
  each have their own tab, and the window can be resized. The values can still be copied with the right button.
  *Rename* is only enabled with a different name. The list of names always has the one of now, also if the core
  does not know any other, and it is updated while the window is open.
- **The clients of a download, in its details.** The new *Clients* tab has the same table as the Transfers tab, with its
  menu, and its title says how many are connected and how many there are. It is updated each second. Its columns, its order
  and its filter are its own, so the ones of the Transfers tab do not change.
- **Deleting the history asks first.** Both the download history and the graph history.
- **Graph history.** Two bars for each hour, average and maximum, with the time of the clock. It opens at the
  last hours.
- **Host manager.** What you type is of the selected connection, without having to save it before you choose
  another one. The connections are at the left, and the SSH tunnel has its own tab, so the window is always
  small. Sancho warns you if the host and the port do not go through the tunnel. After an error, the window
  opens with the connection that failed, not with the default one.
- **Preferences.** The options are in groups with a title, with shorter texts. The longest tabs, such as
  *Downloads*, have a row of buttons below the tabs for their sections. The options that need more explanation
  have an **i** next to their name, which shows help with examples. The language is chosen by its name. The pages
  of the core are together, below *Core*. Only what you change is saved, so an option of the core that another
  person changed at the same time is not lost. The mouse wheel moves the page and never changes a value.
- **Options of the core that need a restart.** They have a `*` in the preferences. When you save one, Sancho says
  that the core does not use it until it restarts, and the option stays marked until then. An option that the core
  refused is not in the notice.
- **Options that the core refuses.** The preferences have a notice with them, and the previous value comes back.
  Before, only the status bar said it. If the core says that a port is already in use, belongs to another option or is
  not valid, Sancho says it too, also when you turn on a network.
- **Networks that the core does not have.** A core can be built without some networks, and its options to turn
  them on do nothing. They are now off and disabled in the preferences, with the reason, also if the core has
  them saved as on. The ones of Overnet, Kademlia and the eDonkey servers say that they are part of Donkey or
  what they do.
- **Pages for Overnet and Kademlia.** They are below *Donkey*, with a core that sends their options, such as the
  port. The cores up to now do not send them.
- **Translations.** The 13 languages that were incomplete have all their texts, and the old texts that no longer matched
  the English ones are updated. They are translated with AI and not reviewed by native speakers, so corrections are
  welcome.
- **Error report.** Sancho no longer adds the folder of its settings or the SSH server to the text, because the
  report is public. The same button copies it and opens the form.

### Removed

- **Options that did nothing.** The folder of the Internet Explorer favorites never had an effect. The program of
  the web browser is now only shown on Linux, because Windows and macOS always use the one of the system.
- **The macOS package, for now.** GitHub does not assign a machine to build it, so the releases since 0.9.14 do not have it.
  It is no longer tried. The last release with the package is 0.9.13.

- **No old pages in the web browser.** The buttons 1 to 4 of the *WebBrowser* tab went to four torrent sites of the time of
  the first Sancho. They closed years ago, and one of the addresses was taken by others. The buttons are now empty: write
  your own pages in *Preferences → Sancho → Browser*. If you had already changed them, yours are kept.
- **Clearer option for the priority and availability.** *Write the priority and availability as numbers* did not say what it
  does, which is to add the word. It is now *Write the priority and availability in words too*, and works the same.

### Fixed

- **The Linux packages did not start.** The `.deb` and the `.rpm` of 0.9.19 were installed, but Sancho closed at once, because of a Java
  option that is only for Windows. They now also install GTK 3 if it is not there, can be installed in Debian 12 and in systems
  without a desktop, and are in the menu of the desktop with the Internet programs.
- **Selected tab in Linux.** In the servers, the search results and the web browser, its text was white on a white background.
- **Accents in the download history.** The names saved by old versions had `�` in place of each accent. The file was right, and they are
  now read well.
- **A tab that stopped.** If you chose in the *View* menu the tab that was already open, it was no longer updated until you changed to
  another one.
- **Number of clients of a download.** The title of their table could go on with the old number when the list was already empty, or count
  as connected one that had left.
- **Availability of a client.** It was lost when a client left the sources of a download and came back.
- **Activity of a client.** Its details had `rank:-1` or `rank:0` when it was not in a queue or its place was not known. They now have its
  state.
- **Decimals of the speeds.** The details of a download and the statistics had always a point, and the rest of Sancho what your system uses.
- **OpenFT in the preferences.** The option to turn it on did not say that the core does not have that network.
- **Dates of the installed Sancho in English.** The dates of the certificates and the format of the times were the English ones in the
  installers, whatever the language was. The installed program also takes about 35 MB less.
- **Settings that could be lost.** If the computer stopped while Sancho saved them, or the disk was full, the file could be left
  incomplete. The old one is now kept until the new one is complete. If the file cannot be read, Sancho says so and
  does not write over it, and a damaged file no longer stops Sancho from starting.
- **Connecting again.** If you disconnected and connected at once, Sancho could go on with the data of the old connection,
  and what you did then, such as pausing a download, did not reach the core.
- **Error when the connection is lost.** If it happened just when Sancho was updating the networks of the search, the window of
  the errors appeared.
- **Buttons of the console and of the web browser.** After you changed how many there are in the preferences, they were cut
  until you opened Sancho again.
- **Servers without a name.** With some networks the table said `<unknown>` in English, in any language.
- **Number of uploaders.** The header of *Uploaders*, in Transfers, could keep the old number when somebody stopped
  downloading, and so could the ones of the clients, the friends and the users of a room.
- **Ed25519 keys in the SSH tunnel.** The installers and the self-contained jar could not use them, neither yours nor the
  one of the server.
- **Minimum sources in the *Audio* tab of the searches.** The filter did nothing there.
- **Bar of chunks.** It was blurred with a display scaling over 100 %, and could skip some chunks. With more
  than 200 chunks, the one of the table could show only the first ones, about half of the file in the worst case. The
  one of the details did not change when a chunk was completed until the availability changed too.
- **Ports that changed by chance.** *Restore defaults* put another port in some options of the core, because their
  default value is a random one each time that it starts. It no longer touches them: the ports of Donkey, Overnet
  and Kademlia, and the one of the DHT of BitTorrent.
- **SSH tunnel without an answer.** If the server accepted the connection and did not answer, Sancho waited for ever
  without a window. It now uses the limit of *Wait for the core*.
- **Check for a new version.** Sancho said that there was a new version when the published one was older than yours.
- **A core of this computer, in the first start.** Sancho did not start the program that you chose until the next
  time that you opened it, so the first connection failed.
- **Changes kept after *Cancel* in the preferences.** The language, the double click on a file and the preview
  programs were changed at once, even if you cancelled.
- **Filter of the options of the core.** What you had changed was lost when the filter hid it.
- **Priority of several downloads.** With an amount to add for each file, the priority could go beyond the
  limit of 255.
- **Buttons that did nothing without permission.** Some buttons, such as *Reshare directories* in the
  Shares tab, send a console command. If the core refused it, only the console said so. The status bar now
  shows it too.
- **MP3 tags.** The window to edit them was always in English. A file without a genre keeps it that way when
  you save, and a genre that is not in the list can no longer be typed, because it was lost.
- **`https://` addresses of `.torrent` files.** The core cannot use them, so nothing happened. Sancho now
  downloads the file and sends it to the core, from any place where you can put a link. It says so in the status
  bar if it cannot, or if the address is not of a torrent. The same happens with an `http://` address that leads
  to an `https://` one, if the core says it.
- **Link extractor.** It did not work with the pages that start with `https://` or that lead to one, and it did
  not find the torrents with that kind of address.
- **Files saved out of the folder.** When bringing a file from the core to this computer, a name with `..` could
  save it out of the chosen folder. Those parts of the name are now left out. On Windows, a name with characters
  that are not allowed, such as `:`, no longer fails.
- **Password on the screen.** If a download from the web interface of the core failed, the message had the
  address with the password in it.
- **Find in the console.** The Enter key searched twice, so it skipped every other result.
- **Core log.** Saving the window removed the words that it did not know from the setting of the core.
- **Default columns.** The *Default* button also showed the columns that are hidden by default.
- **"&" in the details and in the information of a search result.** A name or a comment with this sign was shown
  without it.
- **Connection lost with a row selected in Shares.** It gave an error, and the tabs after it and the status
  bar did not notice that there was no connection.
- **Negative "Remaining".** If the core reports more downloaded data than the size of the file, the
  Remaining column and the file details show 0 instead of a negative number.

## [0.9.19] — 2026-12-31

### Added

- **Notice when the core cannot use a `sig2dat:` link.** These links only work in the Fasttrack network,
  which not every core has, and the core says nothing about them. Sancho now shows it in the status bar
  and does not send the link. A link opened from the web browser on Windows shows it in a message.

### Fixed

- **"Widget is disposed" after a reconnection.** If the core connected again while you were in another tab,
  going back to Servers, Shares or Rooms could fail, because the table still used the rows of the previous
  connection.

## [0.9.18] — 2026-12-31

### Added

- **User guide and documentation site.** <https://vsc55.github.io/sancho-p2p/> explains how to install,
  connect and use Sancho, with pictures, and has the technical documentation.

### Fixed

- **The links to the home page work again.** *Help → Homepage*, the *About* window and the Sancho button
  of the web browser tab opened the original site, which no longer exists. They now open the new
  documentation site, <https://vsc55.github.io/sancho-p2p/>.
- **Feedback and bug reports go to this project.** *Help → Feedback* and the button of the error window
  wrote an email to the original author, who does not take part in this project. *Feedback* now opens
  <https://github.com/vsc55/sancho-p2p/issues>, and the error window opens the bug report form there. Since
  those reports are public, the error window no longer asks for the settings file, which can have passwords,
  and leaves its path out of the part to copy.

### Removed

- ***Help → Donate*.** It only opened the same dead site.

## [0.9.17] — 2026-12-30

### Added

- **Manage the users and groups of the core (GUI protocol 44).** *Tools → Users and groups* lists them
  and lets an administrator add, edit, rename and delete users and groups, and change passwords. A user
  with downloads can only be deleted by giving them to somebody else. Without administrator rights you
  see only your own user, and can change your password, mail, default group and folder. If you change
  your own name or password, Sancho also updates the saved connection. It needs a core that speaks
  protocol 44; with older cores the menu entry is disabled and everything else works as before.
  Passwords travel to the core unencrypted, as they already did at login. The new texts are in English
  and Spanish.
- **Choose the owner and the group of a download from a list.** With a core that speaks protocol 44, the
  menu of a download has one entry, *Owner and group*, with the users and groups of the core, instead of
  typing the names for *chown* and *chgrp*. It only offers the changes that the core accepts, and works
  with several downloads at once.

### Fixed

- **Two messages to the core could get mixed.** The window and the internal timer of Sancho can send at
  the same moment, and then the core received a broken message. Now they are sent one after the other.
- **Cancelling *chown* or *chgrp* in the menu of a download still sent the command,** with
  the name "null". The core normally refused it.

## [0.9.16] — 2026-12-30

### Added

- **Errors, refused requests and warnings stand out in the console.** The lines in which the core
  reports an error or refuses something ("You are not allowed to ...", "Failure: ...", a link it does
  not recognize, an unknown command) are shown in bold orange, and its warnings, such as a full disk,
  in bold yellow. It applies to the Console tab and to the console of the status bar, not to chats.
  Both colors can be changed in the display preferences. It works with any core that uses those texts.
- **Texts for refused changes to the friends list.** If the core refuses to add or remove friends, the
  status bar says so in English or Spanish, as for the other refused requests.
- **The link of "Add server.met" is remembered.** The window offers the last link used, which can also
  be set in the preferences, on the new Servers tab. It is empty until you type one.

### Fixed

- **Error window at login when the core already has friends.** The friends table drew its rows before
  its list was ready, and Sancho opened a "Multiple Errors have Occurred" window with one error for
  each friend. The friends were listed correctly in spite of it.
- **"Add server.met" no longer suggests an address that does not exist.** The one it offered comes from
  the original program and is gone.

## [0.9.15] — 2026-12-30

### Added

- **Refused requests are shown in the status bar (GUI protocol 43).** When the core refuses a request,
  such as cancelling a download or changing an option, the status bar says so for a few seconds with
  the name of the file or option. Until now the reason only appeared in the Console tab. It needs a
  core that speaks protocol 43; with older cores everything works as before. The new texts are in
  English and Spanish; other languages show the English ones.

### Fixed

- **Error window when opening the "Core" options pages.** A core can send the value of an option
  without its description and default value. Sancho did not expect that, and the page failed with a
  `NullPointerException` instead of opening. Such an option is now shown with its name and value.
- **File details window: buttons that did not match the download.** Pause/Resume, Cancel and Commit
  changed as soon as they were clicked, even when the core refused the request, so the window could
  offer "Resume file" for a download that was still running. The buttons now follow the state that
  the core reports, and also change when the download is paused or resumed elsewhere.

## [0.9.14] — 2026-12-30

### Added

- **Support for GUI protocol 42.** From this version on, a core can report how long it will keep
  rejecting logins after too many failed attempts. The login dialog then says that access is
  temporarily locked and for how long, instead of "Invalid login!", and automatic reconnection
  shows that time as its countdown and retries when it ends. Cores speaking protocol 41 or older
  behave as before. The new texts are in English and Spanish; other languages show the English ones.

## [0.9.13] — 2026-09-11

### Fixed

- **Crash ("Widget is disposed") when a download's source list changed in the Transfers tree.**
  `CustomTreeViewer.myClear()` walked the `parentToItemMap` / `parentToChildrenMap` caches and
  called `setData(null)` on every `TreeItem` it found, without checking whether the widget was
  still alive. SWT disposes an item's descendants whenever a row is recycled (`setItemCount(0)`
  in `replace()`, a shrinking `tree.setItemCount()`, a disposed parent), which leaves stale
  references behind in those maps — every other reader in the class (`replace`,
  `replaceChild`, `removeChild`) already guards with `isDisposed()`, `myClear` did not. Removing
  a file source (`DownloadTreeContentProvider.onUpdate` → `removeChild`) takes the `myClear`
  fallback whenever the child is no longer in its parent's map, so a stale entry there threw out
  of the `Display.readAndDispatch()` loop and brought up the bug dialog. The three map-held item
  accesses in `myClear` now check `isDisposed()` first (the collapse branch too, since the
  `setItemCount()` right above it can dispose rows collected moments earlier).

## [0.9.12] — 2026-07-24

### Fixed

- **Section-button icons no longer show a black or white box when active or hovered.** The
  highlighted button image is generated at runtime by brightening the base icon's non-transparent
  pixels, but transparency was detected only through the palette's `transparentPixel` (index-based,
  as in indexed GIF/PNG). Modern SWT loads 32-bit RGBA PNGs with an alpha channel instead, so the
  three 32-bit icons (Transfers, Search, Console — the only ones affected) had their transparent
  background painted: a dark box for Transfers/Console, a white one for Search. The generator now
  also honours alpha-channel transparency and preserves per-pixel alpha; indexed icons are unchanged.
- **The tray icon no longer opens a half-built window during startup.** Double-clicking the tray icon
  while the loading splash was still up restored an empty window with no work area — the tray exists
  early (to support starting minimized to it) and the splash pumps the event loop while tabs are
  created, so the click was handled mid-construction. Tray clicks are now ignored until startup has
  finished building the tabs and opening the window.

## [0.9.11] — 2026-07-21

### Fixed

- **Sancho could not see — or repair — a file/URL association left behind by an uninstall.**
  `WinRegAssociations.level()` treated any `shell\open\command` naming `sancho.exe` as correctly
  registered without checking that the executable still exists, so an association pointing at a
  removed or moved install reported as fine: the *Windows Registry* preference page showed it as
  registered and the startup check ignored it (it only offers the ones at `Level.NONE`). The state is
  easy to reach and breaks the association outright — the app registers under `HKCU` (which needs no
  elevation) while the MSI registers under `HKLM`, and since `HKCU` shadows `HKLM`, uninstalling
  leaves a user-level key aimed at a deleted executable that *also* hides the machine-level entry a
  later reinstall writes. Clicking a `.torrent` then silently does nothing. The association level now
  verifies the command's executable is still on disk and reports it as not registered otherwise, so
  the startup check offers to recreate it.

## [0.9.10] — 2026-07-21

### Changed

- **Windows installer toolchain modernized: WiX 3.14 → WiX 6, jpackage JDK 21 → 25.** WiX 3 has been
  end-of-life for years and the build was pinned to it only because the custom installer sources were
  WiX 3 syntax. `packaging/windows/wix/{main.wxs,ShortcutPromptDlg.wxs}` are now WiX 4+ syntax
  (`<Product>` + inner `<Package>` merged; a Component's `<Condition>` child became the `Condition`
  attribute; `Guid="*"` is now implicit; `BinaryRef`; `<Custom>` conditions as attributes), rebased on
  the jpackage 25 templates; the placeholder `overrides.wxi` was dropped in favour of jpackage's own.
  The installer localization files moved to the WiX 4 `v4/wxl` schema and picked up jpackage 25's
  renamed/added strings (`InstallDirNotEmptyDlgInstallDirExistMessage`, `OsConditionMessage`).
  Side benefit: the MSI shrank from **67.8 MB to 53.3 MB**.
- **The multilingual MSI pipeline was rebuilt on WiX 6**, which removed the WiX 3 `light` and `torch`
  that the previous flow used. `tools/wix-multilang.ps1` now recovers jpackage's own `wix build`
  command line from its `--verbose` log and replays it once per culture (changing only `-culture`,
  `-loc` and `-out`) — replaying rather than re-deriving it keeps the ~20 `-d` defines, and the
  `JpProductCode` among them, identical to the base MSI, without which the language transforms would
  be invalid. `torch` is replaced by the WindowsInstaller COM `Database.GenerateTransform`, and a
  shared `-cabcache` avoids recompressing the ~50 MB cabinet for every language. The resulting
  installer is unchanged in behaviour: one file, eight languages, auto-selected by the OS.
- **CI:** the release workflow now sets up JDK 25 and installs the WiX 6 dotnet tool
  (`wix 6.0.2` + the `WixToolset.Util`/`WixToolset.UI` extensions) instead of relying on the runner's
  WiX 3.14. WiX **7** is deliberately not used: it refuses to run until its Open Source Maintenance
  Fee EULA is accepted (`error WIX7015`), which a public CI build cannot do. `actions/upload-artifact`
  moved from v4 to v7, which targets Node 24 (v4 tripped GitHub's Node 20 deprecation warning).
- **CI: packaging changes can be dry-run.** Pushing a tag starting with `test` builds the whole
  Win/Linux/macOS matrix and generates, multilingual-checks and smoke-tests the MSI exactly as a real
  release would, but creates no GitHub Release and uploads to none — the packages are attached to the
  workflow run as artifacts instead. A manual `workflow_dispatch` behaves the same.

### Fixed

- **`build-app.ps1` could package a stale build.** It reused an existing `target/app-input` whenever
  the directory was present, so one Maven build can feed several packages (the Linux job builds `deb`
  and `rpm` back to back). A directory left over from an *earlier version* was reused just the same,
  silently producing an installer that reports the current version while shipping older code. The
  staged input is now discarded unless it holds a jar for the version being built. (Local builds only;
  CI always starts from a clean checkout, so released artifacts were never affected.)
- **The multilingual step could report success after failing to embed anything.** A read-only COM
  handle left open on the base MSI kept the file locked, so the embedding step could not open it for
  writing — yet the build still finished "successfully", producing a single-language installer. The
  handles are now released before embedding, the result is verified afterwards (sub-storage count and
  package language list) instead of trusting the exit code, and the embedding script aborts with a
  non-zero status naming the step that failed.

## [0.9.9] — 2026-07-20

### Added

- **The Windows `.msi` installer is now multilingual — a single file that shows its UI in the
  machine's Windows language.** One `sancho.msi` now carries **English, German, Spanish, French,
  Italian, Japanese, Portuguese (Portugal + Brazil) and Simplified Chinese**; Windows Installer
  applies the embedded transform matching the OS UI language at install time (falling back to
  English), so there is no per-language download and nothing to choose. German/Japanese/Chinese
  reuse jpackage's bundled strings; Spanish/French/Italian/Portuguese are hand-authored in
  `packaging/windows/wix-lang/`, while the standard installer dialogs/buttons come translated
  from WiX's `WixUIExtension`. The build (`tools/build-app.ps1 -Type msi`) does this automatically:
  jpackage builds the base English MSI and, via `--temp`, leaves its WiX intermediates behind, then
  the new `tools/wix-multilang.ps1` re-lights them once per language, generates a language transform
  (`torch`) for each, and embeds the transforms as LCID-named sub-storages with the package language
  list set. Embedding is done by the bundled `tools/wix-embed-transforms.vbs` (WindowsInstaller COM),
  so no Windows SDK sample scripts are needed on the build/CI machine. Adding a language is a new
  `.wxl` in `wix-lang/` plus a row in the script's language table.

### Changed

- **The installer's file/URL association checkbox is now localized.** The "Register .torrent files
  and ed2k:, magnet:, sig2dat: links…" checkbox in the shortcut-options dialog was hardcoded English;
  it is now a `!(loc.SanchoRegisterAssociationsLabel)` token translated in every language's `.wxl`.

## [0.9.8] — 2026-07-20

### Fixed

- **Clicking a client (or download) row could crash with `IndexOutOfBoundsException`**
  and, once guarded, silently lost the selection so the right-click menu had nothing to
  act on. The lazy/virtual Clients and Downloads tables resolved the selection by row
  index against the content provider's `sfList`, which can lag the widget's row count for
  a moment after the sources model changes. `CustomTableViewer.getSelectionFromWidget` now
  resolves the selection from each selected `TableItem`'s stored element (a clicked row is
  always rendered, so its element is present), falling back to the content provider by
  index only for a not-yet-rendered row; `getSFElement` is bounds-guarded in both the table
  and tree content providers, and null elements are skipped when building the tree selection.

### Changed

- **Detail dialogs no longer clip their field labels.** The File/Client detail dialogs gave
  every field-name label a fixed 100px width, so longer (e.g. translated) labels like
  "Visto por última vez" or "Antigüedad de las partes" were cut off. The labels now size to
  their text (the GridLayout column still aligns to the widest label), so the dialog grows to
  fit its content.
- **The column selector and Link Ripper windows are now resizable/maximizable.** `IDSelector`
  (its column table already fills, so a larger window shows more columns) gained a resizable
  shell style; `LinkRipper`'s shell style was spelled out with named `SWT` constants instead
  of the magic literal `2160` and a dead ternary, and gained a maximize button.
- **Performance: dropped `String.intern()` from the hot display formatters and label
  providers.** The size/rate/percent/time formatters in `SwissArmy`, the table label
  providers, and the model's display getters interned every returned string. Those strings
  are transient and mostly unique (they change every refresh), so interning deduplicated
  nothing useful while paying a native string-pool lookup per call on the per-cell/per-refresh
  path and permanently polluting the JVM-wide intern pool. Nothing compares these strings by
  identity, so the calls were pure overhead — removed from 22 files (55 call sites). The
  file-extension dedup and the wire-format intern in `MessageBuffer`, where identical strings
  from the core genuinely repeat, were kept.

## [0.9.7] — 2026-07-19

### Changed

- **Added a `docs/` technical documentation set** (English, with Mermaid diagrams rendered by
  GitHub): overview, architecture (packages, patterns, execution flow), classes + data model,
  MLDonkey protocol + CLI arguments, development guide, and version-history/provenance. Sections are
  numbered by the `docs/README.md` index.
- **Slimmed the root README** into a user-focused landing page: moved the deep
  build/dependency/packaging/CI/AppImage/silent-MSI detail into `docs/DEVELOPMENT.md` and the
  version-history table into `docs/HISTORY.md`, and added a Documentation section linking to `docs/`.
- **Repo housekeeping:** pruned unreferenced, platform-mismatched files from the legacy
  `appimage/usr/bin/distrib/` bundle (`sancho.reg`, `preview.sh`/`.bat`, `sendalltorrents`, the
  Windows/macOS `sancho.ico`/`.icns` icons), keeping the license/authorship docs, the upstream
  `ChangeLog` and the Linux icons; removed the dead `hm_0_protocol` preference default (never read).

### Fixed

- Corrected stale README content: dropped references to the removed IRC client, the abandoned
  `pircbot` dependency, and the deleted `sancho.utility.regex` adapter.
- **VS Code workspace encoding.** `.vscode/settings.json` forced the default (and Java) to
  ISO-8859-1, so UTF-8 files (`.md`, and the 16 `.java` using `—`/`•`/`✓`/`…`) opened as mojibake and
  risked corruption on save. The default is now `utf8`, with ISO-8859-1 scoped to `[properties]` only
  (Java properties must stay Latin-1). Matches the pom's `sourceEncoding = UTF-8`.

## [0.9.6] — 2026-07-19

### Added

- **Windows associations now show their current status and are checked at startup.** The
  Preferences → *Windows Registry* page shows, for each protocol (`ed2k`, `magnet`,
  `sig2dat`, `sfdl`) and the `.torrent` extension, whether it is currently associated —
  with Sancho or with another application — and at which level (user `HKCU` vs. machine
  `HKLM`), checking the per-user hive first. At startup (Windows only, on by default) Sancho
  checks for associations that are completely unregistered and, if any are missing, offers
  to create them at user or machine level — or to stop asking (which turns off the check).
  Associations already owned by another application are left untouched, not flagged. A new
  **Preferences → General** checkbox *"Check Windows associations at startup"* disables the
  check. The registry logic is centralized in a new `WinRegAssociations` helper (shared by
  the page and the startup check). New i18n keys `l.assoc.*` and `p.r.general.checkAssociations`.

## [0.9.5] — 2026-07-19

### Changed

- **Version scheme: plain incrementing releases.** Dropped the decompiler-era
  `0.9.4-<build>` suffix (a build counter frozen on the upstream `0.9.4`) in favor of
  ordinary incrementing versions — `0.9.5`, `0.9.6`, … The version number is now identical
  everywhere: the artifact file name, the in-app *About* dialog, and the installer's
  internal version.

### Fixed

- **Installers refused to upgrade an existing install.** Every `0.9.4-<build>` package
  carried the *same* numeric version (`0.9.4`; the `-<build>` part only lived in the file
  name), so once any build was installed, installing a different one failed — Windows
  Installer aborted with *"another version of this product is already installed"* (error
  1638), and apt/dnf saw no newer version. jpackage's `--app-version` now comes from the
  real, plain-incrementing project version, so the MSI `ProductVersion` (and the deb/rpm
  version) rises every release and a new build installs cleanly over the previous one.

## [0.9.4-77] — 2026-07-19

### Fixed

- **Windows file/protocol association did nothing on an installed (MSI) build.** The
  `.reg` file was written to `user.dir`, which for an installed launcher is the
  non-writable `C:\Program Files\…\Sancho` directory, so `FileOutputStream` threw *Access
  Denied* — swallowed by a silent `catch`, so no dialog appeared and nothing was
  registered (it only worked when run from a writable dev directory). It now writes the
  `.reg` to `java.io.tmpdir` (always writable) and surfaces a warning dialog if creation
  still fails. The executable path already resolves to the real `sancho.exe` via
  `jpackage.app-path`.
- **A failed screenshot save disappeared silently.** The Tools → Screenshot save
  (`ImageLoader.save` to a user-chosen path) had no `catch`, so a write failure (e.g. a
  non-writable target) produced no feedback; it now reports the error in a dialog. (Found
  while auditing for other permission-prone file writes — the registry `.reg` was the only
  one writing to a non-writable install-relative path; everything else writes under the
  writable user home directory.) New i18n key `l.saveFailed`.

## [0.9.4-76] — 2026-07-19

### Added

- **The Advanced-search "Format" dropdown is now configurable.** Its options were hardcoded
  in `SearchTab_Advanced` (`exe`/`bin`/`img`/`gif`/`jpg`); they now come from a new
  `searchFormats` preference (default `exe;bin;img;gif;jpg;mkv;mp4` — `mkv`/`mp4` added)
  editable under **Preferences → Display → Search** as a `;`-separated list. The advanced
  search tab rebuilds the dropdown from the preference and refreshes live when preferences
  are applied (no restart needed), preserving whatever the user currently has selected; a
  leading "" (no-format) entry is always kept. New i18n key `p.d.search.formats` (English
  base + `es_ES`).
- **The "Check for updates" feature now targets this fork's GitHub releases.** The old
  `http://sancho.awardspace.com/version.php` host is long dead, so `VersionChecker` now
  queries `https://api.github.com/repos/vsc55/sancho-p2p/releases/latest` over HTTPS (with
  connect/read timeouts, the GitHub-required `User-Agent`, and `Accept: application/vnd.github+json`),
  parses the release `tag_name`, and the "Visit" button opens the GitHub releases page.
  Triggering the check from **Help → Check version** is now *interactive*: it shows an
  explicit message box for every outcome — up to date, a newer release (dialog with a
  Visit button), or an error — instead of silently updating only the status line. The
  automatic start-up check stays quiet (status line, plus a pop-up only when a newer
  version exists and the pop-up preference is on). New i18n key `l.upToDate`.

### Changed

- **Renamed the decompiler's `var1`/`var2`/… locals to descriptive names across the rest
  of `sancho.model`** — the 87 model classes outside the already-cleaned collections:
  the domain objects (`File`, `Client`, `Result`, `Server`, `Network`, `SharedFile`,
  `Option`, `Room`, `User` and their protocol-version subclasses like `File41`/`Client19`),
  the `enums` sub-package (hand-rolled `AbstractEnum` + `EnumNetwork`/`EnumTagType`/…), and
  the `utility` wire-format sub-package (`MessageBuffer`, `MessageEncoder`, `Query`,
  `SearchQuery`, `Addr`, `Tag`, `Format`/`Format_OGx`, the `NetworkStat` trio, …). Only
  locals, parameters, catch/loop variables were renamed — no fields, method/class names,
  control flow, or literals changed. `sancho.model` now has zero `varN`. No behaviour
  change (verified: full 747-file compile clean).
- **Folded every remaining decompiled inner-class file in `sancho.view` back into its
  parent** — 334 split-out `Foo$1.java` / `Foo$Bar.java` fragments across 93 parent
  classes, completing the inner-class re-merge started earlier for `WebBrowserTab`/`MenuBar`/
  `sancho.core`/`sancho.utility`/the model collections/the JFace viewers. Anonymous
  listeners are inlined at their call sites as `new Type(){…}`; named classes
  (menu-item `Action`s, dialogs, comparators, view frames, stream monitors, …) become
  nested `static`/inner classes; the decompiler's `this$0` back-references, ~hundreds of
  synthetic `access$NNN` accessors, and `val$` captures are removed (loop-captured or
  name-colliding locals get an effectively-final descriptive copy). Cross-file references
  to a nested named type (e.g. `HostPage.TextLabel` from `SSHHostPage`) were updated.
  The `0.9.4-23` original was used as a structural template where available (72 of 93
  parents). **The entire source tree now has zero split-out inner-class (`$`) files**
  (down from 448 when the re-merge began). Genuine `Class.forName`/`class$` idiom fields
  are left intact. No behaviour change; verified by a clean full-tree compile (861→413
  source files). Existing `varN` locals inside un-restructured method bodies are left for
  a follow-up descriptive-rename pass (see ToDo).
- **Renamed the decompiler's `varN` locals to descriptive names across all of `sancho.view`**
  — 293 files, completing the descriptive-rename pass over the last package that still used
  them. Only local variables, parameters, catch-clause and loop variables were renamed
  (from their type and usage: `Composite`→`composite`, `SelectionEvent`→`event`,
  `MessageBuffer`→`buffer`, loops→`i`/`j`/`k`, `catch (IOException …)`→`ioException`, …);
  no fields, method/class names, the `class$` idiom, literals, escape sequences, imports,
  control flow, or comments were touched. **The entire source tree now has zero decompiler
  `varN` names** (every `sancho.*` package plus `org.eclipse.jface.viewers`). No behaviour
  change, verified three ways: a clean full-tree compile (413 files), a NUL/binary-corruption
  scan (none), and a per-file audit confirming every string/char literal is byte-identical
  to the previous version (no escape like ` `/` ` was altered).

- **Preferences dialog: MLDonkey core option sections are grouped and localized.** The
  left-hand tree used the core's raw English section names (`Bandwidth`, `Networks`, …).
  They now appear under a localizable `Core:` / `Núcleo:` prefix (mirroring the `sancho:`
  pages) with translated section names where available (`Bandwidth`→`Ancho de banda`,
  `Main`→`General`, …), falling back to the raw core name for plugin / network / unknown
  sections; the synthetic "Advanced" and "All" views get the same prefix. New i18n keys
  `p.node.section.*` (English base + `es_ES`).

### Fixed

- **The Preferences dialog's Restore-Defaults / Apply buttons were English on the core-option
  pages, and the "Restore Defaults" label was clipped.** They are now relabelled from Sancho's
  translations on every page type — not just the `sancho:` `CPreferencePage`s but also the
  `MLDonkeyPreferencePage` core pages — and each button is widened to fit its translated text.
- **The "Popup on new version" preference is disabled while the automatic version check is
  off.** The two checkboxes were independent, so the pop-up option looked meaningful even when
  it had no effect; it now greys out and tracks the "Notify me…" checkbox live (and after
  Restore Defaults).
- **Spanish `ToolItem` labels are translated.** The Web-browser and Console shortcut fields
  (and the "ToolItems" tab) showed the raw SWT term `ToolItem`; the `es_ES` labels now read
  "Botón" / "Botones".

## [0.9.4-75] — 2026-07-19

### Fixed

- **Windows file/protocol association registration required administrator and gave no
  feedback.** The page wrote to `HKEY_CLASSES_ROOT` (machine-wide → needs elevation) and
  ran `regedit.exe /s` silently — and regedit's manifest forces elevation, so it failed
  without admin even for a per-user write. It now imports via `reg.exe import` (which runs
  at the caller's level) and defaults to a **per-user** registration
  (`HKEY_CURRENT_USER\Software\Classes`, no administrator needed), with a "Register for
  all users (requires administrator)" checkbox for the machine-wide behaviour, and reports
  success or failure from the exit code. The generated `.reg` also had a broken
  backslash-doubling (a gnu.regexp→java.util.regex regression: `SwissArmy.replaceAll(p,
  "\\\\","\\\\")` was a no-op), so the executable path came out with single backslashes
  that the import mangled — now doubled with `String.replace`. The executable path is
  taken from jpackage's `jpackage.app-path` when installed, so the association points at
  the real `sancho.exe`.

### Changed

- **Folded decompiled inner classes back into their parent files** for `WebBrowserTab`
  (20 fragments), `MenuBar` (26), `WinRegPreferencePage` (6), and the whole `sancho.core`
  package — `CoreFactory` (9), `MLDonkeyCore` (1), `SSHCoreFactory` (2), `Sancho` (3) —
  plus `SwissArmy` (2) in `sancho.utility` and the 19 Trove-procedure classes across the
  `sancho.model.mldonkey` collections (`ACollection_Int`, `File`/`Client`/`Server`/
  `Network`/`Result`/`Room`/`Option`/`SharedFileCollection`), and the two custom JFace
  viewers in `org.eclipse.jface.viewers` — `CustomTableViewer` (12 anonymous listeners)
  and `CustomTreeViewer` (14) — so `sancho.core`, `sancho.utility`, the
  `sancho.model.mldonkey` collections and `org.eclipse.jface.viewers` now have no split-out
  inner-class files. Purely structural: anonymous listeners are inlined at their call sites, named
  classes (`WebBrowserViewFrame`, the favorite `Action`s, `AlphaInputDialog`,
  `URLListener`, `RegisterLink`/`RegisterExtension`) become nested classes, and the
  decompiler's `this$0`/`access$NNN` artifacts are removed. Loop-captured variables get
  an effectively-final copy where a listener needed it. The `0.9.4-23` original was used
  as a structural template where available. No behaviour change; the first, opportunistic
  steps of the inner-class re-merge (see ToDo). Verified: browser tab and all menus work.
- **Renamed the decompiler's `var1`/`var2`/… locals to descriptive names** across the whole
  `sancho.core` package (`ICore`, `MLDonkeyCore`, `MLDonkeyCoreMonitor`, `SSHCoreFactory`,
  `Sancho`) — e.g. `processMessage(int opcode, MessageBuffer buffer)`, `send(short opcode,
  Object[] args)`, the SSH proxy setup (`proxyHost`/`proxyPort`/`proxy`/`proxyPass`), and
  `Sancho`'s argument parsing (`arg`/`flag`/`value`) — and the whole `sancho.utility` package
  (`SwissArmy`, `ObjectMap`, `MyObservable`, `MyObserver`, `VersionInfo`), e.g.
  `calcStringSize(long size)`, `replaceAll(input, regex, replacement)`, `fileToByteArray`,
  the link/regex helpers, and the observer plumbing (`observer`/`arg`/`flags`). Also
  modernized `MLDonkeyCore`'s decompiled `Class.forName`/`class$` idiom for the active-tab
  check into a plain `instanceof SharesTab` / `instanceof TransferTab`, removing the two
  synthetic `class$…` fields and the synthetic `class$()` method. No behaviour change.

### Removed

- **The IRC client.** Sancho's built-in IRC window (server/channel console, channel-user
  list, connect dialog) was dropped, which removes the last unmaintained dependency:
  `pircbot:pircbot:1.5.0` (abandoned since ~2011, a parser for untrusted IRC server text).
  Deleted the `sancho.view.irc` package, the `IRCConsole` classes, the Tools → "IRC
  client" menu item, the IRC preference tabs (display colors + server/nick/channel), all
  `irc*` preference defaults, the IRC i18n keys across all 14 locales, and the `pircbot`
  Maven dependency. The uber-jar no longer bundles any pircbot/jibble classes. (The only
  remaining old dependency is Trove 2.1.0, which is stable, isolated, and pinned.)

## [0.9.4-74] — 2026-07-18

### Fixed

- **Size/rate numbers could intermittently corrupt or crash (data race).**
  `SwissArmy.calcStringSize` / `calcStringSizeGrouped` weren't `synchronized` yet shared
  the static `DecimalFormat` (`df000`/`df00`/`dfGrouped`) and `FieldPosition` with the
  already-synchronized `calcRate`/`percentToString`. The core reader thread formats sizes
  (shared-file totals, upload table) while the UI thread formats table columns, so the two
  raced on the non-thread-safe formatters → occasional `ArrayIndexOutOfBoundsException`
  from `DigitList` or garbled numbers. Both methods are now `synchronized` on the same
  monitor.
- **"Update Registry" on the File Extensions tab crashed.** `changedExtPrefs` looped over
  `registerLinks.length` (4) while indexing `registerExtensions` (length 1) →
  `ArrayIndexOutOfBoundsException` when the ".torrent" option was left unchanged. Bounded
  by the array actually indexed.
- **A malformed line in the download log crashed the Download-Complete window.**
  `DownloadCompleteItem.parseLine` sliced with an unchecked `indexOf("|")` result; a
  truncated `ed2k://` line (`indexOf` → -1) threw `StringIndexOutOfBoundsException`. The
  separators are now bounds-checked.
- **Chunk-image cache grew without bound.** The downloads tree cached a `ChunkImageData`
  per row in the label provider but the viewer pruned a different, never-populated field,
  so removed/finished downloads leaked their chunk buffers for the whole session. The
  prune now targets the real cache.
- **ETA-column sort was unstable** with two or more empty-ETA rows (`compare` violated
  antisymmetry — the case-8 fix pattern was missing here); empty ETAs now compare equal.
- **Robustness guards:** a null option value no longer NPEs the advanced-options page
  (`isBoolean(null)`); the network-stats label provider no longer NPEs on dispose before
  first render; the tray tooltip/restore paths null-check `trayItem` (consistent with the
  tray-less-platform fallback). Removed a stray decompiled `drawText("is the time", …)`
  from the download name column and a dead misspelled `useGraident` preference default;
  the chunk detail canvas now repaints on resize.

## [0.9.4-73] — 2026-07-18

### Fixed

- **Dialog buttons and the Preferences window stayed English.** Sancho's own dialogs
  labelled their buttons from JFace's English `IDialogConstants` (OK/Cancel/Yes/No), and
  the JFace `PreferenceDialog` supplied its own English title and OK/Cancel/Apply/Restore-
  Defaults labels — none of which follow Sancho's locale. All 17 dialog buttons now pull
  from `SResources` (`b.ok`/`b.cancel`/`b.yes`/`b.no`), and a `SanchoPreferenceDialog`
  subclass plus a `CPreferencePage` hook relabel the Preferences window's title and its
  OK/Cancel/Apply/Restore-Defaults buttons from `SResources` too. A handful of hardcoded
  status/error strings (IRC connect/disconnect titles, the web-browser-launch failure,
  the version-check-unavailable line, the link-ripper "Found links" label) were routed
  through `SResources` as well. The new keys are translated across all 14 bundled
  locales, and `es_ES` was completed to 100% of the current key set.
- **UI translations never loaded — the app was always English.** The 14 bundled
  translations (`sancho_<locale>.properties`) lived only in `appimage/usr/bin/distrib/`,
  which nothing ships: the Maven build bundled only the English base, and `SResources`
  looked for a translation solely in the user's home dir (`~/.sancho/`), where no build
  or installer step ever placed one. The translations now ship on the classpath inside
  the jar, and `SResources` resolves the chosen locale from there (with the English base
  as the per-key fallback and a `~/.sancho/sancho_<locale>.properties` still able to
  override). Language is driven strictly by the `locale` preference — an unset/unknown
  locale stays on the English base rather than following the OS locale. The language
  picker in Preferences → General now lists the locales bundled in the jar (plus any
  home-dir override) instead of scanning only the home dir, so it is no longer empty. The
  `es_ES` (Spanish) translation was completed to 100% of the current keys. The stale
  duplicates under `appimage/usr/bin/distrib/` were removed.
- **Windows Registry preference page tried to run `regedit.exe` off Windows.** In debug
  builds the page also shows on Linux/macOS (for UI preview), where its "Update Registry"
  button shelled `regedit.exe` — a Windows binary. The `updateRegistry` shell-out is now
  win32-guarded (off Windows it shows a "only supported on Windows" message instead), so
  the page stays previewable in debug but only touches the registry on Windows (unchanged
  for real Windows users).
- **Web browser: the address bar could show the wrong tab's URL.**
  `WebBrowserTab.inputCombo` was a single field pointing at the last-created tab, so
  with multiple browser tabs the URL was written to (and read from) that tab's combo
  instead of the selected one. Each combo is now bound to its `CTabItem` and every
  read/write resolves the right tab's combo.
- **Web browser: dropped non-ASCII URLs were mangled.**
  `UniformResourceLocator.nativeToJava` decoded the dropped bytes with the JVM default
  charset (UTF-8 since JDK 18). It now decodes the Windows shell `UniformResourceLocator`
  format as `windows-1252` and the Gecko `text/x-moz-url-data` format as UTF-16LE (the
  latter was also being truncated to one character by a scan-to-first-NUL).

### Removed

- **Web browser: dead "grab page as .torrent" Ctrl+click path.** `ctrlDown()` was
  hard-wired to `false` and `setupCtrlKey()` was an empty method with no callers, so the
  Ctrl branch never ran; SWT doesn't reliably deliver key events over a native browser
  control, so the feature can't be resurrected as designed. Removed the dead methods and
  the unreachable branch.

## [0.9.4-72] — 2026-07-18

### Fixed

- **Client-stats network list could be misparsed (proto ≥ 18).**
  `ClientStats18.readNetworks` read the per-network "connected servers" count only
  when the network id was already registered, but that `int32` is always on the wire —
  so an unknown id (common during startup/reconnect, before the matching
  `Network_info` arrives) left the count unread and every remaining entry in that
  stats tick was parsed one field out of alignment. Both fields are now read
  unconditionally. Self-healed on the next tick before, but showed wrong per-network
  server counts meanwhile.
- **Preview `Range` header could crash with an off-by-one.** `File.getContentRange` /
  `SharedFile.getContentRange` guarded the subfile index with `<= length` then indexed
  `[index]`, throwing `ArrayIndexOutOfBoundsException` when the index equalled the
  subfile count. Changed to `< length`.
- **System tray crashed startup on tray-less Linux (GNOME/Wayland).**
  `Display.getSystemTray()` returns `null` on platforms `hasTray()` still green-lights,
  and `new TrayItem(null, 0)` throws `ERROR_NULL_ARGUMENT` — the old `trayItem == null`
  guard was dead code (a constructor never returns null), so the app died with no
  window. It now checks the actual tray and falls back to plain window minimize.
  (Windows always has a tray, so it was never hit there.)
- **Tray context menu leaked a native `Menu` on every right-click.** `MinimizerTray`
  called `MenuManager.createContextMenu` per `MenuDetect`, minting a fresh menu each
  time; it's now built once and reused (the listener still rebuilds the items on show).
  The tray icon is also disposed on shutdown.
- **File preview crashed on Linux/macOS.** `File.repSep` normalised path separators via
  `SwissArmy.replaceAll`, which compiles its "from" argument as a regex — a lone `"\\"`
  threw `PatternSyntaxException` and then NPE'd on `/`-separator platforms. Switched to
  literal `String.replace`.
- **Keyboard shortcuts now use the platform modifier (macOS ⌘).** Ctrl+A/Ctrl+F/Ctrl+T
  and the tab/link accelerators hardcoded the Ctrl bit; they use `SWT.MOD1` now
  (unchanged on Windows/Linux, Command on macOS).
- **`MessageEncoder.toBytes(Long)`** still used the signed `% / /= 256` division that was
  already fixed for `Short`/`Integer`; a uint64 with bit 63 set serialised only its low
  byte. Switched to bit-shift. (Latent — no current message sends a `Long`.)
- **Browser tab title could throw and stop updating.** The `TitleListener`
  dereferenced the `CTabItem` before its own null check; the Edge/WebView2 backend can
  fire a title event before the tab data is set, causing an NPE (and the title/label
  froze). It now null-checks first.
- **Dragging a link/text that offered only "copy" did nothing.** Three drop targets
  (browser URL combo, the `createLinkDropTarget` helper, the link-ripper field) forced
  `DROP_LINK`, which SWT rejects when the source only advertises `DROP_COPY`, so the
  drop was silently discarded. They now honour the offered operations.
- **Keypad Enter in the browser address bar** was compared against `character` (always
  false) instead of `keyCode`; corrected (was harmless — the normal Enter clause
  already covered it).
- **Cancelling a preview transfer froze the GUI up to 4 s.** `TransferDialog.close()`
  busy-waited on the UI thread for the download thread to acknowledge the cancel; it
  now just signals cancel and closes (the download thread stops on its next chunk and
  only touches widgets through disposed-guarded callbacks).
- **Adding a local `.torrent` froze the GUI ~1 s per file.** `SwissArmy.sendLocalTorrent`
  slept a second on the UI thread after the send was already flushed; removed.
- **A server added on a high port (32768–65535) was sent the wrong port.**
  `MessageEncoder.toBytes(Short)` used signed `/ 256` division, which mangled the high
  byte for ports that narrow to a negative `short`; it now extracts the bytes bitwise.
- **"Edit MP3 tags" and the shared-file detail dialog didn't respond to Enter** (no
  default button); OK is now the default in both.
- **The GUI froze for up to 3 s on an incoming friend message.** `FriendsTab`
  resolved the sender with a retry loop that `Thread.sleep`s up to 3× — and it ran
  inside the UI-thread runnable, freezing the whole GUI when the message came from a
  not-yet-collected client. The resolution (with its sleep) now runs on the core
  thread and only the UI append is marshalled.
- **"Add Friend" dialog didn't submit on Enter** (its hand-rolled button bar set no
  default button); OK is now the default.
- **Closing an IRC channel during traffic could throw "Widget is disposed".** The
  coloured-message runnable (`IRCConsole`) guarded the append but not the styling
  that followed; it now returns early if the console is disposed.
- **IRC voice/devoice was broken.** `CUser.voice()` compared for `@` twice (so a
  user could be voiced twice → `++nick`), and `deVoice()` used `>= 1` where the
  voiced prefix `+` is at index 0, so `-v` never removed the voice. Both corrected.
- **"Core Verbosity" dialog discarded changes on Enter.** Cancel was the default
  button (same bug as the IRC Connect dialog), so pressing Enter cancelled instead of
  applying the ticked verbosity keywords. OK is now the default.
- **The "Update stats tables delay" preference did nothing.** Its editor wrote to a
  dead key (`statsUpdateDelay`) while the core reads `statsDelay`, so the setting
  never took effect (and showed 0 instead of the 600 s default). The editor now uses
  the correct key.
- **Splash progress guarded against an out-of-range index** (`on[]` is shorter than
  `boxes[]`), avoiding a possible `ArrayIndexOutOfBounds`.
- **Base64 broke on inputs over 127 bytes.** `Base64.encode`/`decode` used `byte`
  loop counters and a `byte` output index that overflowed past 127, crashing (array
  index out of bounds) on larger data — e.g. HTTP Basic-auth credentials or a long
  preference key. Now use `int`.
- **Statistics graph-history window hung the UI.** `GraphHistory` drew the vertical
  grid with a `byte` loop counter that overflowed past 127 (120 + 20 → −116), so the
  loop never ended once the window was ≥128 px wide — an infinite loop in the paint
  handler that froze Sancho. Counter is now an `int`.
- **First paint of a statistics graph could throw.** `GraphCanvas.paintControl`
  assumed `controlResized` always ran before the first paint (only that set
  `needNewBuffer`); on modern SWT it may not, leaving `imageBuffer` null and
  `new GC(null)` throwing. It now also builds the buffer when it's null.
- **Downloads/Transfers tree could show stale rows after sorting/filtering** — the
  same virtual-viewer gap fixed for tables in 0.9.4-71, found by auditing the
  sibling `CustomTreeViewer`. Its `myClear` relied on SWT lazy `SetData` re-firing
  (unreliable on modern SWT/JFace), so top-level rows could keep pre-sort content.
  It now explicitly renders the visible top-level rows from the freshly-sorted
  content provider, mirroring the table fix.

## [0.9.4-71] — 2026-07-18

### Added

- **IRC server field in the "Connect to IRC?" dialog.** You can now set the server
  (pref `ircServer`) there alongside the nickname and channel, instead of only in
  Preferences.

### Fixed

- **Tables showed stale/duplicated rows and some rows ignored sorting.** The custom
  virtual-table viewer never rendered rows that SWT asked for lazily — its
  `ILazyContentProvider.updateElement(int)` was empty and a never-rendered row had no
  item mapping, so the positional-diff refresh could never repaint it. Rows (often
  the top ones) kept stale content and "stuck" when sorting/filtering; the same
  element could appear in two rows. The Servers "Connected" view was the most
  visible case (it showed wrong servers). Fixed by implementing the lazy
  `updateElement(int)`, explicitly rendering the visible rows from the freshly
  sorted content in `myClear`, and restoring the stale-item disassociation guard in
  `replace` (which the sibling `CustomTreeViewer` still had). Affects every virtual
  table (transfers, servers, uploads, search results, …). Diagnosed with runtime
  logging against a live core.
- **IRC rejected nicknames with accents/ñ** ("432 Erroneous Nickname"). The nickname
  is now sanitized before connecting — accents are decomposed (ñ→n, á→a) and only
  IRC-legal characters are kept — so a configured nick like `pruebañ…` connects as
  `prueban…` instead of failing.
- **"Connect to IRC?" dialog cancelled on Enter.** Cancel was the default button, so
  pressing Enter after editing a field cancelled instead of accepting. OK is now the
  default button, and the edited nick/channel are only saved on OK (Cancel discards
  them).

## [0.9.4-70] — 2026-07-18

### Fixed

- **Core would not start from a path with spaces** (e.g. `C:\Program Files\…`).
  `ExecConsole` used the single-string `Runtime.exec`, which splits on whitespace;
  it now uses the `String[]` form (and tolerates a null parent dir).
- **External links were dead on modern Linux.** The GTK path spawned
  `mozilla`/`konqueror`/`netscape` (none of which exist today). It now opens links
  via SWT's `Program.launch` (xdg-open/gio), falling back to `xdg-open` and then the
  legacy chain, while still honouring an explicitly configured browser.
- **Sorting could crash with "Comparison method violates its general contract".**
  Three comparators were not antisymmetric for equal elements — `Addr` (two
  firewalled peers), client State (two downloading clients), and the downloads tree
  Rate/State column (files sharing a state). All now return a consistent order, so
  sorting those columns no longer throws on TimSort.
- **Integers with the high bit set were corrupted on the wire.**
  `MessageEncoder` masked the top byte with `0x7FFFFFFF`, dropping bit 31; large
  ids / IP-as-int values sent to the core are now encoded correctly.
- **A malformed chunk-age token from the core broke the read loop.**
  `File.readChunkAges` now guards `Integer.parseInt` (like its sibling `readAge`)
  and defaults to 0 instead of throwing out of the socket message stream.
- **Size filters in "TB" evaluated to 0 bytes.** `SwissArmy.stringSizeToLong` used
  an `int` multiplier, so 2^40 overflowed to 0; it now uses a `long` (and `double`
  arithmetic for precision).
- **Core strings decoded with the JVM default charset** rendered differently across
  JDK 17 vs 18+ (mojibake on non-ASCII filenames/nicknames). `MessageBuffer` now
  decodes them as explicit UTF-8.
- **GDI handle leak browsing search results.** The result tooltip allocated a new
  `Region` on every hover without disposing the previous one; it is now disposed on
  each reposition and on teardown.
- **Native bitmap leak on every screenshot.** Tools → Screenshot never disposed the
  window-sized `Image` (on save or cancel); it is now disposed in a `finally`.
- **False "new version" popup from the dead update host.** The version check now
  validates that the fetched string looks like a version before showing the
  "latest version" text / popup, avoiding a bogus prompt (and a null-line NPE).
- **Minor robustness/leak cleanups.** `Console` now disposes its hand `Cursor`
  (leaked one handle per console); `GSorter.compareInts` uses `Integer.compare`
  (no subtraction overflow) and the string tie-break honours the working sort
  direction; `MessageBuffer.getString` bounds-checks the length field before
  decoding (a malformed length no longer throws out of the read loop); and the
  debug `hexDump`/`getLastMessage` no longer drop the last byte or wrap the offset
  label.
- **Core reader thread no longer blocks on the UI thread.** The `MainWindow`,
  `FriendsTab` and `GTreeContentProvider` observer callbacks used `Display.syncExec`
  from the socket reader thread (a potential deadlock); they now use `asyncExec`
  like the other content providers.
- **Removed the dead Windows 95/98/ME detection.** `VersionInfo.isWin95` /
  `isOldWindows` / `oldWindows` never matched a modern `os.version`, so the legacy
  small-icon and emulated-spinner branches were unreachable; dropped them (`BSpinner`
  now always uses the native SWT `Spinner`).

### Changed

- **Regexes now use `java.util.regex` directly.** The thin `sancho.utility.regex`
  adapter (`RE`/`REMatch`/`REException`) kept when `gnu-regexp` was dropped is gone;
  its 13 call sites were rewritten to `Pattern`/`Matcher`/`PatternSyntaxException`
  (a 1:1, behaviour-preserving mapping — exactly-one-match and null-input semantics
  kept). Verified the link/bookmark/env-var parsing conversions and a full build.
- **Table sort tolerance no longer needs a global JVM flag.** `GSorter` now sorts
  with its own stable merge sort, which tolerates the live model data being mutated
  by the core thread mid-sort (the reason a plain `Arrays.sort`/TimSort threw
  "Comparison method violates its general contract"). The
  `-Djava.util.Arrays.useLegacyMergeSort=true` flag was therefore removed from the
  launcher, `build-app.ps1` and the VS Code launch config. Validated the merge sort
  against `Arrays.sort` (order + stability) and confirmed it tolerates an
  inconsistent comparator without throwing.
- **Dropped the deprecated-for-removal boxing constructors.** Replaced all 77
  `new Integer(…)` / `new Short(…)` / `new Byte(…)` calls (inherited from the
  decompiled source) with the `valueOf(…)` factory methods, which are the
  non-deprecated, allocation-free form. No behavioural change — these values are
  used as core message payloads and `HashMap` keys, both compared by `equals`.

## [0.9.4-69] — 2026-07-18

### Fixed

- **Navigation toolbar invisible at startup.** The main window laid out only the
  inner CoolBar composite, so the outer `GridLayout` gave the toolbar row no height
  until the first manual resize (the button bar under the menu was intermittently
  missing on launch). It now forces a full `shell.layout(true, true)` once the
  window is open at its restored size.
- **Displayed version stuck at `0.9.4-59`.** `VersionInfo` had the number baked in
  from the decompiled source; it now reads the real build version, filtered in from
  `${project.version}` via a `version.properties` resource (falls back to
  `0.9.4-dev` when run from unbuilt sources).

### Changed

- **Embedded web browser now uses Edge on Windows.** With the old Mozilla/XULRunner
  backend gone, the browser defaulted to the legacy Internet Explorer engine
  (`SWT.NONE`) on Windows. It now creates the modern Edge/Chromium (WebView2)
  browser by default, falling back to the platform default if WebView2 is
  unavailable. The obsolete **"Force mozilla"** preference and its wiring were
  removed.

## [0.9.4-68] — 2026-07-18

### Changed

- **Cleaner build output.** The uber-jar no longer emits maven-shade
  "overlapping resource" warnings — the duplicate Eclipse/OSGi build metadata
  (`.options`, `.api_description`, `about.html`, `about_files/**`,
  `plugin.properties`) and the per-jar `MANIFEST.MF` are excluded, and the
  manifest is regenerated with the `Main-Class`. The vendored JFace in
  `local-repo/` now ships `.sha1`/`.md5` checksums (and `unsign-libs.ps1`
  writes them) so Maven stops warning about missing checksums. Only the upstream
  SWT `${osgi.platform}` POM warning (from Eclipse's own artifact) remains.

### Fixed

- **Release runs are serialized** with a `concurrency` group, so moving a tag to
  re-release cancels the in-flight run instead of leaving two runs deleting,
  recreating and uploading to the same GitHub Release at once.

### Docs

- README: dropped the stale **GNU RegExp** dependency mention (it was removed in
  0.9.4-64).

## [0.9.4-67] — 2026-07-18

### Added

- **Windows `.msi` installer.** Releases now ship `sancho-<ver>-win64.msi` (WiX 3
  via jpackage) next to the portable zip: it installs to Program Files with
  Start-menu / desktop shortcuts and a stable upgrade code (new versions replace
  old ones). The setup dialog has an opt-out checkbox to register the `.torrent`
  file type and the `ed2k` / `magnet` / `sig2dat` URL protocols under
  `HKLM\Software\Classes` (command `"…\sancho.exe" "-l" "%1"`, matching the app's
  own Windows-registry page). Silent installs control it with the public
  `REGISTERASSOC` property (`msiexec /i … /qn REGISTERASSOC=0`).

## [0.9.4-66] — 2026-07-18

### Fixed

- **macOS external links**: `WebLauncher` keyed the native `/usr/bin/open` on the
  removed `carbon` SWT platform, so modern macOS (`cocoa`) fell through to the
  generic path. It now handles `cocoa` too.

### Changed

- Platform-code audit: removed dead checks for long-gone SWT platforms
  (`motif` in the tray icon; `carbon` for the sort-indicator default) and skip the
  extra table mouse listener on `cocoa` as well (matching the old `carbon` intent).

### Build & tooling

- Added **Dependabot** (`.github/dependabot.yml`): weekly updates for GitHub
  Actions and Maven dependencies/plugins, ignoring the compatibility-pinned ones
  (Eclipse SWT — coupled to the vendored unsigned JFace — and Trove major).

## [0.9.4-65] — 2026-07-18

### Build & tooling

- CI: the Release workflow no longer uses `actions/upload-artifact` /
  `download-artifact` (which still forced the deprecated Node 20). A
  `prepare-release` job creates the Release, then each platform job uploads its
  packages straight into it with `gh release upload`. No more Node 20 warnings.

## [0.9.4-64] — 2026-07-18

### Changed

- Dropped the abandoned **`gnu-regexp:1.1.4`** (~2001) dependency. Regexes now run
  on the JDK's `java.util.regex`, behind a thin `sancho.utility.regex` adapter
  (`RE` / `REMatch` / `REException`) so the ~24 call sites only needed their
  imports changed. All patterns — including the `ed2k` / `magnet` / `.torrent`
  link parsing — were verified to compile and match under `java.util.regex`.

### Build & tooling

- CI: bump `actions/upload-artifact` and `actions/download-artifact` to v5
  (Node 24) to clear the Node 20 deprecation warning in the Release workflow.

## [0.9.4-63] — 2026-07-18

### Added

- **Self-contained runnable uber-jar.** `mvn package` also produces
  `sancho-<version>-all.jar` (maven-shade-plugin, jar signatures and duplicate
  `module-info` stripped) that bundles every dependency, so it runs with just
  `java -jar`. Releases now ship a per-platform uber-jar
  (`sancho-<ver>-<platform>.jar`) alongside the native packages, replacing the
  old classpath-only thin jar.

### Build & tooling

- CI: the **Build** check is now a single lightweight Linux compile (the full
  multi-OS packaging runs in **Release**) and skips `Release …` commits, so a
  release push no longer runs two overlapping workflows at once.

## [0.9.4-62] — 2026-07-17

### Added

- **Cross-platform build (Linux / macOS / Windows).** The pom now auto-selects the
  stock SWT fragment for the build machine via OS/arch profiles
  (`win32`, `gtk.linux.x86_64/aarch64`, `cocoa.macosx.x86_64/aarch64`); override
  with `-Dswt.artifactId=…`. The CI **Build** workflow runs on a
  Linux/Windows/macOS matrix.
- **Cross-platform release artifacts.** The release workflow is now a
  Windows/Linux/macOS matrix that publishes, in one Release: the Windows portable
  `.zip` + jar, Linux `.deb` + `.rpm`, and a macOS `.dmg`. `build-exe.ps1` became
  the cross-platform `tools/build-app.ps1 -Type <app-image|deb|rpm|dmg>`.

### Changed

- Only **JFace** is now signature-stripped (it is platform-independent); SWT is
  used stock/signed per platform, decoupled from the unsigned-JFace artifact.
  `tools/unsign-libs.ps1` and `local-repo/` updated accordingly.

## [0.9.4-61] — 2026-07-17

### Changed

- Replaced the abandoned **`com.jcraft:jsch:0.1.55`** with the maintained fork
  **`com.github.mwiede:jsch:0.2.23`** (same `com.jcraft.jsch` package, so a
  drop-in), which carries security fixes and modern algorithms.

### Build & tooling

- Added a **Build** workflow ([`.github/workflows/build.yml`](.github/workflows/build.yml))
  that compiles and packages on every push and pull request to `main`, so
  regressions surface before a release tag is cut. Added build and release
  badges to the README.

## [0.9.4-60] — 2026-07-17

First versioned release of the modernized build. `sancho-src/src` is the
**0.9.4-59** source recovered by decompiling the last published binary (the
authentic source was lost), ported to build and run on a current JDK, plus bug
fixes found in review.

### Build & tooling

- **Maven build** (`pom.xml`) targeting **SWT 3.124 / JFace 3.31 on JDK 17+**;
  produces `sancho-0.9.4-60.jar`.
- **VS Code** config ([`.vscode/`](.vscode)) with a ready "Sancho (GUI)" run
  configuration (F5) including the required VM args.
- **Windows portable executable** via `jpackage`
  (`tools/build-exe.ps1`, later renamed): `sancho.exe` with a bundled Java
  runtime. The launcher is named/started so the app's built-in
  *Preferences → Windows registry* page wires `.torrent` / `ed2k:` double-click to
  the core.
- **GitHub Actions release** ([`.github/workflows/release.yml`](.github/workflows/release.yml)):
  tag a commit → build the jar + exe → publish a GitHub Release.
- Signature-stripped SWT/JFace in a project-local Maven repo
  ([`local-repo/`](local-repo)) so Sancho's vendored `org.eclipse.jface.viewers`
  classes load into the (otherwise signed) package; regenerate with
  [`tools/unsign-libs.ps1`](tools/unsign-libs.ps1).

### Source recovery & port (from 0.9.4-59)

- Decompiled with **Vineflower** (flat classes, synthetics kept, generics off) so
  the output recompiles.
- Ported the 2008-era code to modern SWT/JFace: stubbed the GCJ-only `Prov`
  bootstrap; used reflection for `MenuManager` / `FieldEditorPreferencePage`
  private members; delegated the custom viewers' `preservingSelection` to the
  modern base; UTF-8 sources; added casts where raw collections lost their element
  types; 32→64-bit COM handles.

### Fixed

- **Win32 web browser tab** was broken on 64-bit SWT — its `COMObject` callbacks
  were declared `int method(int[])` and no longer override modern SWT's
  `long method(long[])`. The web tab now uses the standard `Browser` widget, which
  supports win32 natively. Removed the dead `WebBrowserTab_win32` /
  `LinkEntryItem_win32` code.
- **Browser engine**: replaced the removed `SWT.MOZILLA` style with **`SWT.EDGE`**
  (Chromium/WebView2) on Windows.
- **Table sorting crash**: the sorters compare live model data that the core
  mutates during a sort, so modern Java's TimSort throws *"Comparison method
  violates its general contract"*. Requested the legacy merge sort in `main()` so a
  plain `java -jar` survives too (not only the exe / VS Code launch config).
- **Preference icons**: restored the preference-tree node icons (modern JFace
  dropped the `PreferenceNode(id, page, imageDescriptor)` constructor) via a small
  `ImagePreferenceNode`.

### Known limitations

- This is **decompiled code**, not the authentic 0.9.4-59 source (lost): no
  original comments or local-variable names.
- The GCJ-only `Prov` provider bootstrap is a no-op stub (irrelevant on a stock
  JVM).
- The SWT Mozilla/XULRunner backend is gone; the legacy `forceMozilla` preference
  now maps to Edge on Windows.
- Cell editing and preference icons are implemented per modern JFace behavior but
  were only verified to build and launch, not click-tested in a live session.
