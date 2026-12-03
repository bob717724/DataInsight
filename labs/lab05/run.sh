#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build
javac -encoding UTF-8 -Xlint:all -d build source/lab5/*.java
java -cp build lab5.ExceptionDemo
java -cp build lab5.RobustLoader
java -cp build lab5.RobustLoader extended
