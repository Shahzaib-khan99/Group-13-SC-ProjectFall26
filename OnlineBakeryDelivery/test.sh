#!/bin/sh
set -eu
cd "$(dirname "$0")"

if ! command -v javac >/dev/null 2>&1; then
    echo "ERROR: A full Java JDK is required. Install a JDK and make javac available in PATH."
    exit 1
fi

rm -rf test-out
mkdir -p test-out
javac -encoding UTF-8 -source 8 -target 8 -d test-out src/*.java tests/*.java
java -cp "test-out:.:lib/*" DomainModelSmokeTest
java -Djava.awt.headless=true -cp "test-out:.:lib/*" ProjectStartupSmokeTest
java -Djava.awt.headless=true -cp "test-out:.:lib/*" ScreenBlackBoxTestSuite
