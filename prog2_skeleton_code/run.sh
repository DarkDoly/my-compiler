# # Set Normal CLASSPATH
# export CLASSPATH=$(pwd)/bin/
# export CLASSPATH=$CLASSPATH:$(pwd)/lib/*

# # Set CLASSPATH for prog1 solution
# # This is if you are using my prog1 solution
# export CLASSPATH=$CLASSPATH:$(pwd)/.solution/prog1/*

# # Clean up previous build
# make clean
# mkdir -p ./Parse/antlr_build/Parse

# # Generate ANTLR files
# java -jar ./lib/antlr-4.13.2-complete.jar \
#    -visitor Parse/gParser.g4 \
#    -o ./Parse/antlr_build \
#   -lib ./Parse/antlr_build/Parse/ -lib ./.solution/prog1/

# # Compile the project
# find . -name "*.java" > sources.txt
# javac -d bin @sources.txt
# rm sources.txt

# # Run the project
# if [ "$#" -eq 0 ]; then
#    java Parse.ParserDriver test.g 
# else
#    java Parse.ParserDriver $1 
# fi 

# #run.sh may not be made for this pc, attempt to reconfigure, same with other sh files.

#!/bin/bash

echo "===== Cleaning previous build ====="
rm -rf bin
rm -rf Parse/antlr_build
# mkdir -p Parse/antlr_build/Parse
mkdir -p bin



# echo "===== Setting CLASSPATH ====="
# CLASSPATH="$(pwd)/bin:$(pwd)/lib/*:$(pwd)/.solution/prog1/*"
# export CLASSPATH

# testing

echo "===== Setting CLASSPATH ====="

CLASSPATH="$(pwd)/bin:$(pwd)/lib/antlr-4.13.2-complete.jar:$(pwd)/.solution/prog1/prog1.jar"

export CLASSPATH

#end of

# echo "===== Generating ANTLR files ====="
# java -jar ./lib/antlr-4.13.2-complete.jar \
#    -visitor Parse/gParser.g4 \
#    -o ./Parse/antlr_build \
#    -lib ./Parse/antlr_build/Parse/ \
#    -lib ./.solution/prog1/


# testing
echo "===== Generating ANTLR files ====="

java -jar ./lib/antlr-4.13.2-complete.jar \
   -visitor \
   -package Parse.antlr_build \
   -o ./Parse/antlr_build \
   -lib ./.solution/prog1 \
   Parse/gParser.g4

#end of

if [ $? -ne 0 ]; then
   echo "ANTLR generation failed."
   exit 1
fi

if [ $? -ne 0 ]; then
   echo "ANTLR generation failed."
   exit 1
fi

if [ $? -ne 0 ]; then
   echo "ANTLR generation failed."
   exit 1
fi

echo "===== Compiling Java files ====="
find . -name "*.java" > sources.txt

echo "Compiling with CLASSPATH: $CLASSPATH"
javac -cp "$CLASSPATH" -d bin @sources.txt



echo "start of if statement"
if [ $? -ne 0 ]; then
   echo "Compilation failed."
   rm sources.txt
   exit 1
fi

rm sources.txt

echo "===== Running ParserDriver ====="

if [ "$#" -eq 0 ]; then
   java -cp "$CLASSPATH" Parse.ParserDriver test.g
else
   java -cp "$CLASSPATH" Parse.ParserDriver "$1"
fi
