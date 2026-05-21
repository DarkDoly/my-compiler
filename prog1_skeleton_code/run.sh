# #!/bin/bash

# # Paths
# ANTLR_JAR="./lib/antlr-4.13.2-complete.jar"
# BIN_DIR="./bin"
# SRC_DIRS="./Parse ./Parse/antlr_build ./Parse/antlr_build/Parse"

# # Clean
# rm -rf bin/*
# mkdir -p bin

# # Generate lexer with ANTLR
# java -jar ./lib/antlr-4.13.2-complete.jar ./Parse/gLexer.g4 -o ./Parse/antlr_build

# # Compile all Java files with ANTLR jar in classpath
# find . -name "*.java" > sources.txt
# javac -cp "$ANTLR_JAR" -d $BIN_DIR @sources.txt
# rm sources.txt

# # Run
# if [ "$#" -eq 0 ]; then
#     java -cp "$BIN_DIR;$ANTLR_JAR" Parse.LexerDriver test_current.g
# else
#     java -cp "$BIN_DIR;$ANTLR_JAR" Parse.LexerDriver "$1"
# fi

#!/bin/bash

ANTLR_JAR="./lib/antlr-4.13.2-complete.jar"
BIN_DIR="./bin"
BUILD_DIR="./Parse/antlr_build"

# Clean
rm -rf "$BIN_DIR"
rm -rf "$BUILD_DIR"
mkdir -p "$BIN_DIR"
mkdir -p "$BUILD_DIR"

# Generate lexer
java -jar "$ANTLR_JAR" ./Parse/gLexer.g4 -o "$BUILD_DIR"

# Compile only Parse sources
find Parse -name "*.java" > sources.txt
javac -cp "$ANTLR_JAR" -d "$BIN_DIR" @sources.txt
rm sources.txt

# Run
if [ "$#" -eq 0 ]; then
    java -cp "$BIN_DIR;$ANTLR_JAR" Parse.LexerDriver test_current.g
else
    java -cp "$BIN_DIR;$ANTLR_JAR" Parse.LexerDriver "$1"
fi
