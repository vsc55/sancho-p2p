#!/bin/bash
# In a clean system: installs the package as the guide says, opens Sancho as a normal user and removes it.
# /packages has the packages, /kit this folder and /out is for the results.
export DEBIAN_FRONTEND=noninteractive
failures=0
check() { if [ "$1" = 0 ]; then echo "OK   $2"; else echo "FAIL $2"; failures=$((failures + 1)); fi; }

if command -v apt-get >/dev/null; then
  cp /packages/*.deb /tmp/sancho.deb
  apt-get update -qq >/dev/null 2>&1
  apt-get install -y /tmp/sancho.deb >/tmp/install.log 2>&1
  check $? "install"
  # The tools of the test go after, so that they do not hide a dependency that the package does not have.
  apt-get install -y -qq --no-install-recommends xvfb openbox imagemagick xdotool procps fonts-dejavu-core >/dev/null 2>&1
  check $? "tools of the test"
else
  dnf install -y -q /packages/*.rpm >/tmp/install.log 2>&1
  check $? "install"
  dnf install -y -q xorg-x11-server-Xvfb openbox ImageMagick xdotool procps-ng dejavu-sans-fonts util-linux diffutils >/dev/null 2>&1
  check $? "tools of the test"
fi
# In Fedora, the entry is in the folder of /usr/local.
ls /usr/share/applications /usr/local/share/applications 2>/dev/null | grep -q "sancho.*\.desktop"
check $? "entry in the menu"

useradd -m tester
su tester -w SANCHO_HOST,SANCHO_PORT,SANCHO_USER,SANCHO_PASSWORD,SANCHO_LANGUAGE -c "bash /kit/open.sh"
failures=$((failures + $?))

if command -v apt-get >/dev/null; then apt-get remove -y sancho >/tmp/remove.log 2>&1; else dnf remove -y -q sancho >/tmp/remove.log 2>&1; fi
check $? "remove"
[ ! -e /opt/sancho ]
check $? "nothing left in /opt/sancho"

cp /tmp/install.log /tmp/remove.log /out/
chown -R "$OWNER" /out
echo "$failures failures"
[ "$failures" = 0 ]
