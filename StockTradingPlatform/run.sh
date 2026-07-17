#!/bin/bash
# Runs the compiled application. Run build.sh first if ./out doesn't exist yet.
set -e
cd "$(dirname "$0")"
if [ ! -d out ]; then
  echo "No build found — compiling first..."
  ./build.sh
fi
java -cp out com.trading.ui.Main
