#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mkdir -p build
find src/main/java -name '*.java' -print > build/java_files.txt
javac -encoding UTF-8 -d build @build/java_files.txt
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp build ru.vsu.university.Main "$@"
