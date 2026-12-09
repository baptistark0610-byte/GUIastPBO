#!/usr/bin/env bash
mkdir -p bin
javac -encoding UTF-8 -cp "lib/*" -d bin   src/com/sparepart/config/*.java   src/com/sparepart/model/*.java   src/com/sparepart/controller/*.java   src/com/sparepart/view/*.java   src/com/sparepart/main/*.java
java -cp "bin:lib/*" com.sparepart.main.MainApp
