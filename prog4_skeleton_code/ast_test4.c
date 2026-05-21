#include <stdlib.h>
#include <stdio.h>
int _x1;

int main() {
_x1 = 0;
if ((1 < 2)) goto LABEL1;
goto LABEL2;
LABEL1:
_x1 = 1;
goto LABEL3;
LABEL2:
_x1 = 2;
LABEL3:
printf("%d\n", _x1);
return _x1;
}

