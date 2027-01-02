# Options of the core

The pages below *Core*, in *Tools → Preferences*, have the options of MLDonkey itself. Sancho shows the ones that your core
sends, so there can be more or fewer than here. This page explains the most useful ones, with the names and the values of
**MLDonkey 3.2.2**.

```mermaid
flowchart LR
    A["You change an option<br/>and press Save"] --> B["Sancho sends it<br/>to the core"]
    B --> C{"Are you<br/>allowed?"}
    C -- no --> D["Notice in the status bar.<br/>Nothing changes"]
    C -- yes --> E{"Does the option<br/>have a *?"}
    E -- no --> F["The core uses it now"]
    E -- yes --> G["Waiting for a restart"]
```

> They change the core for **everyone** who uses it. Hold the pointer over the name of an option to read what the core says
> about it, and its original value.

| Page | What it has |
|---|---|
| *Core* | The name of the core and who can connect to it |
| [*Bandwidth*](#bandwidth) | Limits of speed, connections and uploads |
| *Debug* | The log of the core |
| [*Download*](#download) | What happens when a download starts and finishes |
| [*Interfaces*](#interfaces) | The ports to control the core |
| [*Mail*](#mail) | Mails when a download finishes or the disk is full |
| [*Network config*](#network-config) | The address of the core, lists of servers and proxy |
| [*Networks*](#networks) | Which networks are used, and a page for each one |
| [*Paths*](#paths) | Folders and free space |
| [*Security*](#security) | What others can see, and filters |
| *Startup* | The user that runs the core, and the recovery of downloads |
| *Advanced* | The rest |
| [*All the options*](#find-an-option) | Every option in one list, with a filter |

Some lists are only in *All the options*.

## Who can connect

`allowed_ips`, in *Core*, has the computers that can log in to the core. At first, only its own: `127.0.0.1`.

| To allow | Write |
|---|---|
| Only the computer of the core | `127.0.0.1` |
| Another one | `127.0.0.1 192.168.1.20` |
| All the ones of your home | `127.0.0.1 192.168.1.0/24` |

Separate them with spaces, and keep `127.0.0.1`. Do not allow any address of the Internet: use an
[SSH tunnel](connect.md#connect-through-ssh).

> If you remove the address of your own computer, Sancho cannot connect again from it. You would have to change the option
> from the computer of the core.

## Bandwidth

![The options of the bandwidth](../img/core-bandwidth.png)

| Option | Default | What it does |
|---|---|---|
| `max_hard_upload_rate` | 10 | Limit of upload, in KB/s. `0`: no limit |
| `max_hard_download_rate` | 50 | Limit of download, in KB/s. `0`: no limit |
| `max_hard_upload_rate_2`, `max_hard_download_rate_2` | 5, 20 | The second pair of limits. The command `bw_toggle` changes from one pair to the other |
| `max_opened_connections` | 200 | How many connections at once. A home router can have trouble with many |
| `max_connections_per_second` | 5 | How many new ones each second |
| `max_upload_slots` | 5 | How many users download from you at once. At least 3 |
| `friends_upload_slot` | on | Keeps one of them for your friends |
| `max_release_slots` | 20 | Percentage of them for the files marked as *release* |

**The download depends on the upload.** With an upload limit of 10 KB/s or more, the download has no other limit than its
own. Below that, the core does not let it go over a multiple of the upload:

| `max_hard_upload_rate` | Most that the core downloads |
|---|---|
| 1 to 3 | 3 times the upload |
| 4 to 9 | 4 times the upload |
| 10 or more, or `0` | `max_hard_download_rate` |

So if the downloads do not go over 36 KB/s, look at the upload: it may be at 9.

An easier way to change these is the window [Bandwidth](using.md#bandwidth), with its presets.

## Download

![The options of the downloads of the core](../img/core-download.png)

| Option | Default | What it does |
|---|---|---|
| `auto_commit` | on | Saves each complete download in its final folder. Off: do it yourself with *Commit selected* |
| `max_concurrent_downloads` | 50 | How many downloads at once. The others wait as *Queued* |
| `pause_new_downloads` | off | The new ones start paused. It goes back to off when the core starts |
| `release_new_downloads` | off | Marks the new ones as *release*, so they have their own upload slots |
| `file_completed_cmd` | empty | A program that the core runs when a download is saved. It does not work in the core for Windows made with MinGW |
| `file_started_cmd` | empty | The same, when one starts |

## Interfaces

![The ports of the core](../img/core-interfaces.png)

| Option | Default | For |
|---|---|---|
| `gui_port` `*` | 4001 | Sancho |
| `http_port` `*` | 4080 | The web page of the core, and the [preview](options.md#preview) from another computer |
| `telnet_port` `*` | 4000 | The console with telnet |
| `gift_port` `*` | 0 | Old programs for giFT. `0`: off. It does not ask for a password, so leave it off |
| `upnp_port_forwarding` `*` | off | Asks the router to open the ports of the core |

After you change `gui_port` and restart the core, write the new port in the [host manager](connect.md#several-cores).

## Mail

`mail` is the address that receives the mails, and `smtp_server` and `smtp_port`, the server that sends them. With
`smtp_server` empty there are no mails, but the core does not say either that the disk has space again: see
[Troubleshooting](troubleshooting.md#disk-full).

## Network config

| Option | Default | What it does |
|---|---|---|
| `force_client_ip` | off | Uses always the address of `client_ip`. Only if yours never changes |
| `discover_ip` | on | The core looks for its own address of the Internet |
| `web_infos` | a list | Files that the core downloads from time to time, such as a `server.met`. *Add server.met* adds to this list |
| `ip_blocking` | empty | A file with the addresses to block |
| `ip_blocking_countries` | empty | Countries to block. It needs the file of `geoip_dat` |
| `http_proxy_server`, `http_proxy_port` | empty, 8080 | A proxy for the web addresses |
| `http_proxy_login`, `http_proxy_password` | empty | The user of the proxy |
| `http_proxy_tcp` | off | Uses the proxy for the other connections too. The proxy has to allow it |

## Networks

![The networks of the core](../img/core-networks.png)

| Name in the list | Option | Network |
|---|---|---|
| *BitTorrent* | `enable_bittorrent` | `.torrent` files and `magnet` links |
| *DirectConnect* | `enable_directconnect` | Hubs of users who share their files |
| *Donkey* | `enable_donkey` | `ed2k` links. It is the network of eDonkey and eMule |
| *Servers*, in Donkey | `enable_servers` | The servers of eDonkey. It is for using them, not for being one |
| *Kademlia*, in Donkey | `enable_kademlia` | Finds files and sources without servers, in a part of the Kad network |
| *Overnet*, in Donkey | `enable_overnet` | The same in another network, closed in 2006: it no longer finds anybody |
| *FileTP* | `enable_fileTP` | `http`, `ftp` and `ssh` downloads |
| *Gnutella*, *Gnutella2* | `enable_gnutella`, `enable_gnutella2` | Two different networks. The second one is also called G2 |
| *FastTrack*, *OpenNap*, *Soulseek* | `enable_fasttrack`, `enable_opennap`, `enable_soulseek` | Other networks |

Your core may not include all of them. The three parts of Donkey do nothing while it is off.

Each network that is on has its own page. The most useful options are these:

![The options of BitTorrent](../img/core-bittorrent.png)

| Option | Default | What it does |
|---|---|---|
| `BT-client_port` `*` | 6882 | The port of BitTorrent. Open it in your router |
| `BT-dht_port` | at random | The port to find users without trackers (DHT), over UDP. `0`: off |
| `BT-use_trackers` | on | Off: only DHT |
| `BT-max_bt_uploaders` | 3 | How many users download from you at once. It cannot be more than `max_upload_slots` |
| `BT-max_uploaders_per_torrent` | 3 | The same, for each torrent |
| `BT-tracker_retries` | 10 | How many times a tracker can fail before the core stops using it. `0`: it never stops |
| `BT-import_new_torrents_interval` `*` | 60 | How often, in seconds, the core looks for new files in its folder `torrents/incoming`. `0`: never |
| `ED2K-port` `*` | at random | The port of eDonkey over TCP. The one over UDP is this number plus 4. Open both |
| `ED2K-max_connected_servers` | 3 | How many servers at once. 3 at most |
| `ED2K-force_high_id` | off | Leaves the servers that give a *low ID*, which means that others cannot connect to you |

### Open the ports

Without open ports the core works, but slower: it can call the others, and the others cannot call it. In the router, send
these ports to the computer of the core:

| Port | Type |
|---|---|
| `BT-client_port` | TCP |
| `BT-dht_port` | UDP |
| `ED2K-port` | TCP |
| `ED2K-port` + 4 | UDP |

**Do not open 4000, 4001 or 4080.** They control the core, and do not encrypt anything. *Status → Services and ports*
lists the ports of your core.

To check the one of eDonkey, look at the column *Id* of the connected servers: *high* means that it is open.

## Paths

![The folders of the core](../img/core-paths.png)

| Option | Default | What it does |
|---|---|---|
| `temp_directory` | `temp` | Where the downloads are until they are complete |
| `share_scan_interval` `*` | 30 | How often, in minutes, the core looks for new shared files. At least 5. `0`: never |
| `create_file_mode`, `create_dir_mode` | 664, 755 | Permissions of the new files and folders, on Linux |
| `hdd_temp_minfree` | 50 | Free space, in MB, for the disk of the downloads. Below it, they wait |
| `hdd_temp_stop_core` | off | On: the core closes, instead |
| `hdd_coredir_minfree` | 50 | The same, for the disk of the settings of the core |
| `hdd_coredir_stop_core` | on | The core closes, so that its settings are not damaged |
| `hdd_send_warning_interval` | 1 | Hours between two warnings |

The folders of the finished downloads are not options, but shared folders: see [Shared files](using.md#shared-files).

## Security

| Option | Default | What it does |
|---|---|---|
| `allow_browse_share` | 1 | Who can see the list of your shared files. `0`: nobody. `1`: your friends. `2`: everyone |
| `allow_any_command` | off | Lets the console run any program of the computer of the core. Leave it off |
| `allowed_commands` | a list | The only programs that it can run with the option above off |
| `messages_filter` | a list | Messages with these words are not shown. It is a regular expression: see the value that it comes with |
| `comments_filter` | a list | The same, for the comments of the files |

## Find an option

![All the options with max_ in their name](../img/core-all.png)

In *All the options*, write a part of the name. It can be a regular expression:

| Write | To find |
|---|---|
| `max_` | The limits |
| `port` | All the ports |
| `^BT-` | The options of BitTorrent |
| `minfree$` | The ones that end in that word |

Turn on *Changed* to see only the ones that are not as they came. It is a good start when something does not work as you
expect.

## With the console

The same options can be read and changed from the [console](using.md#console). `voo` lists them, `set` changes one, and
`save` saves them now. Sancho proposes their names after `voo` and `set`:

```text
voo
set max_hard_upload_rate 20
save
```
