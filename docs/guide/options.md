# All the options of Sancho

Every option of *Tools → Preferences*, page by page, with its value when Sancho is new. For the pages below *Core*, see
[Options of the core](core-options.md).

- The options with `*` are applied when you open Sancho again. The others, as soon as you save.
- They are saved on this computer, in `sancho.pref` ([where it is](install.md#where-the-settings-are)). Each person who
  uses Sancho has their own. Sancho [makes copies of them](preferences.md#copies-of-the-settings).
- *Restore defaults* goes back to the values of these tables.

| Page | Tabs |
|---|---|
| [Sancho](#sancho-general) | [General](#sancho-general) · [Downloads](#sancho-downloads) · [Search](#sancho-search) · [Console](#sancho-console) · [Statistics](#sancho-statistics) · [Servers](#sancho-servers) · [Rooms](#sancho-rooms) · [Browser](#sancho-browser) |
| [Appearance](#appearance-general) | [General](#appearance-general) · [Downloads](#appearance-downloads) · [Search](#appearance-search) · [Console](#appearance-console) · [Graphs](#appearance-graphs) · [Servers](#appearance-servers) · [Clients](#appearance-clients) · [Chunks](#appearance-chunks) |
| [Copies](#copies-schedule) | [Schedule](#copies-schedule) · [Saved copies](#copies-saved-copies) |
| [https certificates](#https-certificates) | |
| [Windows registry](#windows-registry) | |

## Sancho: General

![The General tab of Sancho](../img/options-general.png)

### Core on this computer

For a core that Sancho starts by itself. Leave *Program* empty if the core runs on its own or on another computer.

| Option | Default | What it does |
|---|---|---|
| *Program* | empty | The `mlnet` program, with its whole path: `C:\mldonkey\mlnet.exe` or `/home/ana/bin/mlnet`. It can have environment variables, such as `%USERPROFILE%`. It runs in its own folder |
| *Kill it after* | 60 seconds | When you exit, Sancho asks the core to close. If it has not finished after this time, Sancho ends it |
| *Close the core when you exit Sancho* | on | Off: the core goes on downloading after you close Sancho |

Sancho does not start it if another program already uses the port of the default connection. That is usually a core that is
already running, and Sancho connects to it.

### Connection

| Option | Default | What it does |
|---|---|---|
| *Wait for the core* | 20 seconds | How long to wait for an answer before saying that the core was not found. Raise it with a slow connection |
| *Try again every* | 30 seconds | How often to reconnect, if the next option is on |
| *Reconnect if the connection is lost* | off | Only after Sancho has been connected. If the access is locked, it waits until the end of the lock |
| *Choose the connection at the start* | off | Opens the host manager every time. Useful with several cores |
| *Send the links to the last connection used, not to the default one* `*` | off | For the links that you open from another program, such as the web browser |
| *Also close a core that Sancho did not start* | off | When you exit. *File → Exit* is then called *Exit and kill core* |

> Do not turn on the last one if other people use the core: you would close it for everyone.

### Window

| Option | Default | What it does |
|---|---|---|
| *Use the system tray* | on | An icon of Sancho next to the clock, on Windows and Linux. See [The icon of the tray](views.md#the-icon-of-the-tray) |
| *One click on the tray icon shows or hides the window* | on | Off: it needs a double click |
| *Hide in the tray when it is closed* | off | The **X** of the window hides it, and Sancho goes on. To exit, use *File → Exit* |
| *Hide in the tray when it is minimized* | off | It does not stay in the task bar |
| *Start hidden in the tray* | off | No window when it opens, only the icon |
| *Show the notices in the notifications of the system when Sancho is not in front* | on | It needs the tray icon. See [When the core refuses something](using.md#when-the-core-refuses-something) |
| *Start minimized* | off | In the task bar |
| *Allow several windows of Sancho at the same time* | off | For two cores, or two users, at once. Off: Sancho warns you if it is already open |

### New versions

| Option | Default | What it does |
|---|---|---|
| *Tell me when there is a new version* `*` | off | When it starts, Sancho asks GitHub for the latest version and writes it in the status bar |
| *Show it in a window* `*` | on | Also opens a window. It needs the option above |

### Language

| Option | Default | What it does |
|---|---|---|
| *Language* `*` | English | The language of Sancho, whatever the one of your system is. See [Language](preferences.md#language) |

To add one that is not in the list, put its file in the `.sancho` folder. The name has the language and the country, as in
`sancho_da_DK.properties`.

## Sancho: Downloads

It has four sections, in the row of buttons below the tabs.

### General

![The options of the downloads](../img/options-downloads-1.png)

**Update.** A longer time between updates uses less processor.

| Option | Default | What it does |
|---|---|---|
| *Tables, every* | 2 seconds | How often the lists of *Transfers* and the other tabs are drawn again |
| *Data of the active files, every* | 300 seconds | How often Sancho asks the core for the details of the downloads in progress. `0`: never |
| *Shares, every* | 5 seconds | How often it asks for the uploads and the shared files |
| *Refresh the shares on their own* | on | Off: the list of *Shares* changes only when you refresh it from the menu of its title |

**Table.**

| Option | Default | What it does |
|---|---|---|
| *Double click on a file* | Expand branch | *Expand branch* shows or hides its clients. *Preview* opens it with the program of the [Preview](#preview) section. *Preview (OS)*, with the program of this computer for that kind of file |
| *Decimals of the percentage* | 0 | With `1`, 47.3 % |
| *Decimals of the speed* | 1 | With `2`, 58.31 |
| *Longest bar* | 200 | Width of the bar of chunks. `0`: no limit. Longer is slower |
| *Show the bar of chunks* | off | Draws which parts of the file you have and which ones the others have. It is also in the menu of the title *Downloads* |
| *Show the percentage in the bar* | off | Writes it on the bar |
| *Keep the table sorted* | off | Sorts the rows again when their data changes. Without it, they are sorted when you click a column. It can flicker |
| *Another color for the files with "fake" in a name or comment* | on | A name or comment of other users with that word is a sign that the file is not what it says |
| *Rename in the table* `*` | off | Edit the name in its own cell |
| *Drag and drop* `*` | on | Drag a download to another program to give it the link, and drop links or `.torrent` files on Sancho. See [Drag and drop](views.md#drag-and-drop) |
| *Receive the sources of the downloads* | on | Off: less traffic and memory with a slow connection, but you do not see the clients of each download |

**When a download finishes.**

| Option | Default | What it does |
|---|---|---|
| *Show a window* | off | With the files that have finished |
| *Write it in the download history* | on | The list of *Tools → Download history* |

### Preview

![The options of the preview](../img/options-downloads-2.png)

To see a video or listen to a song before it is complete. There are three ways:

```mermaid
flowchart TD
    A[Preview] --> B{Is there a program<br/>in Sancho?}
    B -- no --> C["The core opens it<br/>on its own computer"]
    B -- yes --> D{Open it from the<br/>http server of the core?}
    D -- no --> E["The program opens the file<br/>of the temporary folder"]
    D -- yes --> F["The program opens an address<br/>of the core"]
```

| Option | Default | What it does |
|---|---|---|
| *Program* | empty | The player, with its path and without options: `C:\Program Files\VideoLAN\VLC\vlc.exe` or `/usr/bin/vlc`. Empty: the core opens the files with its own program, on its computer |
| *Temporary folder of the core* | empty | The `temp` folder of the core, as this computer sees it: `C:\mldonkey\temp`, or `\\server\mldonkey\temp` if it is on another computer and shared |
| *Folder of the fetched files* | empty | The folder that Sancho suggests when you bring a file from the core to this computer |
| *Open it from the http server of the core* | off | For a core on another computer without a shared folder. The program has to be able to open an address |
| *Other programs for some extensions* | empty | A program for each extension, used instead of *Program*. For example, `mp3` with your music player |

With the http server, the program receives an address like `http://user:password@server:4080/preview_download?q=12`. It has
your user and password of the core, so use it only with programs that you trust. The port is the option `http_port` of the
core. If you use an SSH tunnel, turn on *Also send the http preview through the tunnel* in the host manager.

The shared files are always opened from the http server.

### File explorer

![The options of the file explorer](../img/options-downloads-3.png)

For the button *Open file explorer* of the downloads.

| Option | Default | What it does |
|---|---|---|
| *Program* `*` | `explorer` on Windows, empty on the others | The one that opens the folder, for example `/usr/bin/nautilus`. Without it, the button does not show |
| *Folder of the downloads* | empty | The folder of the finished downloads, as this computer sees it: `C:\mldonkey\incoming\files` or `\\server\mldonkey\incoming\files` |

### Web services

![The options of the web services](../img/options-downloads-4.png)

Up to five web pages to look up a file. They are in *Web services*, in the menu of the downloads, the results and the shared
files. Each one has a *Name* and an *Address*, and all are empty at first. In the address, Sancho changes these words:

| Word | For |
|---|---|
| `%FILEHASH%` | The hash of the file |
| `%FILESIZE%` | Its size in bytes |
| `%FILEED2K%` | Its ed2k link |

Example: name `Search the web`, address `https://duckduckgo.com/?q=%FILEHASH%`. Use the rows in order: the menu ends at the
first one without a name.

> The page that you open knows which file you ask for.

## Sancho: Search

![The options of the search](../img/options-search.png)

| Option | Default | What it does |
|---|---|---|
| *Download without asking what may be repeated* | off | Off: if the core thinks that you already have the file, Sancho asks before it is downloaded again |
| *Filter pornography* | off | Hides the results with words of that kind. If it is on, the next one is not used |
| *Filter bad language* | off | Hides the results with rude words |
| *Show the details with the pointer over a result* | on | After one second |
| *Show them away from the pointer* | on | Off: the details are next to the pointer, with buttons to download the file and to open the web services |
| *Remember what was searched* | on | The last 25 texts of each field. Also the trackers and comments of *Create torrent*. To delete them, use *Clear combos* in the menu of the title *Search* |

## Sancho: Console

![The options of the console](../img/options-console.png)

| Option | Default | What it does |
|---|---|---|
| *Longest text* | 300 lines | From 25 to 10,000. The oldest lines are deleted |
| *Propose the commands while you write* | on | Shows a [list of commands](using.md#commands-while-you-write) over the line, and the options of the core after `set` |
| *Visible buttons* | 5 | From 0 to 9. They are in the title of the console, with a number |
| *Command 1* to *Command 9* | `cs`, `version`, `??`, `log`, `sysinfo`, and four empty | What each button sends. Hold the pointer over a button to see it |

To send several commands with one button, separate them with `;`, as in `version;sysinfo`. Some useful ones:

| Command | What it does |
|---|---|
| `vd` | Lists the downloads |
| `vd 12` | Everything about the download 12, with the trackers of a torrent |
| `bw_toggle` | Changes between the two limits of speed of the core ([example](examples.md#a-button-to-go-slower)) |
| `reshare` | Looks for new files in the shared folders now |
| `?` | Lists all the commands |

## Sancho: Statistics

![The options of the statistics](../img/options-statistics.png)

| Option | Default | What it does |
|---|---|---|
| *Graphs, every* | 1 second | How often a graph has a new point. With more seconds, it shows a longer time |
| *Tables, every* | 600 seconds | How often Sancho asks for the numbers of each network |

## Sancho: Servers

![The options of the servers](../img/options-servers.png)

| Option | Default | What it does |
|---|---|---|
| *Link of "Add server.met"* | empty | The address that the window *Add server.met* suggests. Sancho saves here the last one that you used |

## Sancho: Rooms

![The options of the rooms](../img/options-rooms.png)

| Option | Default | What it does |
|---|---|---|
| *Close the closed rooms on their own* | on | When the core closes a room, its tab is closed too |
| *Open the active rooms on their own* | off | When somebody writes in a room that you have not opened, opens its tab. Not recommended: there can be many |

## Sancho: Browser

For the *WebBrowser* tab. On Linux there is a third section with the *Web browser*: the program that opens the web pages
outside Sancho, such as `/usr/bin/firefox`. Empty: the one of the system.

### Favorites

![The options of the favorites](../img/options-browser-1.png)

| Option | Default | What it does |
|---|---|---|
| *bookmarks.html file* | empty | The favorites that Firefox, Chrome or another browser exports. They are in the menu of the title of the tab |
| *.adr file* | empty | The favorites of the old versions of Opera |
| *Longest menu item* | 50 letters | Longer names are cut |

### Buttons

![The options of the buttons of the browser](../img/options-browser-2.png)

| Option | Default | What it does |
|---|---|---|
| *Visible buttons* | 4 | From 0 to 9, with a number |
| *Address 1* to *Address 9* | empty | The page that each button opens. Without an address there is no button |

Write the pages that you use, as in the picture.

## Appearance: General

![The General tab of the appearance](../img/options-appearance-general.png)

**Tables.**

| Option | Default | What it does |
|---|---|---|
| *Show the lines of the table* | on | Between the rows and the columns |
| *Use colors in the rows* | on | The ones of the other tabs of this page. Off: all in black |
| *Alternate the color of the rows* | off | One row yes and another no, with the color *Alternate row* |
| *Mark the column that sorts the table* | on | Draws an arrow, and paints the column |
| *Keep the selected row in view when the table changes* | off | The table moves to follow it |
| *Background*, *Alternate row* | the ones of the system | The colors of the rows |

**Fonts:** *Tables* and *Headers*. They use the font of the system until you change them.

**Sizes and numbers.**

| Option | Default | What it does |
|---|---|---|
| *Use readable units* | on | `2.27 GB`. Off: `2,435,973,837` |
| *Do not go above megabytes* | off | `2320.0 MB` instead of `2.27 GB` |
| *Write the priority and availability in words too* | on | The word goes before the number, as in `very high(90)`. Off: only the number, `90` |
| *Decimals* | -1 | The ones of the sizes. `-1`: two for the gigabytes, and one for the smaller units |

**Window.**

| Option | Default | What it does |
|---|---|---|
| *Show the start picture* | on | The one with the logo, while Sancho opens |
| *Flat buttons* `*` | off | Changes the border of the panels for a flat one |
| *Gradient in the headers* `*` | on | Off: the titles of the panels have one color |
| *Longest menu* | 10 items | How many names *Commit as* and *Rename* have in their menu |

**Drop box**, the [small window with the speeds](views.md#the-drop-box): the colors *Background* and *Text*, the *Font*, and
the *Width*, 15 letters by default.

## Appearance: Downloads

![The colors of the downloads](../img/options-appearance-downloads-1.png)

Each download has the color of its state. If it has more than one, the first of this list is used:

| Order | Color | When |
|---|---|---|
| 1 | *With "fake" in a name* | The option of [the downloads](#general) is on, and a name or a comment has that word |
| 2 | *Queued* | It waits for its turn |
| 3 | *Paused* | You have paused it |
| 4 | *Downloaded* | It is complete, and not saved in its folder yet |
| 5 | *Faster than 20 KB/s*, *Faster than 10 KB/s*, *Faster than 0 KB/s* | It is downloading at that speed |
| 6 | *Available*, *Not available* | It is not downloading. Somebody has the parts that you need, or nobody has them |

![The fonts of the downloads](../img/options-appearance-downloads-2.png)

*Fonts* does the same with the letters of *Paused*, *Queued*, *Downloaded* and the three speeds. For example, bold for the
fastest ones.

## Appearance: Search

![The colors of the search](../img/options-appearance-search.png)

| Option | What it does |
|---|---|
| *Result* | The color of a normal result |
| *Already downloaded* | A file that you already have |
| *With "fake" in the name* | A name that has that word |
| *Formats, separated by ;* | The ones of *Format*, in the advanced search. By default `exe;bin;img;gif;jpg;mkv;mp4` |

## Appearance: Console

![The colors of the console](../img/options-appearance-console.png)

| Option | What it is for |
|---|---|
| *Background*, *Text* | The console |
| *Background of the input line*, *Text of the input line* | The line where you type |
| *Highlight* | What `Ctrl+F` finds |
| *Warnings* | The warnings of the core, such as a full disk. Yellow |
| *Errors and refused requests* | What the core has not done. Orange |
| *Console* | The font. All its letters should have the same width, or the tables of the core do not line up |
| *Underline the addresses* | Off by default. Click an underlined address to open it in the web browser |

## Appearance: Graphs

![The colors of the graphs](../img/options-appearance-graphs.png)

| Option | What it is for |
|---|---|
| *Background*, *Grid*, *Text* | The graph |
| *Enabled network* | The rows of the table of networks |
| *Uploads 1*, *Uploads 2* | The graph of uploads goes from one color to the other |
| *Downloads 1*, *Downloads 2* | The same, for the downloads |
| *Background of the label*, *Text of the label*, *Line of the label* | The box with the speed of now |

## Appearance: Servers

![The colors of the servers](../img/options-appearance-servers.png)

*Connected*, *Connecting*, *Disconnected* and *Blocked address*: one that the list of blocked addresses of the core has.

## Appearance: Clients

![The colors of the clients](../img/options-appearance-clients.png)

*Connected*, *Disconnected* and *With files*: a client whose list of files you have received.

## Appearance: Chunks

![The colors of the chunks](../img/options-appearance-chunks.png)

A file is downloaded in parts, the *chunks*. These are the colors of their bar:

| Group | Colors |
|---|---|
| *File*, what you have | *Chunk started*, *Chunk complete*, *Chunk verified* (its data has been checked), *Nobody has it*, *Available (darker with fewer clients)* |
| *Client*, what one client has | *Chunk complete* (you have it), *Does not have the chunk*, *Has the chunk*, *Unknown* |
| *Progress bar*, the line above | *Start*, *End*, *Text* |

## Copies: Schedule

![The schedule of the copies](../img/options-copies-schedule.png)

When Sancho makes a copy of its settings, which ones it keeps and where. How they work is in
[Copies of the settings](preferences.md#copies-of-the-settings). The gray box at the top has the last scheduled copy, when the
next one is, and how many there are.

### When they are made

| Option | Default | What it does |
|---|---|---|
| *When Sancho opens* | off | Makes a copy each time that the window opens |
| *When Sancho closes* | on | Makes a copy when you exit, with everything that you changed |
| *Every* | on, 4 hours | Makes one while Sancho is open. It can be in hours, days or weeks. If it was time for one while Sancho was closed, it is made when you open it |

If nothing has changed since the last one, the copy is not made again.

### Which ones are kept

| Option | Default | What it keeps |
|---|---|---|
| *last copies* | 7 | The most recent ones. At least 1 |
| *days, the last one of each* | 7 | The last copy of each one of the last days with copies |
| *weeks, the last one of each* | 4 | The same, for each week. They start on Monday |
| *months, the last one of each* | 4 | The same, for each month |

A copy is kept if one of the rules wants it, and the others are deleted when the next one is made. With `0`, a rule is not used. Below
the numbers it says how many copies there can be at most.

### Where they are saved

| Option | Default | What it does |
|---|---|---|
| *Folder* | empty | Another folder for the scheduled copies and the ones that you make, for example `E:\Copies\Sancho` or `\\server\copies\ana`. Empty: the `backup` folder, beside `sancho.pref` |

Use a different folder on each computer: the rules delete the old copies of the folder, whichever computer made them.

## Copies: Saved copies

![The saved copies](../img/options-copies-saved.png)

The line of time has each type of copy in its own row. A circle with a number is several copies that are close. Click a mark to select
its copy in the table. *Week*, *Month* and *All* change how much time it shows.

| Button | What it does |
|---|---|
| *Make one now* | Makes a manual copy, although nothing has changed |
| *Restore...* | Goes back to the settings of the selected copy. See [Go back to a copy](preferences.md#go-back-to-a-copy) |
| *Delete...* | Deletes the selected copies. To select several, hold `Ctrl` or `Shift` |
| *Open folder* | Opens the folder of the selected copy or, without one, the folder where they are made |

The column *Why it is kept* has the rules that want each scheduled copy: *recent*, *of the day*, *of the week* or *of the month*.
*Deleted with the next copy* is one that no rule wants, for example after you lower a number.

## https certificates

![The page of the certificates](../img/options-certificates.png)

| Option | Default | What it does |
|---|---|---|
| *Allowed sites* | empty | The sites that are allowed although their certificate is not valid |
| *Add site...* | | Allows one by hand, for example `nas.local:8443`. Any certificate of that site is then accepted |
| *Remove* | | The site is refused again, and Sancho asks the next time |
| *Accept any certificate of any site* | off | Not recommended: Sancho cannot know if someone is changing what you receive |

See [https certificates](preferences.md#https-certificates).

## Windows registry

![The page of the registry](../img/options-registry.png)

Only on Windows.

| Option | Default | What it does |
|---|---|---|
| *Check the links and files when Sancho starts* | on | Offers to register the ones that are missing |
| *Protocols*: `ed2k`, `magnet`, `sig2dat`, `sfdl` | No change | Which program opens each kind of link now. Choose *Register* or *Unregister* |
| *File extensions*: `.torrent` | No change | The same, for the files |
| *Register for all users* | off | For the whole computer, and not only for you. It needs an administrator |
| *Update windows registry* | | Does what you have chosen |

See [Links and .torrent files](links.md).
