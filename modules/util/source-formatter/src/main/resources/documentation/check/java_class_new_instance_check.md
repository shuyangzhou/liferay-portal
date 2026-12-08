## JavaClassNewInstanceCheck

`Class.newInstance()` is deprecated. Use `ReflectionUtil.newInstance(Class)` from `com.liferay.petra.reflect` instead. Like `Class.newInstance()`, it throws the constructor's own exception unwrapped, but it also declares `ReflectiveOperationException`, which includes `NoSuchMethodException`.

The check rewrites `x.newInstance()` to `ReflectionUtil.newInstance(x)` and adds the import when all of these hold:

- `x` is a `.class` literal, a `Class.forName(...)` call, or a variable or field declared as `Class`
- the call is in a method or constructor that declares `throws Exception`, `throws ReflectiveOperationException` or `throws Throwable`, or in a `try` block that catches one of them
- the file is in `portal-impl`, `portal-kernel`, `portal-test` or a `src/testIntegration` folder, or its module's `build.gradle` depends on `petra-reflect`
- the file imports no other `ReflectionUtil`

Otherwise the call is reported, so it can be changed by hand.

Files of a module whose `build.gradle` sets `sourceCompatibility` below 9 are skipped, because `Class.newInstance()` is not deprecated there.

### Example

Incorrect:

```java
public Object create(Class<?> clazz) throws Exception {
    return clazz.newInstance();
}
```

Correct:

```java
public Object create(Class<?> clazz) throws Exception {
    return ReflectionUtil.newInstance(clazz);
}
```