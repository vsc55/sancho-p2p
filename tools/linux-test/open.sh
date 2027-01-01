#!/bin/bash
# As a normal user: opens the installed Sancho in a virtual screen for 25 seconds and takes a picture.
# Without SANCHO_HOST there is no core, and the window that says so is the right result.
export DISPLAY=:9 LANG=C.UTF-8 NO_AT_BRIDGE=1
failures=0
check() { if [ "$1" = 0 ]; then echo "OK   $2"; else echo "FAIL $2"; failures=$((failures + 1)); fi; }

cd "$HOME"
Xvfb :9 -nolisten tcp -screen 0 1280x860x24 >/dev/null 2>&1 &
sleep 2
openbox >/dev/null 2>&1 &
mkdir -p .sancho
cat > .sancho/sancho.pref <<P
initialized=true
splashScreen=false
versionCheck=false
autoReconnect=false
windowBounds=40,40,1160,760
locale=${SANCHO_LANGUAGE:-en}
hm_0_description=Test
hm_0_hostname=${SANCHO_HOST:-127.0.0.1}
hm_0_port=${SANCHO_PORT:-4001}
hm_0_username=${SANCHO_USER:-admin}
hm_0_password=${SANCHO_PASSWORD:-example}
P
cp .sancho/sancho.pref before.pref

/opt/sancho/bin/sancho > output.txt 2>&1 &
sancho=$!
for second in $(seq 25); do sleep 1; kill -0 $sancho 2>/dev/null || break; done
kill -0 $sancho 2>/dev/null
check $? "running after $second seconds"
import -silent -window root /out/screen.png
echo "     windows: $(xdotool search --onlyvisible --name . getwindowname %@ 2>/dev/null | sort -u | paste -sd, )"
kill $sancho 2>/dev/null
wait $sancho 2>/dev/null

grep -q '^hm_0_password={aes}' .sancho/sancho.pref
check $? "password encrypted"
[ "$(stat -c %a .sancho/sancho.key)" = 600 ]
check $? "key only for the user"
cmp -s before.pref .sancho/backup/*.pref
check $? "exact copy of the settings"
cp output.txt /out/
exit $failures
