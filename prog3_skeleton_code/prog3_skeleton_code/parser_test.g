fun int helper() {
    return 7;
}

fun int main() {
    var int x = 0;
    var int y = helper();

    while (x < 3) {
        x = x + 1;
    }

    if (y < 10) {
        x = x + 1;
    } else {
        x = x + 2;
    }

    printf("%d\n", x);
    return x;
}