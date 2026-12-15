## JavaLocaleOfCheck

The `Locale` constructors are deprecated since Java 19. Use `Locale.of` instead. It takes the same arguments and returns an equal `Locale`, but it can return a shared instance rather than a new one: `Locale.of("en", "US")` is `Locale.US`, and `Locale.of("")` is `Locale.ROOT`.

The check rewrites `new Locale(...)` to `Locale.of(...)` when the file imports `java.util.Locale`, and `new java.util.Locale(...)` to `java.util.Locale.of(...)`, so it never changes an import. It leaves a constructor call alone when:

- the call is an operand of `==` or `!=`
- the call is assigned to a variable or field that the file compares with `==` or `!=` to anything other than `null`, such as a sentinel that must not be identical to any other `Locale`

Files of a module whose `build.gradle` sets `sourceCompatibility` or `targetCompatibility` below 19 are skipped, because `Locale.of` does not exist there.

### Example

Incorrect:

```java
Locale locale = new Locale("pt", "BR");
```

Correct:

```java
Locale locale = Locale.of("pt", "BR");
```