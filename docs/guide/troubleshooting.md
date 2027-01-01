# Troubleshooting

If the downloads work but are slow, see [The downloads are slow](examples.md#the-downloads-are-slow).

## Sancho does not connect

![The notice when the core is not found](../img/core-not-found.png)

The message says why. *Try again* repeats it, *Change connection...* opens your
[connections](connect.md), and Sancho goes on as soon as one works.

- **Is the core running?** Open its web page, normally `http://<core>:4080`.
- **Is it the right port?** Sancho uses the GUI port (`4001`), not the one of the web page.
- **Is the core on another computer?** Its `allowed_ips` option has to include yours, and the firewall has
  to allow the port.

## "Wrong user or password"

*Try again* asks for another password, only for this time. To save it, use *Change connection...*. A new core has the user `admin` without a password.

## "Access locked for..."

![The notice while the access is locked](../img/access-locked.png)

There were too many wrong passwords. Wait for the time shown: *Try again* is then enabled.

## "Disk full"

It is the disk of the computer where the core runs, not the one of Sancho if they are two. Delete or move files there.
The core looks at it every minute, and starts the downloads again by itself. The ones that you paused stay paused.

If the disk of its settings is full, the core closes by default, and you have to start it again when there is space.

If *Disk full* stays when there is space, connect again. The core does not say that there is space if its option
`hdd_send_warning_interval` is 0, or if `smtp_server` is empty.

## "... is complete, but the core cannot save it"

There is no space in the folder of the finished downloads, which can be on another disk. Delete or move files there. The
download is not lost: it stays in *Transfers*, and the core tries again every 10 seconds. If its option `auto_commit` is off,
save it yourself with *Commit selected*, in its menu.

## "Users and groups" is not in the Tools menu

You are not connected, the core is older than GUI protocol 44, or your user is not an administrator. In
the last case there is [Edit profile](users.md#edit-your-profile) instead. Before 0.9.20 the entry was
always there, and disabled if it could not be used.

## The menu of a download says "chown" and "chgrp"

The core is older than GUI protocol 44, so it cannot send the list of users. See
[Users and groups](users.md#owner-and-group-of-a-download).

## "Sancho is already open"

If you do not see it, it did not close well the last time. Press *Open anyway*. If the message comes back, delete the `.lock` file in the [settings folder](install.md#where-the-settings-are).

## "Your settings are from a newer version"

You opened a version of Sancho older than the last one that you used. Choose if you want a copy of the settings that you had
before, or the ones of now. See [Go back to the version before](install.md#go-back-to-the-version-before).

## "Your settings could not be copied"

![The notice when the copy could not be made](../img/settings-not-copied.png)

The settings are from another version of Sancho, and the [copy](install.md#go-back-to-the-version-before) that it makes before using
them failed. Sancho works as usual and does not try again with these settings. If you go back to the other version, you may have to
write your connections again. Check the free space of the disk and the permissions of the folder, so that the next copy can be made.

## "The copy of the settings could not be made"

The status bar says it, with the folder, when a [scheduled copy](preferences.md#copies-of-the-settings) fails. If it failed while Sancho was
closing, it says so the next time that you open it. Your settings are not affected, but there is no new copy of them. Check that:

- The folder of *Preferences → Copies → Schedule* exists and the disk, or the computer where it is, is connected.
- You can write in it, and it has free space.

## "Your settings could not be read"

![The notice when the settings could not be read](../img/settings-not-read.png)

Sancho could not open `sancho.pref`, and starts with the default options. It leaves the file as it is and does not save
what you change that time. Close Sancho, check that no other program is using the file and that you have permission, and open it
again.

## "The file of your settings is damaged"

![The notice when the file is damaged](../img/settings-damaged.png)

Sancho keeps the damaged file in the `backup` folder and starts with the default options. If there is a good copy in that folder,
you can use it: choose it in *Preferences → Copies → Saved copies*. See [Go back to a copy](preferences.md#go-back-to-a-copy). If you
had another folder for the copies, write it again in *Schedule* and press *Apply* to see the ones that are there.

## "Your passwords could not be read"

![The notice when the passwords could not be read](../img/passwords-not-read.png)

`sancho.pref` is from another computer or another user, or Windows can no longer read what your account encrypted. Write the
passwords again in *Tools → Host manager*. The file that you had is kept in the `backup` folder. See
[The saved passwords](install.md#the-saved-passwords).

## macOS does not open Sancho

The package is not signed. See [Install](install.md#macos).

## Report a problem

[Open an issue](https://github.com/vsc55/sancho-p2p/issues) on GitHub, or use *Help → Feedback*. You need a
GitHub account. Include the version of Sancho (*Help → About*), your system and the version of MLDonkey.

Issues are public. Do not attach `sancho.pref`, nor `sancho.key` nor the files of `backup`, which can have your passwords, and check that pictures and
texts do not show addresses or names that you want to keep private.
