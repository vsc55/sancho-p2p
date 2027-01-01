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
| https certificates | [The sites that are allowed with a certificate that is not valid](#https-certificates) |
| Windows registry | [Links and .torrent files](links.md) (only on Windows) |
| [Core](core-options.md), and the ones below it | The options of **MLDonkey itself** |

> **The *Core* pages change the core, not Sancho.** The changes affect everyone who uses that core. They
> only appear when you are connected, and the core can refuse them if you are not an administrator.

- *Save* keeps the changes of all the pages. *Apply* does the same, and leaves the window open.
- *Restore defaults* puts the original values in the page that you see, in all its tabs. They are not kept until
  you save.
- The options with `*` are applied when you open Sancho again, and the ones of the core, when the core restarts.
  After you save one of the core, it says *waiting for a restart*. Hold the pointer over that text to see the
  value that the core still uses. Sancho cannot know about a change that was made before it connected.
- In *Core → Networks*, a network that you cannot turn on is one that your core does not include. Overnet and
  Kademlia are part of Donkey: their pages are below its page, if your core sends their options.
  `enable_servers` is to connect to the eDonkey servers. It does not make your core a server.

    ![The networks of the core](../img/networks.png)

- In *All the options*, write a part of the name to find an option of the core, or turn on *Changed* to see
  only the ones that are not as they came. Hold the pointer over a name to see what the option does.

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
