#include <stdlib.h>
#include <stdio.h>
int* arr;
int x;

int main() {
arr = realloc(arr, sizeof(int*) * 3);

*(arr + 0) = 11;

*(arr + 1) = 22;

x = *(arr+1);
printf("%d\n", x);
return x;
}

