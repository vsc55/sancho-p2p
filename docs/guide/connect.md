# Connect to a core

Sancho connects to the *GUI port* of MLDonkey, which is **4001** unless you changed it. It is not the port
of its web page (4080).

## First start

The first time, Sancho asks for the details of your core:

![The window with the settings of the core](../img/host-manager.png)

| Field | What to type |
|---|---|
| Host | `127.0.0.1` if the core is on this computer. Otherwise, its name or address |
| Port | The GUI port, normally `4001` |
| Username | Your user in the core. A new core has `admin` |
| Password | The password of that user. A new core has none |
| Ask for password on connect | Do not save the password: type it each time |

> **The core is on another computer?** MLDonkey only accepts connections from its own computer until you
> add yours to its `allowed_ips` option.

## Several cores

Open *Tools → Host manager*. Type the details and press *Add as new entry* for each core. *Make current
selection the default* chooses the one used when Sancho starts. To change from one to another, use
*File → Connect*.

## Connect through SSH

MLDonkey does not encrypt the connection: your password and everything else travel in the clear. This is
fine on your own computer or a network you trust. Over the Internet, use an SSH tunnel:

1. In the host manager, turn on *Use ssh2 port forwarding tunnel*.
2. Fill in *SSH host*, *SSH user* and *SSH pass*. These belong to the computer with the core, not to
   MLDonkey.
3. Leave *SSH remote host* as `127.0.0.1` and *SSH remote port* as the GUI port of the core.

Sancho also tries the keys `id_rsa` and `id_dsa` of your `.ssh` folder, with *SSH pass* as their
passphrase.

## Reconnect automatically

Turn on *Autoreconnect on disconnect* in *Tools → Preferences → sancho: Main → General*. By default it
tries every 30 seconds. *File → Terminate autoReconnect* stops it.

## If you type the wrong password too many times

A recent core blocks the logins for a while. Sancho says how long is left and, if it reconnects
automatically, waits until then. This needs a core with GUI protocol 42 or newer.

## Start the core with Sancho

If you want Sancho to start the core, choose its program in *Optional core executable*, in the same
preferences page. By default Sancho closes that core when you exit. Leave it empty if the core already
runs on its own.
