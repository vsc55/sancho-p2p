# Connect to a core

Sancho connects to the *GUI port* of MLDonkey, which is **4001** unless you changed it. It is not the port
of its web page (4080).

```mermaid
flowchart TD
    A["Sancho opens"] --> B{"Is it the<br/>first time?"}
    B -- yes --> C["Window of three steps"]
    B -- no --> D["The default connection"]
    C --> E{"Is there a program of a core,<br/>and its port is free?"}
    D --> E
    E -- yes --> F["Sancho starts the core"]
    E -- no --> G{"SSH tunnel?"}
    F --> G
    G -- yes --> H["Opens the tunnel"]
    G -- no --> I["Connects and logs in"]
    H --> I
    I -- "it does not answer" --> J["The core was not found"]
    I -- "wrong user or password" --> K["Asks for it again"]
    I -- "it works" --> L["Main window"]
```

If something goes wrong, see [Troubleshooting](troubleshooting.md).

## First start

The first time, Sancho opens a window with three steps:

1. **Welcome.** It says where your preferences are saved.
2. **Own core.** Optional: the program of a core of this computer, for Sancho to start it when it opens and
   close it when you exit. Leave it empty if the core runs on its own.
3. **Connection.** The details of your core:

![The last step, with the details of the core](../img/first-start.png)

| Field | What to type |
|---|---|
| Host | `127.0.0.1` if the core is on this computer. Otherwise, its name or address |
| Port | The GUI port, normally `4001` |
| User | Your user in the core. A new core has `admin` |
| Password | The password of that user. A new core has none. It is saved [encrypted](install.md#the-saved-passwords) |
| Ask for the password when connecting | Do not save the password: type it each time |

> **The core is on another computer?** MLDonkey only accepts connections from its own computer until you
> add yours to its `allowed_ips` option.

*Test connection* logs in to the core and says what is wrong, without leaving the window.

## Several cores

![The host manager, with the connections at the left](../img/host-manager.png)

Open *Tools → Host manager*. Your cores are at the left, and the details of the selected one at the
right. Press *Add* and type the details of each core. *Use always* chooses the one used when Sancho
starts. *Connect* saves everything and connects to the selected one, and *Save* does not connect. To
change from one to another, you can also use *File → Connect*.

*Description* is the name that you see in the list, and *Protocol* is always `mldonkey`.

## Connect through SSH

MLDonkey does not encrypt the connection: your password and everything else travel in the clear. This is
fine on your own computer or a network you trust. Over the Internet, use an SSH tunnel:

```mermaid
flowchart LR
    subgraph A["Your computer"]
        S["Sancho"]
    end
    subgraph B["The computer of the core"]
        H["SSH server<br/>port 22"]
        C["Core<br/>port 4001"]
    end
    S == "Internet:<br/>encrypted" ==> H
    H -- "inside the computer" --> C
```

Only the port of SSH has to be open to the Internet. The one of the core stays closed.

1. In the host manager, leave in the *Server* tab the address and the GUI port of the core, as without a tunnel. Then
   open the *SSH tunnel* tab and turn on *Connect through an SSH tunnel*.
2. Fill in *SSH user* and the *Password* next to it. These belong to the computer with the core, not to MLDonkey.
   Leave *SSH server* empty if it is the same computer; fill it in only to go through another one.
3. To log in with a key, choose its file in *Private key*: the private one, not the one that ends in `.pub`. The
   password is then the one of the key, and can be empty.

    ![The tab of the SSH tunnel](../img/ssh-tunnel.png)

4. Press *Test tunnel* to check that Sancho gets to the core, and *Test connection* to also log in to it.

The other fields are only for some cases:

| Field | When to use it |
|---|---|
| *Port*, next to *SSH server* | If the SSH server does not use 22 |
| *Also send the http preview through the tunnel* | If you use the [preview](options.md#preview) from the http server of the core. The port next to it is the one of its web page |
| *Proxy*, *Proxy user* | If you can only go out to the Internet through a proxy. Write it as `host:port` |

When the SSH server is the computer of the core, the core sees the connection as one of its own computer, so you do not
need to change `allowed_ips`. A connection with a tunnel saved by an older version is converted when Sancho starts.

The first time, Sancho shows the fingerprint of the SSH server. Go on only if it is the one that its administrator
gave you:

![The question about a server that Sancho does not know yet](../img/ssh-fingerprint.png)

If Sancho says later that the key of the server is not the one of the last time, ask before you go on.

Without a file in *Private key*, Sancho tries the keys `id_ed25519`, `id_ecdsa`, `id_rsa` and `id_dsa` of your
`.ssh` folder, with the password of the *SSH tunnel* tab as their passphrase, and then the password itself.

## Reconnect automatically

Turn on *Reconnect if the connection is lost* in *Tools → Preferences → Sancho → General*. By default it
tries every 30 seconds. *File → Terminate autoReconnect* stops it.

## If you type the wrong password too many times

A recent core blocks the logins for a while. Sancho says how long is left and, if it reconnects
automatically, waits until then. This needs a core with GUI protocol 42 or newer.

## Start the core with Sancho

If you want Sancho to start the core, choose its *Program* in *Core on this computer*, in the same
preferences page. By default Sancho closes that core when you exit. Leave it empty if the core already
runs on its own.
