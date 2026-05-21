#include <stdlib.h>
#include <stdio.h>
int x;
int y;

int main() {
x = 3;
if ((x < 5)) goto LABEL_TRUE;
goto LABEL_FALSE;
LABEL_TRUE:
y = 1;
goto LABEL_END;
LABEL_FALSE:
y = 0;
LABEL_END:
printf("%d\n", y);
return y;
}

