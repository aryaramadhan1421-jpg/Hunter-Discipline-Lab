#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -d "$tmp" app/src/main/java/id/aryastudio/disciplinelab/RuleMath.java tests/RulesTest.java app/src/main/java/id/aryastudio/disciplinelab/UsageTimeline.java tests/UsageTimelineTest.java
java -cp "$tmp" id.aryastudio.disciplinelab.RulesTest

java -cp "$tmp" id.aryastudio.disciplinelab.UsageTimelineTest
