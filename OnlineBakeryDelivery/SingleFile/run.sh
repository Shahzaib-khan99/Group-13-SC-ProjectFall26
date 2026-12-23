#!/bin/sh
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out OnlineBakeryComplete.java && java -cp out OnlineBakeryComplete
