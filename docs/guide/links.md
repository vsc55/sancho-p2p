# Links and .torrent files

On Windows, Sancho can open `ed2k:`, `magnet:`, `sig2dat:` and `sfdl:` links and `.torrent` files. When you
click one, it goes to your core without opening the window of Sancho.

The same happens with the links that you [drop or paste](views.md#drag-and-drop) in Sancho. What it does with each kind is in
[How it works](how-it-works.md#what-happens-with-a-link).

`sig2dat:` links only work if your core has the Fasttrack network. If it does not, Sancho tells you and does
not send the link.

## Turn it on

- **While installing:** the installer has a checkbox for it, on by default.
- **Later:** *Tools → Preferences → Windows registry*. It shows which program opens each type now,
  and lets you register Sancho for you or, with *Register for all users*, for the whole computer. The
  second one needs administrator rights.

When Sancho starts, it checks them and offers to register the missing ones. You can turn this off in the
same message.

![The page of the links in the preferences](../img/options-registry.png)

## Try it

Paste this link, of an example file that does not exist, in the address bar of your web browser:

```text
magnet:?xt=urn:btih:0123456789abcdef0123456789abcdef01234567&dn=example
```

The browser asks if you want to open Sancho, and the download appears in *Transfers*. You can cancel it there.

## Which core gets the link

The default one of the [host manager](connect.md#several-cores). To send them to the last one you used,
turn on *Send the links to the last connection used* in *Tools → Preferences → Sancho → General*.

## Linux and macOS

Sancho does not register the links there. You can set your web browser to open them with Sancho. On Linux the
command is:

```bash
/opt/sancho/bin/sancho -l "<link>"
```
