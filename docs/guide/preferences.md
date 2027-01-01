# Preferences

Open *Tools → Preferences*.

![The preferences window](../img/preferences.png)

[All the options of Sancho](options.md) has every one of them, with pictures, and
[Options of the core](core-options.md), the most useful ones of MLDonkey. This page has what is common to all.

Some options have an **i** next to their name. Put the pointer over it, or click it, to see more help and
examples.

| Page | What it changes |
|---|---|
| [Sancho](options.md#sancho-general) | How Sancho works: connection, downloads, search, console, servers and so on |
| [Appearance](options.md#appearance-general) | Colors, fonts and how the tables look |
| [Copies](options.md#copies-schedule) | [When the settings are copied, and how to go back to a copy](#copies-of-the-settings) |
| https certificates | [The sites that are allowed with a certificate that is not valid](#https-certificates) |
| Windows registry | [Links and .torrent files](links.md) (only on Windows) |
| [Core](core-options.md), and the ones below it | The options of **MLDonkey itself** |

> **The *Core* pages change the core, not Sancho.** The changes affect everyone who uses that core. They
> only appear when you are connected, and the core can refuse them if you are not an administrator.

- *Save* keeps the changes of all the pages. *Apply* does the same, and leaves the window open.
  Both are disabled until you change something in any page.
- *Restore defaults* puts the original values in the page that you see, in all its tabs. They are not kept until
  you save.
- The options with `*` are applied when you open Sancho again, and the ones of the core, when the core restarts.
  After you save one of the core, it says *waiting for a restart*. Hold the pointer over that text to see the
  value that the core still uses. Sancho cannot know about a change that was made before it connected.
- *Core → Networks* has the networks that the core can use, with what each one is for. Hold the pointer over a name to see the
  option of the core, such as `enable_donkey`. The ones that your core does not include are at the end.
- Servers, Kademlia and Overnet are parts of Donkey, so they are below it. While Donkey is off they cannot be changed, but they
  keep their values for when you turn it on again. *Servers* is to connect to the eDonkey servers. It does not make your core a
  server.
- Below *Networks* there is a page for each network that is on. If you turn one off, its page goes, and comes back when you turn it
  on. Its options keep their values, and you can still see and change them in *All the options*. The pages of Kademlia and
  Overnet are below the one of Donkey.

    ![The networks of the core](../img/networks.png)

- Any other option can also be disabled, with the reason at its right. The core says which ones it cannot use, if it has GUI protocol 45
  or newer.
- In *All the options*, write a part of the name to find an option of the core, or turn on *Changed* to see
  only the ones that are not as they came. Hold the pointer over a name to see what the option does.

## Copies of the settings

Sancho makes copies of `sancho.pref`, the file with its options, your connections, the colors and how the tables look. With one of them
you can undo a change, or recover your settings if the file is damaged. There are three types:

| Type | When it is made | When it is deleted |
|---|---|---|
| Scheduled | When you exit, and every 4 hours while Sancho is open. You can change it | When no rule wants it |
| Manual | When you press *Make one now*, and before going back to another copy | Only if you delete it |
| Version change | When another version of Sancho opens the settings. See [Go back to the version before](install.md#go-back-to-the-version-before) | The last 5 are kept |

Each type has its own limit: many scheduled copies never delete the ones of a version change.

![The saved copies](../img/options-copies-saved.png)

### Which scheduled copies are kept

There are many recent copies and few old ones, so that you can go back a long way without filling the disk. With the values that come
with Sancho, it keeps the last 7, and the last one of each of the last 7 days, 4 weeks and 4 months:

```mermaid
flowchart TD
    A["It is time for a copy"] --> B{"Has anything<br/>changed since<br/>the last one?"}
    B -- no --> C["It is not made"]
    B -- yes --> D["Sancho copies sancho.pref"]
    D --> E{"Does any rule<br/>want each<br/>old copy?"}
    E -- yes --> F["It is kept"]
    E -- no --> G["It is deleted"]
```

For example, if you use Sancho every day and it makes several copies, after half a year you have the 7 last ones, the last one of each
day of the week before, and then one a week and one a month: 22 at most, because one copy can be wanted by several rules. Only the
days, weeks and months with copies count, so the old ones are not deleted because you spent a month without opening Sancho.

To change it, see [the options of the schedule](options.md#copies-schedule).

### Go back to a copy

1. Open *Tools → Preferences → Copies → Saved copies*.
2. Choose a copy, in the table or in the line of time.
3. Press *Restore...*, and then *Restore and restart*.

Sancho first keeps the settings of now as a manual copy, so you can also go back to them. Then it closes and opens again with the ones
of the copy. If Sancho started the core and closes it when you exit, the core also restarts.

If Sancho does not open, you can do it by hand: close it, and copy the file over `sancho.pref`, with that name.

### Keep them in another place

If the disk fails, the copies that are in it are lost too. In *Copies → Schedule → Folder* choose a folder of another disk, of a server,
or one that a cloud service synchronizes.

- **One folder for each computer.** If two of them share it, each one deletes the copies of the other.
- **The passwords** of a copy are encrypted: in Windows, only the same user on the same computer can read them, and in Linux and macOS
  you also need the file [`sancho.key`](install.md#the-saved-passwords). On another computer you get everything but the passwords.
- If the copy cannot be made, for example because the disk is not connected, the [status bar says so](troubleshooting.md#the-copy-of-the-settings-could-not-be-made).
  If it happens when you exit, it says so the next time.
- The copies that were in the folder before stay there. Move them if you want to see them in the list.

The copies do not have the settings of the core, nor the download history, nor the allowed `https` sites.

## https certificates

Sancho connects to `https://` addresses for the link extractor and for the `.torrent` files. It refuses a site
if its certificate has expired, is of another site or was not issued by a known authority. This is usual in the
servers of a home or a company, which sign their own.

![A certificate that is not valid](../img/certificate.png)

Sancho then shows the certificate, and you can cancel or *Allow this site*. It remembers the site with that
certificate, and asks again if the certificate changes. Allow only sites that you know: with any other, someone
could be changing what you receive.

In *https certificates* you can:

- See the allowed sites, and remove them.
- Add a site by hand, for example `nas.local:8443`. Any certificate of that site is accepted.
- Accept any certificate of any site. This is not recommended.

A site is a name or address with its port, so each port of a server is allowed on its own. The check of new
versions of Sancho always needs a valid certificate. These settings are only for Sancho: the core does not use
`https`.

## Language

Sancho starts in English, whatever the language of your system is. To change it, choose one in
*Sancho → General → Language* and restart Sancho.

| Code | Language | Code | Language |
|---|---|---|---|
| `ca_ES` | Catalan | `it_IT` | Italian |
| `de_DE` | German | `nl_NL` | Dutch |
| `es_ES` | Spanish | `no_NO` | Norwegian |
| `et_EE` | Estonian | `pl_PL` | Polish |
| `fr_FR` | French | `pt_BR` | Portuguese (Brazil) |
| `gl_ES` | Galician | `ru_RU` | Russian |
| `hu_HU` | Hungarian | `zh_CN` | Chinese (simplified) |

The list has the name of each language. All of them are complete, but except for English and Spanish many texts were
translated with AI and not reviewed by native speakers:
[tell us](https://github.com/vsc55/sancho-p2p/issues) if you find a mistake.
