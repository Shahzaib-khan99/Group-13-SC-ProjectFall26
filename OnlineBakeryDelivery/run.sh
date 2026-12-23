#!/bin/sh
set -eu
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo "ERROR: A full Java JDK is required. Install a JDK and make javac available in PATH."
    exit 1
fi

rm -rf out
mkdir -p out
javac -encoding UTF-8 -source 8 -target 8 -d out src/*.java
exec java -Dfile.encoding=UTF-8 -cp "out:.:lib/*" Main
