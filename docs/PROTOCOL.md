# GUI protocol reference

[← Overview](OVERVIEW.md) · [Architecture](ARCHITECTURE.md) · [Classes](CLASSES.md) · [API](API.md) · [Development](DEVELOPMENT.md)

Every message between Sancho and the MLDonkey core, with its fields in order, for the protocols 16 to 45.

**Where this comes from.** There is no official specification. This page is taken from the code of Sancho that reads and
writes each message, and was compared with the code of the published core 3.2.2, without running it. Other versions of the
core can behave differently. What is only true for one of the two is said.

---

## 7.1 How to read this page

- The **number** of a message is its opcode. The same number means different things in each direction.
- The fields go one after another, in the order of the table, without names or separators. A reader that gets one of them
  wrong reads all the following ones wrong.
- *Not used* means that Sancho reads the field only to get to the next one.
- **Since** is the first protocol version that has the field. Empty means that it is in all the versions of this page.
- The version that counts is the one agreed in the connection (§7.2), not the one of the core.

## 7.2 Connection and flow

### 7.2.1 Log in

```mermaid
sequenceDiagram
    participant S as Sancho
    participant C as MLDonkey core

    Note over S,C: the connection opens
    S->>C: 0 highest version of Sancho (45)
    C-->>S: 0 highest version of the core
    Note over S,C: both use the lower one
    S->>C: 52 password and user
    S->>C: 64 wish for the sources (since 27)
    S->>C: 65 version of the core (since 30)
    S->>C: 69 users and groups (since 44)
    alt the login is right
        C-->>S: 20 each network
        C-->>S: 19 welcome text
        C-->>S: 1 options
        C-->>S: 36, 38 where each option goes (only administrators)
        C-->>S: 58 version of the core
        C-->>S: 61 users and groups
        C-->>S: 52, 15, 26, 48, 10 downloads, clients, servers, shared files, sources
        C-->>S: 19 last texts of the console
    else the login is wrong or locked
        C-->>S: 47 refused, with the seconds to wait (since 42)
        Note over S,C: the connection closes
    end
```

1. Sancho opens the TCP connection (port 4001 by default) and sends opcode 0 with the highest version that it knows, 45.
2. The core sends opcode 0 with its own highest version as soon as the connection opens: it does not wait for the one of
   Sancho. Both use **the lower of the two**.
3. Sancho sends, without waiting: the login (opcode 52), whether it wants the sources (64, since 27), the request for the
   version of the core (65, since 30) and for the users and groups (69, since 44).
4. If the login is right, the core sends its data. Sancho takes the first opcode 1 or 49 as a login that was accepted.
   If not, the core sends opcode 47 and closes the connection.

Before the login, the core only reads the opcodes 0, 5, 47, 52 and 64, and drops the others. The answers to 65 and 69 can come
at any point after the options.

From then on, both sides send messages at any time. The core does not send a change at once: it joins the changes of each
second (its option `update_gui_delay`) and sends them together, always in this order: downloads, users, clients, servers,
rooms, results, shared files, networks, and then what happened (9, 10, 50, 5, 18 and the texts about downloads). If
something changed several times, it comes once, as it is at that moment.

So most requests have no answer of their own: what changes comes with the other changes. These have one, and it comes at once:
65 (58), 68 (59), 57 (55), 58 (56) and the ones of users and groups.

The next diagrams only have the messages of each task. Others can come in between, in any order.

### 7.2.2 A request

Most of them work like this one, which pauses a download.

```mermaid
sequenceDiagram
    participant S as Sancho
    participant C as MLDonkey core

    S->>C: 23 pause the download
    alt the user can do it
        C-->>S: 52 the download, with its new state
    else nothing to change
        Note over S,C: no answer
    else not allowed, since 43
        C-->>S: 19 a text in the console
        C-->>S: 60 refused, with the reason
    else not allowed, before 43
        C-->>S: 19 only a text in the console
    end
```

For example, a download that is paused already, or is complete, cannot be paused: nothing comes.

### 7.2.3 A download

```mermaid
sequenceDiagram
    participant S as Sancho
    participant C as MLDonkey core

    S->>C: 8 link, or 50 search result
    C-->>S: 52 the new download
    loop while it downloads
        C-->>S: 46 downloaded and speed, or 52 if something else changed
        C-->>S: 15 a new client
        C-->>S: 10 that client is a source of the download
        C-->>S: 9 parts that the source has
    end
    C-->>S: 52 state 2, complete
    Note over C: tries to move the file to its folder, every 10 s
    C-->>S: 52 state 3, shared
```

- A source or its parts only count for Sancho if the client came before, and the core sends them in that order.
- State 2 can be missing, if the core moves the file in the same second. If its option `auto_commit` is off, the download
  stays in it until opcode 13.
- The shared file does not come by itself: it comes in opcode 48 after an opcode 49 from the GUI, or in the next login.
- Direct Connect sends neither 10 nor 9.

