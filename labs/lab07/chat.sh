#!/bin/sh
set -eu
cd "$(dirname "$0")"
java_bin=${JAVA_HOME:+$JAVA_HOME/bin/}
build=build/chat
mkdir -p "$build"
"${java_bin}javac" -encoding UTF-8 -Xlint:all -d "$build" \
    src/main/java/com/datainsight/network/*.java evidence/ChatRoomChecks.java
mode=${1:-check}
if [ "$#" -gt 0 ]; then shift; fi
case "$mode" in
    server) main=ChatServer ;;
    client) main=ChatClient ;;
    check) main=ChatRoomChecks ;;
    *) printf '用法：sh chat.sh [server|client|check] [参数...]\n' >&2; exit 2 ;;
esac
exec "${java_bin}java" -cp "$build" "com.datainsight.network.$main" "$@"
