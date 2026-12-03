#!/bin/sh
set -eu
cd "$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)"
JAVA_BIN=${JAVA_HOME:+$JAVA_HOME/bin/}
mkdir -p build
"${JAVA_BIN}javac" -encoding UTF-8 -Xlint:all -d build source/lab8/*.java evidence/ModelChecks.java
classpath="build:lib/mysql-connector-j-8.0.33.jar"
case "${1:-demo}" in
  check) exec "${JAVA_BIN}java" -cp "$classpath" lab8.ModelChecks ;;
  server) exec "${JAVA_BIN}java" -cp "$classpath" lab8.AnalysisServer "${2:-9098}" ;;
  client) exec "${JAVA_BIN}java" -cp "$classpath" lab8.AnalysisClient "${2:-127.0.0.1}" "${3:-9098}" "${4:-sample}" ;;
  *) exec "${JAVA_BIN}java" -cp "$classpath" lab8.DataInsight "${1:-demo}" ;;
esac
