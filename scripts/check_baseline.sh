#!/bin/sh
# JDK only, must print OK after each step
set -e
OUT=target/check-classes
rm -rf "$OUT"
mkdir -p "$OUT"
javac -d "$OUT" $(find src/main/java -name '*.java')
java scripts/CharacterizationTest.java check "$OUT" com.redbus.app.RedBusApp
