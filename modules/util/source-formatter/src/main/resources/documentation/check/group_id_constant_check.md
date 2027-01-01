## GroupIdConstantCheck

`CompanyConstants.SYSTEM` stands for the system scope where a company ID is expected. A group ID that stands for no particular group is `GroupConstants.DEFAULT_PARENT_GROUP_ID`. Both constants are `0`, so the wrong one still works, but it tells the reader that the value is a company ID.

The check replaces `CompanyConstants.SYSTEM` when it is:

- Compared with a group ID by `==`, `!=` or `assertEquals`.
- Assigned to a variable named `groupId` or `*GroupId`.
- The argument that follows the key `"groupId"` or `"*GroupId"`.
- An element of an array that also holds a group ID, or added to or searched in a list of group IDs by `ArrayUtil.append` or `ArrayUtil.contains`.
- The argument for a parameter named `groupId`, `groupIds`, `*GroupId` or `*GroupIds`. The argument stays when the declaration of the method is not found, or when an overload with the same number of parameters has another name for the parameter. An overload that takes an array where the call passes an ID does not count.

In JSPs, the check replaces the constant when the page or a file it includes imports `GroupConstants`, or when the page itself imports `CompanyConstants`. Otherwise, it only reports the constant, because the import belongs in the included file.

### Example

Incorrect:

```java
if (fragmentCollection.getGroupId() == CompanyConstants.SYSTEM) {
    return;
}
```

Correct:

```java
if (fragmentCollection.getGroupId() ==
        GroupConstants.DEFAULT_PARENT_GROUP_ID) {

    return;
}
```