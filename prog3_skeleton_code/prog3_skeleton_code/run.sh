#!/bin/bash

PWD_WIN=$(cygpath -w "$(pwd)")

export CLASSPATH="$PWD_WIN;$PWD_WIN/bin;$PWD_WIN/lib/*"

rm -rf ./bin
rm -rf Parse/antlr_build

find . -name "*.java" > sources.txt
javac -d bin @sources.txt
rm sources.txt

if [ "$#" -eq 0 ]; then
   java Typecheck.Main test.g
else
   java Typecheck.Main "$1"
fi