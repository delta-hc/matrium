#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
rm -rf build/engine-test
mkdir -p build/engine-test

javac -encoding UTF-8 --release 17 \
    -d build/engine-test \
    app/src/main/java/com/matrium/app/Report.java \
    app/src/main/java/com/matrium/app/MatrixEngine.java \
    tools/EngineSmokeTest.java

java -Dfile.encoding=UTF-8 -cp build/engine-test com.matrium.app.EngineSmokeTest
