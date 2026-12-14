## JavaObjectFieldCompareBusinessTypeCheck

`ObjectField.compareBusinessType(String)` returns `Objects.equals(getBusinessType(), businessType)`. The check replaces these comparisons on a `com.liferay.object.model.ObjectField` with a call to `compareBusinessType`:

- `Objects.equals(objectField.getBusinessType(), X)` and `StringUtil.equals(objectField.getBusinessType(), X)`, with the arguments in either order.
- `X.equals(objectField.getBusinessType())`, where `X` is a constant or a string literal.
- `objectField.getBusinessType().equals(X)`.

`X` is a string literal or a name with optional dots, never a method call, so the rewrite keeps the order of evaluation, and a `!` in front of the comparison stays in front of the call. The receiver must be declared as `com.liferay.object.model.ObjectField` everywhere its name is declared in the method, or as a field of the class. The check leaves alone other classes that have a `getBusinessType()` method, such as the REST DTO `com.liferay.object.admin.rest.dto.v1_0.ObjectField` and `ObjectFieldModel`, and untyped lambda parameters, whose type it cannot see.

### Example

Incorrect:

```java
public boolean isAttachment(ObjectField objectField) {
	return Objects.equals(
		objectField.getBusinessType(),
		ObjectFieldConstants.BUSINESS_TYPE_ATTACHMENT);
}
```

Correct:

```java
public boolean isAttachment(ObjectField objectField) {
	return objectField.compareBusinessType(
		ObjectFieldConstants.BUSINESS_TYPE_ATTACHMENT);
}
```