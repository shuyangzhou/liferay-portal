## JavaVariableTypeCheck

Among its checks on field modifiers, the check makes a private field `final` when it is assigned exactly once: in its declaration, or as one top level statement of every constructor (of the static block, for a static field), and nowhere else. A constructor that starts with `this(...)` assigns the field through the constructor it calls, so it must not assign the field itself.

A field that any other code writes, such as a method, a lambda, a nested class, or a statement inside a block of the constructor, stays as it is. A field with an annotation stays as it is too, because the annotation lets code outside the class write it.

### Example

Incorrect:

```java
public class Name {

	public Name(String firstName) {
		this(firstName, null);
	}

	public Name(String firstName, String lastName) {
		_firstName = firstName;
		_lastName = lastName;
	}

	private String _firstName;
	private String _lastName;
	private List<String> _nicknames = new ArrayList<>();

}
```

Correct:

```java
public class Name {

	public Name(String firstName) {
		this(firstName, null);
	}

	public Name(String firstName, String lastName) {
		_firstName = firstName;
		_lastName = lastName;
	}

	private final String _firstName;
	private final String _lastName;
	private final List<String> _nicknames = new ArrayList<>();

}
```