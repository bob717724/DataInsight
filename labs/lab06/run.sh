#!/bin/sh
set -eu
cd "$(dirname "$0")"
LAB_BUILD=$(mktemp -d)
trap 'rm -rf "$LAB_BUILD"' EXIT HUP INT TERM
javac -encoding UTF-8 -d "$LAB_BUILD" source/lab6/*.java
java -cp "$LAB_BUILD" lab6.GroupAgg
