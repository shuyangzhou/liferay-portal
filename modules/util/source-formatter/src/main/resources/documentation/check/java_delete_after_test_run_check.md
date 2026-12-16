## JavaDeleteAfterTestRunCheck

An integration test that deletes a fixture model at the end of an `@After` method can annotate the field that holds the model with `@DeleteAfterTestRun` instead. `LiferayIntegrationTestRule` deletes the annotated fields after every `@After` method has run, so the test no longer needs the teardown code.

The check applies to files under `src/testIntegration` and `test/integration`, and moves the delete statements at the end of a public `@After` method, as long as the move keeps the order of the deletes:

- `<service>.deleteX(_x);` and `<service>.deleteX(_x.getXId());`
- `if (_x != null) { <service>.deleteX(_x); }`
- `for (X x : _xs) { <service>.deleteX(x); }`

`<service>` is a `_*LocalService` field, a `*LocalServiceUtil` class or `GroupTestUtil`. `_x` is a `private`, non static field whose type is `X`, `List<X>`, `Collection<X>`, `Set<X>` or `X[]`, and `X` is also the name after `delete`. A delete of a `Company` is never moved, and a delete followed by any other statement stays in the method.

`DeleteAfterTestRun` deletes the models that are not in the following list first, and then the models in this order: `User`, `Organization`, `Role`, `UserGroup`, `Group`, `LayoutPrototype`, `LayoutSetPrototype`, `Company`. The fields of the same model are deleted in the order of their declaration. The check moves the deletes only when this order matches the order of the deletes in the method, and keeps the order against the fields that already carry `@DeleteAfterTestRun`.

In a class with an `extends` clause, the check only handles a method whose first statement is `super.<method name>();`, since the call shows that the method overrides the teardown of the superclass. A method with `@Override` and only the moved deletes stays, since removing it would run the teardown of the superclass instead.

The fix removes the moved statements, removes the `@After` method when nothing else remains, adds `@DeleteAfterTestRun` to the fields, and removes an `@Inject` service field that nothing uses anymore, together with the imports that became unused.

### Example

Incorrect:

```java
@After
public void tearDown() throws Exception {
	_groupLocalService.deleteGroup(_group);
}

private Group _group;

@Inject
private GroupLocalService _groupLocalService;
```

Correct:

```java
@DeleteAfterTestRun
private Group _group;
```