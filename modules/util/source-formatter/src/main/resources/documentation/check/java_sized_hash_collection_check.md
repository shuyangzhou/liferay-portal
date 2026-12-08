## JavaSizedHashCollectionCheck

`new HashMap<>(n)`, `new HashSet<>(n)`, `new LinkedHashMap<>(n)` and `new LinkedHashSet<>(n)` read `n` as the capacity of the table, which resizes once it holds more than three quarters of its capacity. When `n` is the number of entries, filling the collection resizes the table once whenever `n` is more than three quarters of the power of two that `n` rounds up to. Java 19 adds `HashMap.newHashMap(int)`, `HashSet.newHashSet(int)`, `LinkedHashMap.newLinkedHashMap(int)` and `LinkedHashSet.newLinkedHashSet(int)`, which take the number of entries and size the table so that they fit.

The check rewrites a diamond constructor to the factory of the same class when its only argument is an entry count: an expression that ends with `.size()`, `.length()` or `.length` on a variable, field, array element or call chain.

The check reports, so the code can be changed by hand:

- a constructor with explicit type arguments and an entry count
- a capacity computed from an entry count, such as `x * 4 / 3`, `(int)(x / .75)`, `(int)(x / 0.75F) + 1`, `(int)(x * 1.4)` or `(int)Math.ceil(x / 0.75)`; pass the entry count to the factory instead

It leaves alone copy constructors, constructors with a load factor, anonymous subclasses, other classes such as `ConcurrentHashMap`, and a bare variable or literal, which can be a capacity as well as a count.

Files of a module whose `build.gradle` sets `sourceCompatibility` below 19, and files under `workspaces`, are skipped.

### Example

Incorrect:

```java
Map<String, Long> map = new HashMap<>(list.size());
```

Correct:

```java
Map<String, Long> map = HashMap.newHashMap(list.size());
```