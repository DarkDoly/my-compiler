CLASSPATH=".;.solution;bin;lib/*"
export CLASSPATH


if [ "$#" -eq 0 ]; then
   java Parse.SolutionDriver tests/test_0.g
else
   java Parse.SolutionDriver $1
fi
