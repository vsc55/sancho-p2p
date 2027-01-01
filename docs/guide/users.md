# Users and groups

MLDonkey can have several users, each with their own password and downloads. The *Tools* menu has one of
these entries:

- **Users and groups**, if you are an administrator, to manage them.
- **Edit profile**, if you are not, to change [your own data](#edit-your-profile).

> **It needs a core with GUI protocol 44.** With an older core, or without a connection, neither entry
> appears, and the rest of Sancho works as usual. The number at the end of the status bar, when you are connected, is the
> protocol of the connection.

![The list of users](../img/users.png)

## What you can do

| | Administrator | Other users |
|---|---|---|
| See | All the users and groups | Themselves and their groups |
| Add, rename and delete users | Yes | No |
| Change a password | Of anyone | Their own |
| Change the mail | Of anyone | Their own |
| Change the groups, default group and folder of a user | Yes | No |
| Limit the downloads at once | Yes | No |
| Add, change and delete groups | Yes | No |

The user `admin` and the members of a group of administrators are administrators.

## Edit your profile

If you are not an administrator, open *Tools → Edit profile*:

![The window to edit your profile](../img/edit-profile.png)

You can change your mail, and press *Save*, or change your password with *Change password...*. The rest is
only shown: ask an administrator to change it.

## Add a user

Press *Add...* in the *Users* tab:

![The window to add a user](../img/add-user.png)

- **Name:** up to 64 characters, without quotes, colons or backslashes. `User` and `user` are the same
  user; the capital letters are only for show.
- **Groups:** the ones the user belongs to. Members of a group marked *(administrators)* can do
  everything.
- **Default group:** the group that new downloads of the user get.
- **Folder for finished downloads:** a folder inside the `incoming` folder of the core. Empty for the
  usual one.
- **Downloads at once:** `0` for no limit.

If the core does not accept something, the window stays open and says why.

## Edit a user

Choose the user and press *Edit...*. It has the same fields, except the name and the password, which have their own
buttons:

![The window to edit a user](../img/edit-user.png)

## Change a password

Choose the user and press *Password...*, or *Change password...* in your profile. To change your own, you need the
current one:

![The window to change your password](../img/change-password.png)

Sancho saves the new password in the connection if the old one was saved, so the next time it connects as usual.

Changing the password of another user closes their open sessions.

## Rename or delete a user

*Rename...* changes the name. The user keeps their downloads and groups, but has to log in with the new name:

![The window to rename a user](../img/rename-user.png)

*Delete...* asks first. If the user has downloads, you have to choose who gets them. In the windows that delete
something, the Enter key cancels:

![The window to delete a user, with the choice of who gets the downloads](../img/delete-user.png)

`admin` cannot be renamed or deleted, and you cannot delete yourself.

## Groups

![The list of groups](../img/groups.png)

In the *Groups* tab you can add, edit, rename and delete groups. A group with members or downloads cannot
be deleted. The group `mldonkey` cannot be renamed or deleted, and its members are always administrators.

A new group only needs a name, and if its members are administrators:

![The window to add a group](../img/add-group.png)

Press *Edit...* to choose the members:

![The window to edit a group](../img/edit-group.png)

- A user who leaves a group keeps their downloads. The ones of that group go to their default group. If it
  was that one, they are left without a default group and those downloads have none, so the other members no
  longer see them. The window says so before you save.
- If you leave your last group of administrators, only another administrator can put you back. The window
  also says so. The user `admin` is always an administrator.

## Owner and group of a download

Right-click one or more downloads in *Transfers* and choose *Owner and group...*:

![The window to choose the owner and the group](../img/owner-and-group.png)

- Only an administrator can change the owner. The owner can change the group.
- The group has to be one of the groups of the owner.
- *(unchanged)* appears when you choose several downloads that do not have the same value.

With a core older than protocol 44 the menu has *User/Group* instead, with `chown` and `chgrp`, where you
type the name.

> **Security:** the passwords travel to the core without encryption, as when you log in. If the core is on
> another network, use the [SSH tunnel](connect.md#connect-through-ssh).
