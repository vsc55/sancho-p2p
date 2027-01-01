# Sancho

**Sancho** is a desktop program to control [MLDonkey](https://github.com/ygrek/mldonkey), the
peer-to-peer client for eDonkey2000, Kademlia, BitTorrent and other networks. MLDonkey (the *core*)
does the downloading, on this computer or on another one. Sancho shows what it is doing and lets you
manage it.

![The main window of Sancho, with the list of downloads](img/transfers.png)

## Start here

1. [Install Sancho](guide/install.md) on Windows, Linux or macOS.
2. [Connect it to your core](guide/connect.md).
3. [Take a look around](guide/using.md): downloads, searches, servers and the console.
4. [Follow an example](guide/examples.md), from the image of a Linux to a core on a NAS.

## Guide

| Page | What it covers |
|---|---|
| [Install](guide/install.md) | Packages for each system, updates and where the settings are |
| [Connect to a core](guide/connect.md) | First start, several cores, SSH tunnel, reconnection |
| [How it works](guide/how-it-works.md) | What Sancho and the core do, the life of a download and of a link, and the words that you find |
| [Everyday use](guide/using.md) | Each tab: downloads, search, servers, shares, console, statistics, friends, status |
| [Customize the window](guide/views.md) | Tabs, columns, filters, status bar, drop box, tray and keys |
| [Examples](guide/examples.md) | Complete tasks, step by step |
| [Users and groups](guide/users.md) | Accounts of the core, passwords, owner of a download |
| [Links and .torrent files](guide/links.md) | Open links from the web browser with Sancho |
| [Preferences](guide/preferences.md) | How the window works, certificates, language |
| [All the options of Sancho](guide/options.md) | Every option, with its value when Sancho is new and a picture of each page |
| [Options of the core](guide/core-options.md) | The most useful ones of MLDonkey, and the ports to open |
| [Command line](guide/command-line.md) | Options, and sending links without opening the window |
| [Troubleshooting](guide/troubleshooting.md) | Common problems and what to do |

## For developers

[Overview](OVERVIEW.md) · [Architecture](ARCHITECTURE.md) · [Classes](CLASSES.md) ·
[Protocol and API](API.md) · [GUI protocol reference](PROTOCOL.md) · [Development](DEVELOPMENT.md) · [Test in Linux](LINUX-TESTS.md) · [Version history](HISTORY.md)

## About the project

Rutger M. Ovidius wrote Sancho in 2004–2006. This project keeps it alive: the source was recovered from
the last published version and now runs on current versions of Java, Windows, Linux and macOS. It is not
affiliated with the original author. See the [version history](HISTORY.md) for the details, and the
[license](../LICENSE).
