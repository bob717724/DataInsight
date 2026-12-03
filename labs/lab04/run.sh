#!/bin/sh
set -eu
cd "$(dirname "$0")"
mode=${1:-full}
case "$mode" in
    base|full) ;;
    *) echo '用法: sh run.sh [base|full]' >&2; exit 2 ;;
esac
build="build/$mode"
mkdir -p "$build/META-INF/services"
javac -encoding UTF-8 -Xlint:all -d "$build" source/lab4/*.java
cp "config/analyzers-$mode.txt" "$build/META-INF/services/lab4.Analyzer"
java -cp "$build" lab4.DataInsight
