## JavaReferenceCollectionCheck

Declarative Services fills an `@Reference` field of a collection type with
every matching service when the component activates, and a component with a
static greedy reference restarts whenever such a service comes or goes. A
`ServiceTrackerList` opened in the `@Activate` method and closed in the
`@Deactivate` method starts tracking the services on first use and follows
them without restarting the component.

The check reports an `@Reference` annotation on a field of type `Collection`,
`List`, `NavigableSet`, `Set` or `SortedSet`. Without a comparator, a
`ServiceTrackerList` returns the services by descending service ranking; pass
`Comparator.naturalOrder()` to keep the ascending order of a Declarative
Services list. Paths listed in `reference.collection.excludes` are not
reported.

### Example

Incorrect:

```java
@Component(service = Foo.class)
public class Foo {

	public void doSomething() {
		for (BarContributor barContributor : _barContributors) {
			barContributor.contribute();
		}
	}

	@Reference(
		cardinality = ReferenceCardinality.MULTIPLE,
		policyOption = ReferencePolicyOption.GREEDY
	)
	private volatile List<BarContributor> _barContributors;

}
```

Correct:

```java
@Component(service = Foo.class)
public class Foo {

	public void doSomething() {
		for (BarContributor barContributor : _barContributors) {
			barContributor.contribute();
		}
	}

	@Activate
	protected void activate(BundleContext bundleContext) {
		_barContributors = ServiceTrackerListFactory.open(
			bundleContext, BarContributor.class);
	}

	@Deactivate
	protected void deactivate() {
		_barContributors.close();
	}

	private ServiceTrackerList<BarContributor> _barContributors;

}
```