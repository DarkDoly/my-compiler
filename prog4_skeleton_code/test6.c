#include <stdlib.h>
#include <stdio.h>
int x;

int helper() {
return 7;
}

int main() {
x = helper();
printf("%d\n", x);
return x;
}

