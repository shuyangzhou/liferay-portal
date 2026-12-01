## JavaActivationScopeCheck

A component that opens trackers and registers services in its `@Activate` method should close them through an `ActivationScope`, which closes them in reverse order of opening. A `@Deactivate` method that closes each field by hand closes them in whatever order it lists them, so a tracker can close while a registered service that reads it is still visible.

The check converts a class whose `@Deactivate` method has two or more statements, each `_field.close();` or `_field.unregister();`, when every one of those fields is assigned exactly once in the file, by a top level statement of the `@Activate` method that opens it with one of these calls:

- `ServiceTrackerListFactory.open*`
- `ServiceTrackerMapFactory.open*`
- `ServiceTrackerFactory.open`
- `registerService`
- `new ServiceTracker`

The conversion:

- Wraps each open in `_activationScope.add(...)` where it stands, so the teardown order becomes the reverse of the opening order.
- Deletes a field that the file reads only in its declaration, its assignment, and its teardown, and keeps the open as a bare `_activationScope.add(...)` statement. The imports that only the field declaration used are removed.
- Replaces the body of the `@Deactivate` method with `_activationScope.close();`.
- Adds the `_activationScope` field and the `ActivationScope` import.

It leaves a class alone when:

- The class cannot see `com.liferay.osgi.service.tracker.collections`: it imports nothing from that package, and the nearest `build.gradle` does not depend on `project(":core:osgi-service-tracker-collections")`.
- The class already has an `_activationScope`.
- An open is conditional or nested, such as inside an `if`, a loop, a `try`, or a lambda.
- Another method, such as a `@Modified` method, assigns one of the fields.
- The `@Deactivate` method does anything else.
- The `@Activate` method opens a tracker or registers a service that the `@Deactivate` method does not close.
- The file name ends with `ResourceImpl.java`, because `JavaVariableTypeCheck` makes the initialized final fields of those classes static.

### Example

Incorrect:

```java
@Activate
protected void activate(BundleContext bundleContext) {
    _serviceTrackerList = ServiceTrackerListFactory.open(
        bundleContext, Runnable.class);

    _serviceRegistration = bundleContext.registerService(
        Foo.class, this, null);
}

@Deactivate
protected void deactivate() {
    _serviceTrackerList.close();

    _serviceRegistration.unregister();
}

private ServiceRegistration<Foo> _serviceRegistration;
private ServiceTrackerList<Runnable> _serviceTrackerList;
```

Correct:

```java
@Activate
protected void activate(BundleContext bundleContext) {
    _serviceTrackerList = _activationScope.add(
        ServiceTrackerListFactory.open(bundleContext, Runnable.class));

    _activationScope.add(
        bundleContext.registerService(Foo.class, this, null));
}

@Deactivate
protected void deactivate() {
    _activationScope.close();
}

private final ActivationScope _activationScope = new ActivationScope();
private ServiceTrackerList<Runnable> _serviceTrackerList;
```