### 7.2.4 A search

```mermaid
sequenceDiagram
    participant S as Sancho
    participant C as MLDonkey core

    S->>C: 42 search, with a number that Sancho chooses
    loop for each result
        C-->>S: 4 the data of the result
        C-->>S: 5 number of the search and of the result
    end
    opt 60 seconds after the search
        C-->>S: 6 always 0
    end
    opt download one
        S->>C: 50 the result
        C-->>S: 52 the new download
    end
    S->>C: 53 closes the search
```

Sancho needs the data of a result (4) before its number (5). If they come the other way round, it drops the result. The
core sends them in this order: if several results come together, first all their 4 and then all their 5. It sends the 4 to
all the connected programs, and the 5 only to the one that searched. A result comes again if its data change.

### 7.2.5 Users and groups

Since protocol 44. These are the only requests with a number, which comes back in the answer.

```mermaid
sequenceDiagram
    participant S as Sancho
    participant C as MLDonkey core

    S->>C: 70 to 78 a change, with the number of the request
    C-->>S: 62 result of that request
    opt the result is 0 or 18 (done)
        C-->>S: 61 the whole list again
    end
```

The list also comes without a request, when something changed in another way. It only comes to who asked for it with
opcode 69.

### 7.2.6 What Sancho asks for from time to time

```mermaid
sequenceDiagram
    participant S as Sancho
    participant C as MLDonkey core

    loop with the Shares tab open
        S->>C: 49 uploads of the shared files
        C-->>S: 34 or 48 the files that changed
    end
    loop with the Transfers tab open
        S->>C: 57 who is downloading
        C-->>S: 55 numbers of the clients
        S->>C: 36 one of those clients
        C-->>S: 15 the client
    end
    loop for each network, since 41
        S->>C: 68 its statistics
        C-->>S: 59 the statistics
    end
```

How often is in §7.8. If the user may not see the uploads, 49, 57 and 58 get nothing, not even a refusal.

## 7.3 Data types

All the numbers are little-endian. Each message is `[int32 length][int16 opcode][fields]`, and the length counts the opcode
and the fields, not itself.

| Type | Bytes | Meaning |
|---|---|---|
| `int8` | 1 | number without sign, or a code |
| `bool` | 1 | `1` is true. Anything else is false |
| `int16` | 2 | number without sign |
| `int32` | 4 | number with sign. Identifiers are of this type |
| `int64` | 8 | number, for sizes and counters |
| `string` | 2 + n | `int16` length in bytes, and the text in UTF-8. If the length is `65535`, an `int32` follows with the real length |
| `float` | 2 + n | a `string` with the number as text, with a point: `12.5`. The core 3.2.2 writes two decimals but drops the first if it is zero, so 12.05 comes as `12.5` |
| `hash` | 16 | 16 bytes as they are. All zero means none |
| `ip` | 4 | the four numbers of an IPv4 address, in order |
| list of X | 2 + … | `int16` count, and then that many X |

Sancho never writes the long form of a `string`, except for the content of opcode 63.

## 7.4 Structures

Groups of fields that appear in several messages.

### 7.4.1 Address

| Field | Type | Since |
|---|---|---|
| is a name | `bool` | |
| address | `string` if it is a name, `ip` if not | |
| country | `int8`, index in the list of `Addr38` | 38 |
| blocked | `bool` | 34 |

The country goes before *blocked*, although it is newer. Some messages have only an **IP address**: the `ip`, and the country
since 38, without the first and the last field. If the address is a name, the country is always 0.

### 7.4.2 State of a host

For servers and clients.

| Field | Type | Since |
|---|---|---|
| state | `int8` | |
| rank in the queue | `int32`, only with states 5 and 9 | |
| download | `int32` identifier of a download, only with state 3 | 21 |

| State | Meaning | State | Meaning |
|---:|---|---:|---|
| 0 | not connected | 6 | new |
| 1 | connecting | 7 | removed: Sancho takes it out of its lists |
| 2 | connected, starting | 8 | blacklisted |
| 3 | connected, downloading | 9 | not connected, was in the queue |
| 4 | connected. An eDonkey server, with Low ID | 10 | eDonkey server connected with High ID. Since 22; before, it is 4 |
| 5 | connected, in the queue | | |

Rank 0 means that the place in the queue is not known. Direct Connect uses state 5 with rank 0 for any connected user.

### 7.4.3 Tag

A property with a name, such as the bitrate of a search result.

| Field | Type |
|---|---|
| name | `string` |
| type | `int8` |
| value | according to the type |

| Type | Value | Type | Value |
|---:|---|---:|---|
| 0 | `int32` without sign | 4 | `int16` |
| 1 | `int32` with sign | 5 | `int8` |
| 2 | `string` | 6 | two `int32` |
| 3 | IP address (§7.4.1) | | |

