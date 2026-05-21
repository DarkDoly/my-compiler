#include <stdlib.h>
#include <stdio.h>
int _x1;
int _x2;

int helper() {
return 7;
}

int main() {
_x1 = 0;
_x2 = helper();
LABEL1:
if ((_x1 < 3)) goto LABEL2;
goto LABEL3;
LABEL2:
_x1 = (_x1 + 1);
goto LABEL1;
LABEL3:
if ((_x2 < 10)) goto LABEL4;
goto LABEL5;
LABEL4:
_x1 = (_x1 + 1);
goto LABEL6;
LABEL5:
_x1 = (_x1 + 2);
LABEL6:
printf("%d\n", _x1);
return _x1;
}

