## CompanyAdminRequestCompanyCheck

`PermissionChecker.isCompanyAdmin(long companyId)` checks the permission checker's user against the given company. When the argument is the company of the request or of the permission checker's own user, the call makes the same check as `isCompanyAdmin()`, because the request user always belongs to the request company. Call `isCompanyAdmin()` instead, and keep `isCompanyAdmin(long companyId)` for the company of a model.

The check replaces the argument when it is:

- `getCompanyId()`, `getCompany().getCompanyId()` or `getUser().getCompanyId()` on a `ThemeDisplay`.
- `getCompanyId(request)`, `getCompany(request).getCompanyId()` or `getUser(request).getCompanyId()` on `Portal` or `PortalUtil`.
- `getCompanyId()` or `getUser().getCompanyId()` on the permission checker that makes the call.
- A local variable that is assigned only once, from one of the above.
- A parameter of a private method that every call of the method in the class passes one of the above for.
- In JSPs, `getCompanyId()` on `themeDisplay`, `company`, `user` or the permission checker that makes the call, and `getCompany().getCompanyId()` or `getUser().getCompanyId()` on `themeDisplay`.

After the replacement, the check removes a local variable or a private method parameter that is no longer used, and moves a variable declaration that is now used only after the `if` statement of the call below that statement.

### Example

Incorrect:

```java
ThemeDisplay themeDisplay = (ThemeDisplay)actionRequest.getAttribute(
    WebKeys.THEME_DISPLAY);

PermissionChecker permissionChecker =
    PermissionThreadLocal.getPermissionChecker();

if (!permissionChecker.isCompanyAdmin(themeDisplay.getCompanyId())) {
    throw new PrincipalException.MustBeCompanyAdmin(
        permissionChecker.getUserId());
}
```

Correct:

```java
PermissionChecker permissionChecker =
    PermissionThreadLocal.getPermissionChecker();

if (!permissionChecker.isCompanyAdmin()) {
    throw new PrincipalException.MustBeCompanyAdmin(
        permissionChecker.getUserId());
}
```