## JavaLogReferenceCheck

Some base classes find the log of a subclass by its class, so a subclass does not need to return its own. The check removes a `getLog()` override that only returns a `Log` field when all of these hold:

- The class extends, directly or through other classes of the portal, one of the base classes listed in the `baseClassNames` property of the check, such as `com.liferay.portal.kernel.servlet.taglib.BaseJSPDynamicInclude`.
- The field is `private static final` and initialized with `LogFactoryUtil.getLog(<ClassName>.class)`, where `<ClassName>` is the class itself.

The check also removes the field when nothing else in the file uses it. The override stays when the field logs another class, when the override does more than return the field, and in anonymous or nested classes. Code under `workspaces` and in subrepositories is not changed, because it compiles against released versions of the base classes.

### Example

Incorrect:

```java
@Component(
	property = "dynamic.include.key=/html/common/themes/bottom.jsp#post",
	service = DynamicInclude.class
)
public class FooJSPDynamicInclude extends BaseJSPDynamicInclude {

	@Override
	protected String getJspPath() {
		return "/foo.jsp";
	}

	@Override
	protected Log getLog() {
		return _log;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		FooJSPDynamicInclude.class);

}
```

Correct:

```java
@Component(
	property = "dynamic.include.key=/html/common/themes/bottom.jsp#post",
	service = DynamicInclude.class
)
public class FooJSPDynamicInclude extends BaseJSPDynamicInclude {

	@Override
	protected String getJspPath() {
		return "/foo.jsp";
	}

}
```