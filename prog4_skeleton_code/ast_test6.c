#include <stdlib.h>
#include <stdio.h>
int _x1;

int helper() {
return 7;
}

int main() {
_x1 = helper();
printf("%d\n", _x1);
return _x1;
}

