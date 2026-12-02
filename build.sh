#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
if [ -n "${JAVA_HOME:-}" ]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi
if ! command -v javac >/dev/null 2>&1; then
    echo "Install a JDK version 11 or newer and add its bin folder to PATH."
    exit 1
fi
mkdir -p build/classes dist
find src -name '*.java' -print | sed 's/.*/"&"/' > build/sources.txt
javac -encoding UTF-8 --release 11 -d build/classes @build/sources.txt
jar --create --file dist/MatchBack.jar --main-class matchback.ui.MatchBackApp -C build/classes .
echo "Built dist/MatchBack.jar"
