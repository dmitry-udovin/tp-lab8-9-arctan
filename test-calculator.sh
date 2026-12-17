#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p .test-classes
javac -encoding UTF-8 -d .test-classes app/src/main/java/by/bsu/arctan/Calculator.java tests/CalculatorTest.java
java -cp .test-classes CalculatorTest
