#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out calculator.client.ConsoleClientMain "${1:-127.0.0.1}" "${2:-5050}"
