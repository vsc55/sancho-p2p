# How it works

Three things take part: Sancho, the core and the networks. It helps to know which one does what, because they can be on
different computers.

```mermaid
flowchart LR
    subgraph A["Your computer"]
        S["<b>Sancho</b><br/>the window"]
    end
    subgraph B["The computer of the core<br/>(it can be the same one)"]
        C["<b>MLDonkey</b><br/>the core"]
        D[("Folders:<br/>temp, incoming,<br/>settings")]
    end
    subgraph N["Internet"]
        E["eDonkey"]
        T["BitTorrent"]
        H["http, ftp"]
    end
    S <-- "GUI port 4001" --> C
    C <--> D
    C <--> E
    C <--> T
    C <--> H
```

| | Sancho | The core |
|---|---|---|
| What it does | Shows what the core does, and sends it your orders | Downloads, shares and keeps the files |
| If you close it | The downloads go on, unless Sancho started the core | Nothing is downloaded |
| Where the files are | It does not have any | In its own disk |
| Its options | *Preferences → Sancho* and *Appearance*. [List](options.md) | *Preferences → Core*. [List](core-options.md) |
| Who uses it | You | Everyone who has a [user](users.md) in it, at the same time |

This is why a folder or a program that you write in the *Core* pages is one of the computer of the core, and not of yours.

## The life of a download

```mermaid
stateDiagram-v2
    [*] --> Queued: you add a link
    Queued --> Downloading: there is a free place
    Downloading --> Queued: too many at once,<br/>or the disk is full
    Downloading --> Paused: Pause
    Queued --> Paused: Pause
    Paused --> Downloading: Resume
    Downloading --> Downloaded: it has all the chunks
    Downloaded --> Saved: auto_commit,<br/>or Commit selected
    Downloading --> Cancelled: Cancel
    Saved --> [*]
    Cancelled --> [*]
```

1. You add a link. The core creates the file in its `temp` folder and looks for users who have it: the **sources**.
2. The file is downloaded in parts, the **chunks**, from several sources at once. The core checks each one when it is complete.
3. When it has all of them, the core moves the file to its `incoming` folder. This is called **commit**. If the option
   `auto_commit` of the core is off, it waits for your *Commit selected*.
4. The file leaves *Transfers*. From then on it is in *Shares*, where others can download it from you.

While a file is downloaded, its finished chunks are shared too.

## What happens with a link

It does not matter where the link comes from: the web browser, the box for links, a file that you drop or the command line.

```mermaid
flowchart TD
    A["A link"] --> B{"Which kind?"}
    B -- "ed2k, magnet,<br/>http .torrent" --> C["Sancho sends the link"]
    B -- "sig2dat" --> D{"Does the core have<br/>Fasttrack?"}
    D -- yes --> C
    D -- no --> X["Notice: not sent"]
    B -- "a .torrent file of<br/>your computer" --> E["Sancho sends the file"]
    B -- "https .torrent" --> F{"Is the certificate<br/>valid?"}
    F -- yes --> G["Sancho downloads<br/>the .torrent"]
    F -- no --> H{"Do you allow<br/>the site?"}
    H -- yes --> G
    H -- no --> X
    G --> E
    B -- "https, another file" --> X
    C --> K["The core adds the download"]
    E --> K
```

The core cannot use `https://`. That is why Sancho downloads those `.torrent` files itself: only the small `.torrent`, and
the content comes from the other users of BitTorrent.

## What is saved, and where

| What | Where |
|---|---|
| The connections, with their [encrypted passwords](install.md#the-saved-passwords), and the options of Sancho | `sancho.pref`, in the [`.sancho` folder](install.md#where-the-settings-are) of your computer |
| The [copies of `sancho.pref`](preferences.md#copies-of-the-settings) | The folder `backup`, beside it, or the one that you choose |
| The download history, the sites with an allowed certificate, the columns and the filters | The same folder |
| The users, the options of the core, the servers and the list of downloads | The folder of the core, in its computer |
| The files | The folders `temp` and `incoming` of the core |
| The notices of *Status* | Only in memory, until you close Sancho |

## Words

| Word | What it means |
|---|---|
| **Core** | MLDonkey, the program that downloads |
| **Source** | A user who has the file, or a part of it |
| **Client** | Any user that the core is connected to |
| **Chunk** | Each of the parts of a file |
| **Hash** | A number calculated from the content. Two files with the same hash are the same file, whatever their name |
| **Commit** | Move a complete download to its final folder |
| **Slot** | A place to download from you. The others wait in a queue |
| **Tracker** | A server that tells who has a torrent |
| **DHT** | A way to find them without a tracker |
| **High ID, low ID** | In eDonkey, if the others can connect to you or not. See [Open the ports](core-options.md#open-the-ports) |
| **server.met** | A file with a list of eDonkey servers |
| **Protocol** | The language of Sancho and the core. Its number is in the status bar: some functions need a new one |
