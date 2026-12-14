## JavaServletContextReferenceCheck

Some base classes find the servlet context of the bundle that a subclass lives in, so a subclass does not need to reference it. The check removes a `getServletContext()` override that only returns a `ServletContext` field, together with the field, when all of these hold:

- The class extends, directly or through other classes of the portal, one of the base classes listed in the `baseClassNames` property of the check, such as `com.liferay.frontend.taglib.form.navigator.BaseJSPFormNavigatorEntry`.
- The field is bound with `@Reference(target = "(osgi.web.symbolicname=<name>)")`, optionally with `unbind = "-"`, where `<name>` is the `Bundle-SymbolicName` of the class's own bundle.
- Nothing else in the file uses the field.

The override and the field stay when the target names another bundle, when the override does more than return the field, when the field is used elsewhere, and in anonymous or nested classes. Code under `workspaces` and in subrepositories is not changed, because it compiles against released versions of the base classes.

### Example

Incorrect:

```java
@Component(service = FormNavigatorEntry.class)
public class FooFormNavigatorEntry extends BaseJSPFormNavigatorEntry<Void> {

	@Override
	public ServletContext getServletContext() {
		return _servletContext;
	}

	@Override
	protected String getJspPath() {
		return "/foo.jsp";
	}

	@Reference(target = "(osgi.web.symbolicname=com.liferay.foo.web)")
	private ServletContext _servletContext;

}
```

Correct:

```java
@Component(service = FormNavigatorEntry.class)
public class FooFormNavigatorEntry extends BaseJSPFormNavigatorEntry<Void> {

	@Override
	protected String getJspPath() {
		return "/foo.jsp";
	}

}
```