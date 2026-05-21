#include <stdlib.h>
#include <stdio.h>
int* _x1;
int _x2;

int main() {
_x1 = realloc(_x1, sizeof(int*) * 3);

*(_x1 + 0) = 11;

*(_x1 + 1) = 22;

_x2 = *(_x1+1);
printf("%d\n", _x2);
return _x2;
}

