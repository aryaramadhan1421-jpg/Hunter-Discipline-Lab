#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -d "$tmp" app/src/main/java/id/aryastudio/disciplinelab/SessionRules.java tests/RulesTest.java
java -cp "$tmp" id.aryastudio.disciplinelab.RulesTest
