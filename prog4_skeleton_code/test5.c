#include <stdlib.h>
#include <stdio.h>
int x;

int main() {
x = 0;
LOOP_START:
if ((x < 5)) goto LOOP_BODY;
goto LOOP_END;
LOOP_BODY:
x = (x + 1);
goto LOOP_START;
LOOP_END:
printf("%d\n", x);
return x;
}

