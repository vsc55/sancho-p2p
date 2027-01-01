#!/bin/bash
# run.sh : the tests of Sancho in Linux, in Docker containers. See docs/LINUX-TESTS.md.
set -e
cd "$(dirname "$0")/../.."
root=$(pwd -W 2>/dev/null || pwd)   # -W: in Git Bash, the path of Windows that Docker needs
export MSYS_NO_PATHCONV=1
results=target/linux-test
systems="debian:13 debian:12 ubuntu:22.04 fedora:latest"
memory=${MEMORY:-1g}
cpus=${CPUS:-1}
export OWNER="$(id -u):$(id -g)"

# Without the limit of open files, fakeroot goes through all the possible ones and seems to hang.
start() {
  docker run --rm --ulimit nofile=1024:4096 --memory "$memory" --memory-swap "$memory" --cpus "$cpus" -e OWNER "$@"
}

usage() {
  echo "Usage: run.sh package [deb] [rpm]     compile and make the packages, in $results"
  echo "       run.sh install [system...]     install, open and remove them; by default in: $systems"
  echo "       run.sh clean                   delete the containers, the image and the volume of these tests"
  echo "With SANCHO_HOST, SANCHO_PORT, SANCHO_USER and SANCHO_PASSWORD, install opens Sancho with that core."
}

case "$1" in
  package)
    shift
    mkdir -p $results
    docker build -q -t sancho-linux-build - < tools/linux-test/Dockerfile.build
    start --name sancho-linux-package -v "$root:/src:ro" -v "$root/$results:/out" -v sancho-linux-m2:/root/.m2 \
      sancho-linux-build bash /src/tools/linux-test/package.sh "${@:-deb}" $([ $# = 0 ] && echo rpm)
    ;;
  install)
    shift
    failed=""
    for system in ${@:-$systems}; do
      name=$(echo "$system" | tr -c 'a-zA-Z0-9\n' -)
      mkdir -p $results/$name
      rm -f $results/$name/*
      chmod 777 $results/$name   # Sancho writes its picture as another user
      echo "== $system"
      start --name "sancho-linux-$name" ${NETWORK:+--network "$NETWORK"} --shm-size 128m \
        -e SANCHO_HOST -e SANCHO_PORT -e SANCHO_USER -e SANCHO_PASSWORD -e SANCHO_LANGUAGE \
        -v "$root/$results:/packages:ro" -v "$root/tools/linux-test:/kit:ro" -v "$root/$results/$name:/out" \
        "$system" bash /kit/install.sh || failed="$failed $system"
    done
    [ -z "$failed" ] || { echo "With failures:$failed"; exit 1; }
    ;;
  clean)
    # Only what these tests create, by its name. The images of the systems may be used by others: they stay.
    docker ps -aq --filter name=^sancho-linux- | xargs -r docker rm -f
    docker image rm sancho-linux-build 2>/dev/null || true
    docker volume rm sancho-linux-m2 2>/dev/null || true
    ;;
  *)
    usage
    exit 1
    ;;
esac
