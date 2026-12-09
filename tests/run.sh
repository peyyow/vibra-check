#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -d "$out" app/src/main/java/id/vibracheck/app/Signal.java app/src/main/java/id/vibracheck/app/Insights.java tests/SignalTest.java tests/InsightsTest.java
java -cp "$out" id.vibracheck.app.SignalTest

java -cp "$out" id.vibracheck.app.InsightsTest