Sancho uses these names in search results: `length`, `time` or `seconds`; `codec`, `resolution` or `sampleRate`; `bitrate`;
`quality`; `availability`; `completesources`. It shows the others as they come.

### 7.4.4 Kind of a client

| Field | Type | Since |
|---|---|---|
| mode | `int8`: `1` indirect (behind a firewall), anything else direct | |
| **if it is direct** | | |
| address | IP address | |
| port | `int16` | |
| **if it is indirect** | | |
| name | `string` | |
| country of the name | `int8` | 38 |
| hash | `hash` | |
| address | IP address | 39 |
| port | `int16` | 39 |

### 7.4.5 Format of a file

`int8` type, and then:

| Type | Fields |
|---:|---|
| 1, generic | `string` extension, `string` kind |
| 2, AVI | `string` codec, `int32` width, `int32` height, `int32` frames per second, `int32` rate |
| 3, MP3 | `string` title, `string` artist, `string` album, `string` year, `string` comment, `int32` track, `int32` genre |
| 4, OGx (since 32) | list of streams: `int32` number, `int8` type, and a list of OGx tags |
| other | nothing |

An **OGx tag** is an `int8` type and its value. Sancho reads them to get to the next field and does not use them:

| Type | Value |
|---|---|
| 0 | `string` |
| 1, 2, 5, 7, 12, 13, 19, 20 | `int32` |
| 3, 4 | nothing |
| 6, 8, 9, 10, 14, 15, 16, 17 | `float` |
| 11 | list of: `int8` type, and a `float` if the type is 0, 1 or 2 |
| 18 | `int8` |

### 7.4.6 Search query

A tree. Each node is an `int8` type and its content:

| Type | Node | Content |
|---:|---|---|
| 0 | and | list of nodes |
| 1 | or | list of nodes |
| 2 | and not | two nodes: what it has, and what it does not have |
| 3 | module | `string` name, and one node |
| 4 | keywords | `string` label, `string` value |
| 5 / 6 | minimum / maximum size | the same, with the bytes as text |
| 7 | format | the same |
| 8 | media | the same |
| 9 / 10 / 11 / 12 | artist / title / album / bitrate of an MP3 | the same |
| 13 | hidden | list of nodes |

Sancho sends the types 0, 1, 2 and 4 to 12. The label is `Keyword` for the keywords and empty for the rest.

## 7.5 From the core to Sancho

The messages that Sancho ignores are in §7.5.10.

### 7.5.1 Connection and core

**0 — Protocol version**

| Field | Type | Since |
|---|---|---|
| highest version of the core | `int32` | |
| highest opcode that the core knows, from the core to the GUI | `int32` | 26 |
| highest opcode that the core knows, from the GUI to the core | `int32` | 26 |

The core 3.2.2 sends 60 and 68. Sancho reads the last two since 30 and does not use them.

