# Troubleshooting

## Sancho does not connect

- **Is the core running?** Open its web page, normally `http://<core>:4080`.
- **Is it the right port?** Sancho uses the GUI port (`4001`), not the one of the web page.
- **Is the core on another computer?** Its `allowed_ips` option has to include yours, and the firewall has
  to allow the port.

## "Invalid login!"

The user or the password is wrong. A new core has the user `admin` without a password.

## "Access temporarily locked!"

There were too many wrong passwords. Wait for the time shown. Trying again before does not help.

## "Users and groups" is not in the Tools menu

You are not connected, the core is older than GUI protocol 44, or your user is not an administrator. In
the last case there is [Edit profile](users.md#edit-your-profile) instead. Before 0.9.20 the entry was
always there, and disabled if it could not be used.

## The menu of a download says "chown" and "chgrp"

The core is older than GUI protocol 44, so it cannot send the list of users. See
[Users and groups](users.md#owner-and-group-of-a-download).

## "Another instance might already be running!"

It did not close properly the last time. Press *Yes* to continue. If the message comes back, delete the `.lock` file in the [settings folder](install.md#where-the-settings-are).

## macOS does not open Sancho

The package is not signed. See [Install](install.md#macos).

## Report a problem

[Open an issue](https://github.com/vsc55/sancho-p2p/issues) on GitHub, or use *Help → Feedback*. You need a
GitHub account. Include the version of Sancho (*Help → About*), your system and the version of MLDonkey.

Issues are public. Do not attach `sancho.pref`, which can have your passwords, and check that pictures and
texts do not show addresses or names that you want to keep private.
