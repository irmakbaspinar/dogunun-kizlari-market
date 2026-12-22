#!/bin/sh
set -e
cd "$(dirname "$0")"

mkdir -p out
javac -encoding UTF-8 -cp "lib/*" -d out src/main/java/com/dogununkizlari/*.java
cp src/main/resources/index.html out/index.html
exec java -cp "out:lib/*" com.dogununkizlari.Main