**47 — Login refused.** `int32` seconds until the core accepts a login again, `0` if only the user or the password is
wrong. Since 42; empty before. See [Authentication](API.md#424-authentication).

**58 — Version of the core.** `string`. The answer to opcode 65.

**60 — Refused request.** Since 43. See [Refused requests](API.md#425-refused-requests).

**19 — Text of the console.** `string`. The answers to the commands, and the notices of the core. The answer to a command
starts with a line of hyphens and `Eval command: <command>`; the notices have no mark.

**51 — Clean.** List of `int32` clients and list of `int32` servers that are still valid. Sancho forgets the others. It comes
every 30 minutes.

**61, 62 — Users and groups.** Since 44. See [Users and groups](API.md#426-users-and-groups).

### 7.5.2 Options

**1 — Values of the options.** List of:

| Field | Type |
|---|---|
| name | `string` |
| value | `string`, also for numbers and booleans |

**36 — An option of a section**, and **38 — an option of a plugin.** They say where an option goes in the preferences.
Both have the same fields, and the core only sends them to administrators. In 38, the names of the options of a network
have a prefix, such as `BT-`:

| Field | Type | Since |
|---|---|---|
| section or plugin | `string` | |
| description | `string` | |
| name of the option | `string` | |
| type | `string`. Before 17, `int8`: `1` yes or no, `2` file, other text | |
| help | `string` | 17 |
| value | `string` | 17 |
| default value | `string` | 17 |
| advanced | `bool` | 17 |
| availability | `int8`: `0` the option can be used, `1` it is for a network that this core does not include, any other value: it cannot be used for another reason | 45 |

Sancho knows the types `String`, `Int`, `Integer`, `Bool`, `Float`, `Int64`, `Ip`, `Addr`, `Md4`, `Sha1`, `Ip List`, `Int
List` and `String List`, without regard to case. It treats any other as text. It ignores the message if the option did not
come in opcode 1 before. An option that cannot be used is shown disabled, with the reason, and Sancho never sends a change of it.

### 7.5.3 Networks and statistics

**20 — Network**

| Field | Type | Since |
|---|---|---|
| network | `int32` identifier. All the other messages use it | |
| name | `string` | |
| enabled | `bool` | |
| configuration file | `string` | |
| uploaded | `int64` bytes | |
| downloaded | `int64` bytes | |
| connected servers | `int32` | 18 |
| what it has | list of `int16` | 18 |

| What it has | Meaning | What it has | Meaning |
|---:|---|---:|---|
| 0 | servers | 4 | searches |
| 1 | rooms | 5 | chat |
| 2 | downloads from several networks | 6 | supernodes |
| 3 | virtual: Sancho does not show it | 7 | uploads |
| | | 65535 | statistics (opcode 59). Sancho does not use it |

The identifiers are not fixed, so Sancho recognizes a network by its name: `Donkey`, `BitTorrent`, `Fasttrack`,
`Soulseek`, `Overnet`, `Gnutella`, `Gnutella2` or `G2`, `Direct Connect`, `Open Napster` or `OpenNapster`, `MultiNet` and
`FileTP`. The core 3.2.2 has `Donkey`, `BitTorrent`, `Direct Connect`, `Gnutella`, `G2`, `FileTP`, `Fasttrack` if it was
compiled with it, and a virtual one, `Global Shares`. In it, the traffic of a network is 0 except for Donkey and
BitTorrent.

**49 — General statistics.** The core sends it every second.

| Field | Type | Since |
|---|---|---|
| uploaded | `int64` bytes | |
| downloaded | `int64` bytes | |
| size of the shared files | `int64` bytes. Always 0 in the core 3.2.2 | |
| shared files | `int32` | |
| upload, TCP | `int32` bytes per second | |
| download, TCP | `int32` bytes per second | |
| upload, UDP | `int32` bytes per second | |
| download, UDP | `int32` bytes per second | |
| active downloads | `int32` | |
| complete downloads | `int32` | |
| networks, also the disabled ones | list of `int32` network. Since 18 each one also has `int32` connected servers | |

**59 — Statistics of a network.** Since 41, as the answer to opcode 68. The list is empty if the network has none.

| Field | Type |
|---|---|
| network | `int32` |
| tables | list of: `string` name, `int32` seconds that it covers, list of rows |

Each row, usually one for each client program:

| Field | Type |
|---|---|
| long name | `string` |
| short name | `string` |
| seen | `int32` |
| banned | `int32` |
| file requests | `int32` |
| downloaded | `int64` bytes |
| uploaded | `int64` bytes |

### 7.5.4 Downloads

**52 — A download**, new or with changes, and **53 — all the downloads**, which is a list of the same. 53 replaces everything
that Sancho had; the core only sends it as the answer to opcode 45, which Sancho never sends.

| Field | Type | Since |
|---|---|---|
| download | `int32` identifier | |
| network | `int32` | |
| names | list of `string`: the ones that other users give it | |
| hash | `hash` | |
| size | `int64` bytes. `int32` without sign before 25 | |
| downloaded | `int64` bytes. `int32` without sign before 25 | |
| sources | `int32` | |
| active sources | `int32` | |
| state | `int8`. With state 6, a `string` with the reason follows | |
| parts | `string`, one character for each part | |
| availability | `string`. Since 18, list of: `int32` network and `string` | |
| speed | `float` bytes per second | |
| age of the parts | list of `int32` seconds. Before 24, list of `string` with the Unix time | |
| age | `int32` seconds. Before 24, `string` with the Unix time of the start | |
| format | structure of §7.4.5 | |
| name | `string`: the one that it has in the core | |
| last time seen complete | `int32` seconds ago. `8640000` is never | |
| priority | `int32` with sign, `0` is normal | |
| comment | `string`. Sancho only reads it since 24 | 22 |
| identifiers | list of `string`: `urn:ed2k:…`, `urn:btih:…` and others | 31 |
| files inside | list of: `string` name, `int64` bytes, and since 41 `string` format | 36 |
| format, as text | `string` | 41 |
| comments of other users | list of: IP address, `string` name, `int8` rating, `string` comment | 41 |
| owner | `string` user | 41 |
| group | `string` | 41 |

| State | Meaning | State | Meaning |
|---:|---|---:|---|
| 0 | downloading | 4 | cancelled |
| 1 | paused | 5 | new |
| 2 | complete, not saved yet | 6 | aborted |
| 3 | shared | 7 | queued |

- **Parts:** `0` has nothing, `1` is partly downloaded, `2` is downloaded but not verified yet, and `3` is verified. Empty
  if the core does not know.
- **Availability:** the number of each character is how many sources have that part, 200 at most.
- **Sources:** for eDonkey, all the known ones, and the ones in the active queues. For BitTorrent, all the peers, and the ones
  that are sending now. For FileTP, the same number twice. For Direct Connect and Gnutella, 0 and 0.
- **Age of a part:** seconds since a source with that part was seen; 0 if it is verified. With Direct Connect and Gnutella
  it has no meaning.
- **Last time seen complete:** the oldest age of the missing parts. `8640000`, 100 days, is also for anything older. Direct
  Connect and Gnutella always send 0.
- **Identifiers:** the prefixes of the core 3.2.2 are `urn:ed2k:`, `urn:btih:`, `urn:sha1:`, `urn:bitprint:`,
  `urn:tree:tiger:`, `urn:sig2dat:`, `urn:md5:` and `urn:filetp:`. A shared file of BitTorrent has its `urn:btih:` also as
  `urn:sha1:`: it is not the SHA-1 of the file.

**46 — Progress of a download**

| Field | Type |
|---|---|
| download | `int32` |
| downloaded | `int64` bytes. `int32` before 25 |
| speed | `float` |
| last time seen complete | `int32` |

**10 — New source**, and **50 — source removed.** `int32` download, `int32` client.

**9 — Parts that a source has.** `int32` download, `int32` client, `string` with one character for each part: `1` has it,
`0` does not. For FileTP and Gnutella, `1` means that it has something of that part. Sancho also knows a `2`, which the
core 3.2.2 never sends. The core only sends it when it learns the parts, not when Sancho connects, and it can come before the source
(10). So Sancho keeps it for each client and download, also while it does not have the client, until a *clean* (51) without it.

### 7.5.5 Clients

The users of each network: sources, uploads and friends.

**15 — A client**

| Field | Type | Since |
|---|---|---|
| client | `int32` identifier | |
| network | `int32` | |
| kind | structure of §7.4.4 | |
| state | structure of §7.4.2 | |
| type | `int8`: `0` source, `1` friend, `2` contact | |
| tags | list of tags | |
| name | `string` | |
| rating | `int32` | |
| chat port | `int32`, only before 19 | |
| program | `string` | 19 |
| downloaded | `int64` bytes | 19 |
| uploaded | `int64` bytes | 19 |
| file that it is downloading from you | `string`, empty if none | 19 |
| time connected | `int32` seconds. Before 24, the Unix time of the start minus 1,000,000,000 | 20 |
| eMule mod | `string` | 21 |
| version of the program | `string`. Sancho writes it after the program | 33 |
| identity check | `int8`: `0` failed, `1` passed, `2` unknown | 35 |

The traffic is the one of the current session. A huge time connected means that it is not connected. BitTorrent always sends
the name of the torrent as the file that it is downloading from you, even if nothing is being sent.

**16 — State of a client.** `int32` client, and the structure of §7.4.2.

**18 — A file of a client.** `int32` client, `string` folder, `int32` search result. The result comes in opcode 4. The
folder is always empty for eDonkey.

**55 — Who is downloading**, and **56 — who is waiting.** List of `int32` client. Sancho then asks for each one with
opcode 36.

**27 — Private message.** `int32` client, `string` text.

### 7.5.6 Servers

**26 — A server**

| Field | Type | Since |
|---|---|---|
| server | `int32` identifier | |
| network | `int32` | |
| address | structure of §7.4.1 | |
| port | `int16` | |
| score | `int32` | |
| tags | list of tags | |
| users | `int64`. `int32` before 28 | |
| files | `int64`. `int32` before 28 | |
| state | structure of §7.4.2 | |
| name | `string`. If it is not known, empty or `<unknown>`, according to the network | |
| description | `string` | |
| preferred | `bool` | 29 |
| version | `string` | 40 |
| maximum users | `int64` | 40 |
| users with low ID | `int64` | 40 |
| soft limit | `int64` | 40 |
| hard limit | `int64` | 40 |
| ping | `int32` milliseconds | 40 |

**13 — State of a server.** `int32` server, and the structure of §7.4.2.

**12 — A user of a server.** `int32` server, `int32` user.

**21 — A user**

| Field | Type |
|---|---|
| user | `int32` identifier |
| hash | `hash` |
| name | `string` |
| address | IP address |
| port | `int16` |
| tags | list of tags |
| server | `int32` |

### 7.5.7 Searches

**5 — A result of a search.** `int32` search, `int32` result. The data of the result comes in opcode 4.

**4 — A result**

| Field | Type | Since |
|---|---|---|
| result | `int32` identifier | |
| network | `int32` | |
| names | list of `string` | |
| hash | `hash`, only before 27. All zero in the core 3.2.2 | |
| identifiers | list of `string`, as in opcode 52 | 27 |
| size | `int64` bytes. `int32` without sign before 25 | |
| format | `string` | |
| type | `string` | |
| tags | list of tags | |
| comment | `string` | |
| already downloaded | `bool` | |
| age | `int32` seconds since the core found it. Not used | 27 |

**6 — Waiting.** `int32` search, `int32`. The core 3.2.2 sends it once, 60 seconds after
each search, and it is always 0.

### 7.5.8 Shared files

**48 — A shared file**

| Field | Type | Since |
|---|---|---|
| file | `int32` identifier | |
| network | `int32` | |
| name | `string`. With its folder only if eDonkey has not calculated its hash yet | |
| size | `int64` bytes. `int32` without sign before 25 | |
| uploaded | `int64` bytes | |
| requests | `int32` | |
| hash | `hash`, only before 31 | |
| identifiers | list of `string` | 31 |
| files inside | list of: `string` name, `int64` bytes, and since 41 `string` format | 37 |
| format, as text | `string` | 41 |

**34 — Upload of a shared file.** `int32` file, `int64` bytes uploaded, `int32` requests.

**35 — No longer shared.** `int32` file. The core 3.2.2 never sends it.

### 7.5.9 Rooms

No network of the core 3.2.2 has rooms. It only sends a closed room with number 0 and network 0, `Default Room`, after the
login.

**31 — A room.** `int32` room, `int32` network, `string` name, `int8` state (`0` open, `1` closed, `2` paused), `int32` users.

**24 — A user enters**, and **32 — a user leaves.** `int32` room, `int32` user.

**23 — A message in a room**

| Field | Type |
|---|---|
| room | `int32` |
| kind | `int8`: `0` from the server, `1` public, `2` private |
| from | `int32` user, only if it is not from the server |
| text | `string` |

### 7.5.10 Messages that Sancho ignores

| Opcode | Content | When the core 3.2.2 sends it |
|---:|---|---|
| 3 | search forms, list of: `string` name, query (§7.4.6) | after the login |
| 11 | `int32` server, `int64` users, `int64` files (`int32` before 28) | never |
| 17 | `int32` client, `int8` type | never |
| 28 | list of servers, each one as in opcode 26 | as the answer to opcode 44 |
| 54 | complete downloads that are not saved yet, list as in 53 | as the answer to opcode 46 |
| 57 | a search: `int32` number of the core, `string` query, `int32` maximum results, `int8` where, `int32` network | as the answer to opcodes 59 and 60 |

7, 8, 14, 22, 25, 29, 30, 33, 37 and 39 to 45 are older forms of other messages, for protocols before 16. Opcode 2 does
not exist.

## 7.6 From Sancho to the core

*Nothing* means that the message only has its number.

### 7.6.1 Connection and core

| Opcode | What it does | Fields | Since |
|---:|---|---|---|
| 0 | says the highest version | `int32` version | |
| 52 | logs in | `string` password, `string` user. They travel in clear | |
| 64 | whether it wants the sources | `bool` | 27 |
| 65 | asks for the version of the core | nothing | 30 |
| 47 | turns extensions on or off | list of: `int32` extension, `bool` on. Sancho only sends extension 1, in the mode that asks for the changes instead of waiting for them. The core then sends no options (1, 36, 38) | |
| 29 | runs a command of the console | `string` command (§7.7) | |
| 28 | changes an option | `string` name, `string` value | |
| 3 | closes the core | nothing | |
| 69–78 | users and groups | see [Users and groups](API.md#426-users-and-groups) | 44 |

### 7.6.2 Networks

| Opcode | What it does | Fields | Since |
|---:|---|---|---|
| 40 | enables or disables a network | `int32` network, `bool` | |
| 68 | asks for the statistics of a network | `int32` network. The answer is opcode 59 | 41 |
| 63 | sends something that only one network understands | `int32` network, and a `string` in its long form with the content | 26 |

Sancho uses 63 only with BitTorrent. The content starts with an `int16`:

| Content | Fields |
|---|---|
| `0`, a `.torrent` file | the bytes of the file, as they are |
| `1`, create a torrent of a shared file | `int32` shared file, `string` tracker, `string` comment |

### 7.6.3 Downloads

| Opcode | What it does | Fields | Since |
|---:|---|---|---|
| 8 | downloads a link | `string` link: ed2k, magnet, sig2dat, or the `http` address of a `.torrent` | |
| 50 | downloads a search result | list of `string` names, `int32` result, `bool` also if it was downloaded already. The core 3.2.2 ignores the names and the `bool` | |
| 23 | pauses or resumes | `int32` download, `bool` resume | |
| 11 | cancels | `int32` download | |
| 13 | saves a complete download with a name | `int32` download, `string` name | |
| 56 | renames | `int32` download, `string` name | 20 |
| 51 | changes the priority | `int32` download, `int32` priority. Sancho uses -20, -10, 0, 10 and 20, or any other number | |
| 20 | connects to all its sources | `int32` download | |
| 24 | checks the parts again | `int32` download | |
| 26 | changes the MP3 tags | `int32` download, `string` title, `string` artist, `string` album, `string` year, `string` comment, `int32` track, `int32` genre | |
| 30 | previews | `int32` download. The core opens the player, in its computer | |
| 37 | asks for a download | `int32` download. The answer is opcode 52 | |
| 34 | asks for its sources | `int32` download | |

### 7.6.4 Clients and friends

| Opcode | What it does | Fields | Since |
|---:|---|---|---|
| 36 | asks for a client | `int32` client. The answer is opcode 15 | |
| 33 | asks for its files | `int32` client. They come in opcodes 18 and 4. Only the ones that the core knows already | |
| 61 / 62 | connects / disconnects | `int32` client | 23 |
| 14 | makes a friend of a client | `int32` client | |
| 15 | makes a friend of a user of a server | `int32` user. Only eDonkey | |
| 16 | removes a friend | `int32` client | |
| 17 | removes all the friends | nothing | |
| 43 | sends a private message | `int32` client, `string` text | |
| 57 | asks who is downloading | nothing. The answer is opcode 55 | 23 |
| 58 | asks who is waiting | nothing. The answer is opcode 56 | 23 |

### 7.6.5 Servers

| Opcode | What it does | Fields | Since |
|---:|---|---|---|
| 21 / 22 | connects / disconnects | `int32` server | |
| 9 | removes | `int32` server | |
| 54 | adds, and connects | `int32` network, `ip` address, `int16` port | |
| 1 | connects to more servers | nothing | |
| 2 | removes the old ones | nothing | |
| 32 | asks for its users | `int32` server. They come in opcodes 12 and 21. Only the ones that the core knows already | |
| 66 | renames | `int32` server, `string` name | 32 |
| 67 | sets whether it is preferred | `int32` server, `bool` | 32 |

### 7.6.6 Searches

**42 — Search**

| Field | Type |
|---|---|
| search | `int32` number, which Sancho chooses. The results come with it. Opcodes 57 and 60 use another number, of the core |
| query | structure of §7.4.6 |
| maximum results | `int32`. Only eDonkey uses it |
| where | `int8`: `0` local, `1` normal, `2` subscription |
| network | `int32`, `0` for all |

BitTorrent and FileTP do not search. Direct Connect asks its hubs whatever *where* says, and a local search finds nothing
in eDonkey and Gnutella.

| Opcode | What it does | Fields |
|---:|---|---|
| 4 | asks for more results | nothing |
| 53 | closes a search | `int32` search, `bool` `1` to delete it from the core, `0` to keep it. Sancho always sends `1` |

### 7.6.7 Shared files and rooms

| Opcode | What it does | Fields |
|---:|---|---|
| 49 | asks for the uploads of the shared files | nothing. The files that changed since the last time come in opcode 34, or in 48 if they are new or of BitTorrent or Direct Connect. The first time after the login, all of them |
| 48 | opens or closes a room | `int32` room, `int8` state: `0` open, `1` closed, `2` paused |
| 39 | writes in a room | `int32` room, `int8` `1` (public), `int32` `0`, `string` text. With `2` (private) and room 0, the number is the client who gets it, as in opcode 43 |

### 7.6.8 Messages that Sancho never sends

The core 3.2.2 understands them too.

| Opcode | What it does | Fields |
|---:|---|---|
| 5, 6, 7 | old login, search and download | |
| 10 | changes several options and saves them | list of: `string` name, `string` value |
| 12, 19 | asks a server for its users | `int32` server |
| 18 | finds a user in the connected servers | `string` |
| 25 | reads the format of a download again. The answer is opcode 52 | `int32` download |
| 27 | the same as 53 with `1` | `int32` search |
| 31 | the same as 61 | `int32` client |
| 35 | asks for a server. The answer is opcode 26 | `int32` server |
| 38 | asks for a user. The answer is opcode 21 | `int32` user |
| 41 | asks for the files of a user. No network of 3.2.2 does it | `int32` user |
| 44, 45, 46 | ask for the servers, the downloads, and the complete downloads. The answers are 28, 53 and 54 | nothing |
| 55 | changes the version of some messages | list of: `int16` opcode, `bool` from the GUI, `int32` version |
| 59 | asks for your searches. The answer is one opcode 57 for each one | nothing |
| 60 | asks for a search again. The answer is opcode 57 and its results | `int32` search, with the number of the core |

## 7.7 Commands of the console

Some actions have no message, so Sancho sends the command that a user would type (opcode 29). The answer is only a text,
in opcode 19.

| Command | For |
|---|---|
| `share <priority> "<folder>" <strategy>`, `unshare "<folder>"` | shared folders |
| `reshare` | look for changes in the shared folders |
| `http <address>` | download from an `http`, `ftp` or `ssh` address |
| `mirror <download> <address>` | add an address to one of those downloads |
| `comment <hash> "<text>"` | comment of a download |
| `rename <download> "<name>"` | before 20, instead of opcode 56 |
| `chown "<user>" <download>`, `chgrp "<group>" <download>` | owner and group of a download, since 41 |
| `set_brothers <download> <download>…` | relate downloads |
| `n <address> <port>` | add an eDonkey server |
| `urladd <kind> <address>` | list of servers of a web site; the kind is `server.met` or `ocl` |
| `bs <address>` | add the address of a server to the blacklist |
| `preferred <true or false> <address>` | before 32, instead of opcode 67 |
| `afr <address> <port>` | add a friend by address |

After the ones that change a download, Sancho asks for it again with opcode 37. The buttons of the *Console* tab send the
commands that the user sets: by default `cs`, `version`, `??`, `log` and `sysinfo`. The *Status* tab sends
`runinfo`, `diskinfo` and `portinfo`, and its *Show core details* sends `sysinfo`. The first time that the user writes in the
console, Sancho sends `longhelp`, to propose the commands. Sancho knows each answer because it starts with `Eval command: ` and
the command, and does not show it in the console.

The answer to `longhelp` has a title for each section, which starts with spaces and ends with a colon, and a line for each
command, which starts with its name: `share <priority> <dir> [<strategy>] :` and the help. A help can go on in more lines, which
start with a tab, and some do not have the colon.

## 7.8 What Sancho asks for on its own

| What | When |
|---|---|
| 49, uploads | every 5 seconds, with the *Shares* tab open |
| 57, who downloads | every 5 seconds, with the *Transfers*, *Shares* or *Status* tab open |
| 58, who waits | every 5 seconds, with the *Transfers* tab open |
| 68, statistics of each network | when it appears, and every 10 minutes |
| 37, each active download | every 5 minutes |
| 36, each client | when it comes in opcode 55 or 56 |
| 29, `runinfo` and `diskinfo` | when the *Status* tab opens; `diskinfo` again every 5 minutes while it is open |
| 29, `portinfo` | when the page of the ports opens |

The times are the default values of the preferences `pollDelay`, `statsDelay` and `requestFileInfoDelay`. The first three
rows can also be turned off.

## 7.9 Changes of each version

The version in which the core changed each thing.

| Version | What changes |
|---:|---|
| 17 | options with their type as text, help, value and default value (36, 38) |
| 18 | availability by network (52); connected servers and what each network has (20, 49) |
| 19 | program, traffic and file of a client (15) |
| 20 | time connected (15); rename a download (56) |
| 21 | the download of a client (§7.4.2); eMule mod (15) |
| 22 | comment of a download (52); connected with High ID (§7.4.2) |
| 23 | connect to a client (61, 62); ask who downloads and who waits (57, 58) |
| 24 | ages as numbers (52); time connected as a duration (15) |
| 25 | sizes of 64 bits (4, 46, 48, 52) |
| 26 | highest opcodes (0); `.torrent` files sent by the GUI (63) |
| 27 | identifiers and age of a result (4); wish for the sources (64) |
| 28 | users and files of a server with 64 bits (26) |
| 29 | preferred servers (26) |
| 30 | version of the core (58, 65) |
| 31 | identifiers of downloads and shared files (48, 52) |
| 32 | OGx format (§7.4.5); rename a server and set it as preferred (66, 67) |
| 33 | version of the program of a client (15) |
| 34 | blocked addresses (§7.4.1) |
| 35 | identity check of a client (15) |
| 36 | files inside a download (52) |
| 37 | files inside a shared file (48) |
| 38 | country of an address (§7.4.1) |
| 39 | address of the indirect clients (§7.4.4) |
| 40 | version, limits and ping of a server (26) |
| 41 | format, comments, owner and group (48, 52); statistics of a network (59, 68) |
| 42 | seconds of a locked login (47) |
| 43 | refused requests (60) |
| 44 | users and groups (61, 62, 69–78) |
| 45 | if an option can be used in this core (36, 38) |

## 7.10 Where it is in the code

| What | Where (`sancho.model.mldonkey`) |
|---|---|
| which class reads each opcode | `MLDonkeyCore.processMessage` (`sancho.core`) |
| which class reads each version | `CollectionFactory` and `utility.UtilityFactory` |
| types | `utility.MessageBuffer` (reads) and `utility.MessageEncoder` (writes) |
| downloads | `File`, `File18` … `File41` |
| clients | `Client`, `Client19` … `Client35`; `utility.Kind`, `Kind39` |
| servers | `Server`, `Server28` … `Server40` |
| shared files | `SharedFile`, `SharedFile25` … `SharedFile41` |
| results | `Result`, `Result25`, `Result27` |
| networks and statistics | `Network`, `Network18`, `Network41`; `ClientStats`, `ClientStats18` |
| addresses, states, tags, formats, queries | `utility.Addr`, `HostState`, `Tag`, `Format`, `Query` |
| values of the codes | `enums` |

`utility.OpCodes` has names for the opcodes, which the code does not use: it has the numbers.
