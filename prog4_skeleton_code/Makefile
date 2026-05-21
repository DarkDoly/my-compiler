JAVAC = javac
JAVA = java
GCC = gcc

all: test1

CodeGen/*.class: CodeGen/*.java
	$(JAVAC) CodeGen/*.java

test1.c: CodeGen/*.class
	$(JAVA) CodeGen.Test1

test1: test1.c
	$(GCC) test1.c -o test1

run: test1
	./test1

clean:
	rm -f CodeGen/*.class test1.c test1