# Preferences

Open *Tools → Preferences*.

![The preferences window](../img/preferences.png)

| Page | What it changes |
|---|---|
| sancho: Main | How Sancho works: connection, downloads, search, console, servers and so on |
| sancho: Display | Colors and fonts |
| sancho: https certificates | [The sites that are allowed with a certificate that is not valid](#https-certificates) |
| sancho: Windows registry | [Links and .torrent files](links.md) (only on Windows) |
| Core: ... | The options of **MLDonkey itself** |

> **The *Core* pages change the core, not Sancho.** The changes affect everyone who uses that core. They
> only appear when you are connected, and the core can refuse them if you are not an administrator.

Options marked with `(*)` need Sancho to be restarted.

## https certificates

Sancho connects to `https://` addresses for the link extractor and for the `.torrent` files. It refuses a site
if its certificate has expired, is of another site or was not issued by a known authority. This is usual in the
servers of a home or a company, which sign their own.

Sancho then shows the certificate, and you can cancel or *Allow this site*. It remembers the site with that
certificate, and asks again if the certificate changes. Allow only sites that you know: with any other, someone
could be changing what you receive.

In *sancho: https certificates* you can:

- See the allowed sites, and remove them.
- Add a site by hand, for example `nas.local:8443`. Any certificate of that site is accepted.
- Accept any certificate of any site. This is not recommended.

A site is a name or address with its port, so each port of a server is allowed on its own. The check of new
versions of Sancho always needs a valid certificate. These settings are only for Sancho: the core does not use
`https`.

## Language

Sancho starts in English, whatever the language of your system is. To change it, choose one in
*sancho: Main → General → Use locale file* and restart Sancho.

| Code | Language | Code | Language |
|---|---|---|---|
| `ca_ES` | Catalan | `it_IT` | Italian |
| `de_DE` | German | `nl_NL` | Dutch |
| `es_ES` | Spanish | `no_NO` | Norwegian |
| `et_EE` | Estonian | `pl_PL` | Polish |
| `fr_FR` | French | `pt_BR` | Portuguese (Brazil) |
| `gl_ES` | Galician | `ru_RU` | Russian |
| `hu_HU` | Hungarian | `zh_CN` | Chinese (simplified) |

Spanish is the most complete one. In the others, the newest texts appear in English.
