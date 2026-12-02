#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
if [ -n "${JAVA_HOME:-}" ]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi
bash build.sh
java -jar dist/MatchBack.jar
