#!/bin/bash
# Compiles the project using plain javac (no build tools required).
set -e
cd "$(dirname "$0")"
rm -rf out
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
echo "Build successful. Class files are in ./out"
