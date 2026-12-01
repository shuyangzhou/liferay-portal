## JavaServiceTrackerFactoryRawClassCheck

The tracker factory methods take the class of the service as `Class<? super S>`. A raw class literal is a supertype of every parameterization of its type, so a generic service is tracked by passing its raw class literal, without a double cast to the parameterized type.

The check removes a double cast of a class literal, such as `(Class<Foo<?>>)(Class<?>)Foo.class`, also when it wraps across lines, when it is the class argument of one of these methods:

- `ServiceTrackerFactory.create` and `ServiceTrackerFactory.open`
- `ServiceTrackerListFactory.open`
- `ServiceTrackerMapFactory.open*`, such as `openSingleValueMap` and `openMultiValueMap`

It also removes a double cast of the result of one of these methods through its raw type, such as `(ServiceTrackerMap<String, Foo<?>>)(ServiceTrackerMap)`, when the result is assigned to a variable declared with the same type as the cast. The declared type then drives the inference of the service type, including the parameters of a lambda passed to the method, so the cast is not needed.

It leaves a double cast passed to any other method or constructor alone, such as `BundleContext.registerService`, `BundleContext.getServiceReferences`, `ServiceTracker`, or `Snapshot`, because those still take `Class<S>`. It also leaves a result cast alone when the result is not assigned to a variable declared with the cast type, such as a single raw cast or a returned result.

### Example

Incorrect:

```java
_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
    bundleContext,
    (Class<AMRequestHandler<?>>)(Class<?>)AMRequestHandler.class,
    "adaptive.media.handler.pattern");
```

Correct:

```java
_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
    bundleContext, AMRequestHandler.class, "adaptive.media.handler.pattern");
```

Incorrect:

```java
_serviceTrackerMap =
    (ServiceTrackerMap<String, TextExtractor<?>>)
        (ServiceTrackerMap)ServiceTrackerMapFactory.openSingleValueMap(
            bundleContext, TextExtractor.class, null,
            ServiceReferenceMapperFactory.create(
                bundleContext,
                (textExtractor, emitter) -> emitter.emit(
                    textExtractor.getClassName())));
```

Correct:

```java
_serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
    bundleContext, TextExtractor.class, null,
    ServiceReferenceMapperFactory.create(
        bundleContext,
        (textExtractor, emitter) -> emitter.emit(
            textExtractor.getClassName())));
```