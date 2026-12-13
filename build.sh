#!/bin/sh
# Compiles the project into the "out" folder (needs JDK 8 or newer).
set -e
rm -rf out
mkdir out
javac -d out $(find src test -name '*.java')
echo "Compiled to ./out"
