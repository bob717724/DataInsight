#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/classes
javac -encoding UTF-8 -Xlint:all -d build/classes source/lab7/*.java
for main in FileAnalysisDemo RaceDemo SafeCounterDemo PoolStat; do
    java -cp build/classes "lab7.$main"
done
