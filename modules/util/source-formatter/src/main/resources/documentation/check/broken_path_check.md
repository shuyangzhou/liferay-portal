## BrokenPathCheck

A page, an MVC command, or a file that the code names and that does not exist never fails the build. The user finds it as an empty portlet, an action that does nothing, or a missing icon.

The check compares each path with the whole portal, and runs only on the source of the portal itself. It reports:

- A string literal that is a whole JSP path and that exists in no module, or a file that `<%@ include file="..." %>` names by a relative path.
- A page that an MVC command names for its portlet and that a module of the portlet does not have. `MVCPortlet` takes the page from the module of the portlet, not from the module of the command. This covers a page that an `MVCRenderCommand` returns and the render parameters `mvcPath` and `jspPage`.
- A page that an MVC command names and that is not below the template path of its portlet, when the portlet sets one. `MVCPortlet` refuses such a page.
- A page that a command or a portlet includes itself, through `include` or `getRequestDispatcher`, and that neither its own module nor the module in its `osgi.web.symbolicname` has.
- A page that `<liferay-util:include>` names without the attribute `servletContext` and that `portal-web` does not have. Without this attribute the tag looks only there.
- An MVC command name that starts with a slash and that no component registers as its `mvc.command.name`.
- A CSS, JavaScript, or icon path in the properties of a portlet component that does not exist in its own module or, for `/o/<context>/...`, in the module with that `Web-ContextPath`.

A literal split over several lines counts as one literal. A literal that is joined with a variable is skipped, and so are tests, the pages of tag classes, which a theme can supply, and the auto deployers in `portal-impl`, which name pages inside the WAR file they deploy.

### Example

The portlet and its command are in different modules, and only the module of the command has the page.

Incorrect:

```java
@Component(
    property = {
        "jakarta.portlet.name=" + CommercePortletKeys.COMMERCE_SHIPPING_METHODS,
        "mvc.command.name=/commerce_shipping_methods/edit_fixed_option"
    },
    service = MVCRenderCommand.class
)
public class EditFixedOptionMVCRenderCommand implements MVCRenderCommand {

    @Override
    public String render(
        RenderRequest renderRequest, RenderResponse renderResponse) {

        return "/edit_fixed_option.jsp";
    }

}
```

Correct:

```java
@Override
public String render(
        RenderRequest renderRequest, RenderResponse renderResponse)
    throws PortletException {

    RequestDispatcher requestDispatcher =
        _servletContext.getRequestDispatcher("/edit_fixed_option.jsp");

    requestDispatcher.include(
        _portal.getHttpServletRequest(renderRequest),
        _portal.getHttpServletResponse(renderResponse));

    return MVCRenderConstants.MVC_PATH_VALUE_SKIP_DISPATCH;
}
```