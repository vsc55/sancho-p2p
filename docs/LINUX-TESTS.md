# Test Sancho in Linux

[← Overview](OVERVIEW.md) · [Development](DEVELOPMENT.md)

These tests make the `.deb` and the `.rpm`, install them in clean systems, open Sancho and remove it. Everything is done in Docker
containers, so nothing is installed in the computer, and a Linux desktop is not needed. They are in
[`tools/linux-test/`](../tools/linux-test/).

Run them before a release, and after changing `tools/build-app.ps1`, `packaging/linux/` or the version of SWT. The workflows of
GitHub make the packages, but do not open them: that is how the package of 0.9.19 was published without being able to start.

## What you need

- A computer with Docker, Intel or AMD of 64 bits. They were prepared with Docker 26.1 in Debian 13. In Windows they should also work
  from Git Bash with Docker Desktop, but that has not been tested.
- Internet, to download the images of the systems and the libraries.
- About 5 GB of free disk and 1 GB of free memory.

## Run them

```bash
bash tools/linux-test/run.sh package     # compile and make the .deb and the .rpm
bash tools/linux-test/run.sh install     # test them in Debian 13, Debian 12, Ubuntu 22.04 and Fedora
bash tools/linux-test/run.sh clean       # delete what the tests created in Docker
```

`install` also takes the systems to use, which are the names of their Docker images: `run.sh install debian:13 ubuntu:24.04`.

It is slow the first time. In Debian 13, `install` needed about 8 minutes with one processor, because an empty system has to download
about 500 packages with GTK and WebKitGTK. To finish sooner, run it in two terminals with different systems, if the computer has the
memory: each one needs less than 700 MB (`MEMORY=700m bash tools/linux-test/run.sh install debian:12`).

If Docker is in another computer, copy the repository there. This sends the last commit, without the changes that are not in it:

```bash
git archive HEAD | ssh user@server 'mkdir -p sancho-test && tar -x -C sancho-test'
ssh user@server 'cd sancho-test && bash tools/linux-test/run.sh package && bash tools/linux-test/run.sh install'
scp -r user@server:sancho-test/target/linux-test .
```

## How it works

```mermaid
flowchart TD
  source[Source of Sancho] --> build["Container with JDK 25, Maven and PowerShell<br>package.sh"]
  build --> packages[".deb and .rpm<br>target/linux-test"]
  packages --> d13[debian:13]
  packages --> d12[debian:12]
  packages --> u22[ubuntu:22.04]
  packages --> fedora[fedora:latest]
  d13 & d12 & u22 & fedora --> steps["install.sh<br>install, open, check, remove"]
  steps --> results["Results and picture of the window<br>target/linux-test/system"]
```

| File | What it does |
|---|---|
| `run.sh` | The only one that you run. Starts the containers |
| `Dockerfile.build` | The system that makes the packages, like the one of `release.yml` |
| `package.sh` | In that container: compiles a copy of the source and runs `tools/build-app.ps1` |
| `install.sh` | In each clean system: installs the package, runs `open.sh` and removes the package |
| `open.sh` | Opens Sancho as a normal user, in a screen that is not seen (Xvfb, with the window manager Openbox), for 25 seconds |

`install.sh` installs Sancho before the tools of the test. In the other order, they could bring a library that the package forgets
to ask for, and the test would not see it.

## The results

Each check has a line with `OK` or `FAIL`, and the script ends with an error if any fails:

- The package installs, has its entry in the menu, and leaves nothing in `/opt/sancho` when it is removed.
- Sancho is still running after 25 seconds.
- The password is encrypted in `sancho.pref`, and only the user can read `sancho.key`.
- The copy of the settings in `backup` is exact.

Each system has a folder in `target/linux-test/`:

| File | Contents |
|---|---|
| `screen.png` | The screen with Sancho open. Look at it: the checks do not see if a text cannot be read |
| `output.txt` | What Sancho wrote |
| `install.log`, `remove.log` | What `apt` or `dnf` wrote |

Without a core, the right window is the one that says that there is no connection. These lines in `output.txt` are normal, because
the container has no desktop: `SessionManagerDBus: Failed to connect` and `Could not load a pixbuf`.

## With a real core

```bash
export SANCHO_HOST=192.0.2.10 SANCHO_PORT=4001 SANCHO_USER=test
read -rs SANCHO_PASSWORD && export SANCHO_PASSWORD     # so that it is not saved in the history of the shell
bash tools/linux-test/run.sh install debian:13
```

- Use a core for tests, with a user that is not an administrator. Sancho only connects and is closed after 25 seconds.
- The option `allowed_ips` of the core has to include the address that it sees. If the core is in the same computer as the
  containers, that is usually one of the networks of Docker. With `NETWORK=host` before the command, the container uses the network
  of the computer, and so its address.
- After several wrong passwords, the core can refuse that address for a time.

## Options

| Variable | Default | What it is |
|---|---|---|
| `MEMORY` | `1g` | Most memory for each container. Each `run.sh` has only one at a time |
| `CPUS` | `1` | Most processors for each container |
| `NETWORK` | The one of Docker | Network of the containers of `install` |
| `SANCHO_HOST`, `SANCHO_PORT`, `SANCHO_USER`, `SANCHO_PASSWORD` | No core | Connection that Sancho opens |
| `SANCHO_LANGUAGE` | `en` | Language of Sancho, for example `es_ES` |

On a computer that others use too: all the containers, the image and the volume are called `sancho-linux-…`, no port is published, and
`clean` only deletes those. The images of the systems (`debian:13`…) stay, because others may be using them.

## If something fails

| What you see | Why |
|---|---|
| `package` stays for minutes in `jpackage --type deb` | `fakeroot` closes all the files that the container could open, and Docker may allow a thousand million. That is why `run.sh` starts them with `--ulimit nofile=1024:4096`. If you use another command, add it |
| `LinkageError` in `output.txt`, and Sancho does not start | A Java option that is not valid in Linux. It happened with `-Duser.dir=$ROOTDIR`: `build-app.ps1` only uses it in Windows now |
| `install` fails with a library that cannot be installed | jpackage takes the dependencies from the system that makes the package. The ones of the `.deb` are in `packaging/linux/control` |
| The `.deb` fails with `xdg-desktop-menu` | Debian and Ubuntu without a desktop do not have `/usr/share/desktop-directories`. `packaging/linux/postinst` makes it |
| «The core refused the connection» in the picture | The address is not in `allowed_ips` of the core |

## What they do not test

- The tray icon and the notices of the system, which need a real desktop.
- The links and `.torrent` files opened from a web browser.
- Wayland: the screen of the tests is X11.
- Computers with ARM processors.
- Each window and tab: only the first one is opened. Before 0.9.20 all of them were also checked in Debian 13 with a simulated core,
  with a program that is not in the repository.
