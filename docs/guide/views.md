# Customize the window

Sancho remembers all of this on this computer: the next time it opens as you left it.

## The parts of the window

![The main window, with the list of downloads](../img/transfers.png)

From top to bottom: the menus, the buttons of the tabs, the panels of the tab that you see, and the status bar.

## The tabs

*View → Tab selector* chooses which tabs have a button, and their order:

![The window to choose the tabs](../img/tab-selector.png)

Clear the ones that you do not use, such as *Rooms* or *WebBrowser*. Some tabs are hidden by themselves if your user of the
core [cannot use them](using.md#the-tabs).

Right-click the buttons for *Small buttons*, which puts the text at the right of the icon or below it, and for the
*Tab selector*.

## The panels

Every list is in a panel with a title. In the title:

- **Double-click** it to fill the tab with that panel, and again to go back.
- **Right-click** it, or click its icon, for its menu:

| Entry | What it does |
|---|---|
| *Choose columns...* | The columns of the list and their order |
| *Dynamic column* | The column that takes the space that is left. Not on Linux |
| *Sort* | Sorts by a column. A click in its title does the same |
| *Show* | Only the networks, states or types of file that you choose. *Show all* removes the filter |
| *Toggle tabs* | Shows or hides the [tabs of the list](#tabs-of-a-list) |
| *Flip sash* | Puts the two panels side by side, or one above the other |
| *Maximize* | The same as a double click |
| *Copy* | Copies the text of the title, with its numbers |

Drag the line between two panels to change their size, and the line between two titles of columns to change their width.

### Columns

![The window to choose the columns](../img/columns.png)

Check the ones that you want. Drag them, or use *Up* and *Down*, to change their order. *Default* shows all of them in the
original order.

### Filter a list

The box at the right of the title shows only the rows that have what you type. It is a regular expression:

| Write | To see |
|---|---|
| `ubuntu` | The names with *ubuntu* |
| `^debian` | The ones that start with *debian* |
| `\.iso$` | The ones that end in *.iso* |
| `-fedora` | The ones **without** *fedora* |

The box remembers what you have written. The icon next to it empties it, and a right click on that icon has *Negate the refine filter* and *Search alternate names*, which also
looks in the other names that the sources give to the file.

## Tabs of a list

A list can have several tabs, each one with its own filters. For example, in the downloads, one for the torrents and another
for the paused ones:

1. Right-click the title *Downloads* and choose *Toggle tabs*. The tabs appear below the list.
2. Right-click the tab and choose *Add tab*:

    ![The window to add a tab](../img/new-tab.png)

3. In the new tab, right-click the title of the list and choose what to see in *Show*.

Drag the tabs to change their order. *Remove tab* deletes one, without touching the files, and *Tabs on top* moves them above
the list. The list of servers has two from the start: *Connected* and *All*.

## The status bar

![The status bar](../img/status-bar.png)

From left to right:

| Part | What it does |
|---|---|
| Icons of the networks | One for each network of the core. Hold the pointer over one to see its servers, and click it to enable or disable it or to *connect more* servers |
| *Core console* | What the core writes. Only if Sancho started it |
| *Disk full* | Only when the disk of the core is full. [What to do](troubleshooting.md#disk-full) |
| Text | The connection, with the version of the core and the one of its protocol, and the last notice |
| **+** | Downloads from an [`http`, `ftp` or `ssh` address](using.md#add-a-download) |
| Globe | [Extracts links from a page](using.md#extract-links-from-a-page) |
| Arrow | Shows a box at the bottom to [paste links](#the-box-for-links) |
| Console | Shows the [console](using.md#console) at the bottom. Only for administrators |
| Speeds | Right-click them for the *Bandwidth settings*, its presets and the [drop box](#the-drop-box). If Sancho is not connected, a click connects again |

### The box for links

![The box for links, at the bottom](../img/link-entry.png)

Paste one or more links, one in each line, and press *Send* or `Ctrl+Enter`. It stays open for the next ones.

## The drop box

![The drop box](../img/drop-box.png)

A small window that stays in front of the others, with the speeds of upload (`U`) and download (`D`). To show it or hide it,
right-click the speeds of the status bar and choose *Toggle DND box*.

- Drop a link from the web browser on it, and it goes to the core.
- Double-click it to hide or show the window of Sancho.
- Drag it to another place.
- Its colors, font and width are in [Appearance](options.md#appearance-general).

## The icon of the tray

On Windows and Linux, Sancho has an icon next to the clock. Click it to hide or show the window. Hold the pointer over it to
see the core and the speeds, and right-click it for the preferences, the bandwidth, and to close Sancho.

If you do not see it on Windows, it can be in the arrow of the hidden icons. Drag it out to keep it in view.

To have Sancho always working without a window in the way, turn on these in
[Preferences → Sancho → General](options.md#window): *Hide in the tray when it is closed*, *Hide in the tray when it is
minimized* and *Start hidden in the tray*.

## Drag and drop

| Drag | To | What happens |
|---|---|---|
| A link or a `.torrent` file | The list of downloads, the box for links or the drop box | It is added to the downloads |
| A download | Another program | The program receives its `ed2k` link |

## Keyboard

| Keys | Where | What they do |
|---|---|---|
| `Ctrl+1` to `Ctrl+9`, or `Alt+1` to `Alt+9` | Everywhere | Go to that tab |
| `Alt+←`, `Alt+→` | Everywhere | The tab before, and the next one |
| `Ctrl+T` | Everywhere | Load `.torrent` files |
| `Ctrl+A`, `Ctrl+Shift+A` | Lists | Select all, and nothing |
| `Delete` | Lists | Cancels the downloads, removes the results, the servers and the friends, and disconnects from the clients |
| `F2` | Downloads, servers | Rename |
| `Enter` | Search | Search |
| `↑`, `↓` | Console | The commands that you have sent. With the [list of commands](using.md#commands-while-you-write), choose one |
| `Tab` | Console | With the list of commands, completes the line |
| `PgUp`, `PgDn` | Console | Move in the text |
| `Esc` | Console | Close the list of commands, or empty the line |
| `Ctrl+F` | Console | Find a text |
| `Ctrl+L` | Console | Empty the console |
| `Ctrl+Enter` | Box for links | Send |

## Other entries of the Tools menu

- *Transparency*: lets you see what is behind the window, until you close Sancho. *Custom* has a bar for it.
- *Screenshot*: saves a picture of the *Window* or of the whole *Screen*. Look at it before you share it: it can have
  addresses, names and files.
- *Core log*: what the core writes in its log. For developers, or if they ask you for it. Too much makes the log grow fast.

    ![The window of the log of the core](../img/core-log.png)

- *Debug*: what Sancho writes about its own errors. Useful to [report a problem](troubleshooting.md#report-a-problem).
