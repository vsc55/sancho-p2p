#!/bin/bash
# In the container of Dockerfile.build: compiles a copy of the source and makes the packages.
# /src is the repository, only for reading, and /out the folder for the results.
set -e
mkdir /work
tar -C /src --exclude=./target --exclude=./.git --exclude=./site -cf - . | tar -C /work -xf -
cd /work
for type in "$@"; do
  pwsh -NoProfile -File tools/build-app.ps1 -Type "$type"
done
rm -f /out/*.deb /out/*.rpm
cp target/dist/*.deb target/dist/*.rpm /out/ 2>/dev/null || true
for package in /out/*.deb; do [ -f "$package" ] && echo "$(basename "$package"): $(dpkg-deb -f "$package" Depends)"; done
for package in /out/*.rpm; do [ -f "$package" ] && echo "$(basename "$package"): $(rpm -qp --requires "$package" 2>/dev/null | grep -v rpmlib | paste -sd' ')"; done
chown -R "$OWNER" /out
