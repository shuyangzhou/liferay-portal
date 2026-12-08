## JavaCeilDivCheck

Java 18 adds `Math.ceilDiv`, which rounds an integer division up without going through a `double`. Use it instead of the idioms it replaces, and do not wrap an integer division in `Math.ceil` or `Math.floor`.

The check rewrites, when the divisor is a positive integer literal:

- `(int)Math.ceil((double)a / 8)` and the `(long)` form to `Math.ceilDiv(a, 8)`
- `(int)Math.ceil(a / 2.0)` to `Math.ceilDiv(a, 2)`

The cast is kept when the result type of `Math.ceilDiv` differs from it, for example `(int)Math.ceilDiv(longValue, 8)`.

The check only reports, because a variable divisor may be 0, which makes `Math.ceilDiv` throw where the `double` form yields 0, `Integer.MAX_VALUE` or `Integer.MIN_VALUE`:

- `(int)Math.ceil((double)a / b)` and `(int)Math.ceil(a / 2.0)` where `b` is not a positive integer literal
- `(a + b - 1) / b`, with the same `b` twice
- `a / b + ((a % b == 0) ? 0 : 1)` and its variants `(a % b) > 0 ? 1 : 0` and `!= 0 ? 1 : 0`

The last two forms equal `Math.ceilDiv` only when `a` is not negative and `b` is positive.

The check also reports `Math.ceil(a / b)` and `Math.floor(a / b)`, with or without a cast around the call, when both operands are integral. The division truncates before `Math.ceil` or `Math.floor` sees the value, so the call does nothing. The fix depends on the intent, so it is never applied automatically: `Math.ceilDiv`, `Math.floorDiv`, a plain `/`, or a `double` division.

An operand is integral when it is an integer literal, a `.length()` or `.size()` call, an array `.length`, a cast to an integral type, or a variable or field declared as `int`, `long`, `short` or `byte`.

Files of a module whose `build.gradle` sets `sourceCompatibility` below 18 are skipped.

### Example

Incorrect:

```java
int startOffset = (int)Math.ceil(offset / 2);

int count = (int)Math.ceil((double)size / 8);

int pagesCount = (count / delta) + (((count % delta) == 0) ? 0 : 1);
```

Correct:

```java
int startOffset = offset / 2;

int count = Math.ceilDiv(size, 8);

int pagesCount = Math.ceilDiv(count, delta);
```