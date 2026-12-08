#!/bin/sh
# Compiles and starts Online Bakery from the single file (Linux / Mac)
cd "$(dirname "$0")"
rm -rf out && mkdir out
javac -encoding UTF-8 -d out OnlineBakeryComplete.java && java -cp out OnlineBakeryComplete
