#include <stdlib.h>
#include <stdio.h>
int _x1;

int main() {
_x1 = 0;
LABEL1:
if ((_x1 < 5)) goto LABEL2;
goto LABEL3;
LABEL2:
_x1 = (_x1 + 1);
goto LABEL1;
LABEL3:
printf("%d\n", _x1);
return _x1;
}

