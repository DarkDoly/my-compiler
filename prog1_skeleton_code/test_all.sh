#!/bin/bash

# Windows-safe classpath
CLASSPATH=".;bin;lib/*"
export CLASSPATH

# Create a folder to store outputs
mkdir -p my_outputs
mkdir -p sol_outputs

# Dont repeat
START_AT="test_0.g"
found=0

# Loop through all test files
for testfile in tests/*.g; do
    base=$(basename "$testfile")

    if [[ "$base" == "$START_AT" ]]; then
        found=1
    fi

    [[ $found -eq 0 ]] && continue
    
    # Run your lexer
    bash run.sh "$testfile" > "my_outputs/$base.out" 2>&1
    
    # Run the solution lexer
    bash run_solution.sh "$testfile" > "sol_outputs/$base.out" 2>&1
    
    # Compare outputs
    diff_output=$(diff -u "sol_outputs/$base.out" "my_outputs/$base.out")
    
    if [ -z "$diff_output" ]; then
        echo "✅ $base matches solution"
    else
        echo "❌ $base differs from solution"
        echo "$diff_output"
        echo "------------------------"
    fi
done
