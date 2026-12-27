/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.product.navigation.applications.menu.web.internal.portlet.action;

import com.liferay.application.list.PanelApp;
import com.liferay.application.list.PanelAppRegistry;
import com.liferay.application.list.PanelCategory;
import com.liferay.application.list.constants.PanelCategoryKeys;
import com.liferay.application.list.display.context.logic.PanelCategoryHelper;
import com.liferay.application.list.util.PanelCategoryRegistryUtil;
import com.liferay.expando.kernel.model.ExpandoBridge;
import com.liferay.item.selector.ItemSelector;
import com.liferay.item.selector.criteria.URLItemSelectorReturnType;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutConstants;
import com.liferay.portal.kernel.model.Organization;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.portlet.JSONPortletResponseUtil;
import com.liferay.portal.kernel.portlet.RequestBackedPortletURLFactoryUtil;
import com.liferay.portal.kernel.portlet.bridges.mvc.BaseMVCResourceCommand;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.service.permission.GroupPermissionUtil;
import com.liferay.portal.kernel.service.permission.LayoutPermissionUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.product.navigation.applications.menu.web.internal.constants.ProductNavigationApplicationsMenuPortletKeys;
import com.liferay.site.item.selector.SiteItemSelectorCriterion;
import com.liferay.site.manager.RecentGroupManager;
import com.liferay.site.provider.GroupURLProvider;

import jakarta.portlet.ResourceRequest;
import jakarta.portlet.ResourceResponse;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.osgi.service.component.annotations.ReferencePolicyOption;

/**
 * @author Eudaldo Alonso
 */
@Component(
	property = {
		"jakarta.portlet.name=" + ProductNavigationApplicationsMenuPortletKeys.PRODUCT_NAVIGATION_APPLICATIONS_MENU,
		"mvc.command.name=/applications_menu/panel_apps"
	},
	service = MVCResourceCommand.class
)
public class ApplicationsMenuPanelAppsMVCResourceCommand
	extends BaseMVCResourceCommand {

	@Activate
	protected void activate() {
		_panelCategoryHelper = new PanelCategoryHelper(_panelAppRegistry);
	}

	@Override
	protected void doServeResource(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse)
		throws Exception {

		JSONPortletResponseUtil.writeJSON(
			resourceRequest, resourceResponse,
			_getApplicationsMenuContextJSONObject(
				resourceRequest, resourceResponse));
	}

	private void _addMySiteGroups(
			List<Group> groups, List<Group> mySiteGroups,
			List<Group> recentGroups, ResourceRequest resourceRequest,
			ThemeDisplay themeDisplay)
		throws Exception {

		for (Group group : groups) {
			if (mySiteGroups.size() > _MAX_SITES) {
				return;
			}

			if (recentGroups.contains(group) ||
				!_hasGroupURL(group, resourceRequest, themeDisplay)) {

				continue;
			}

			mySiteGroups.add(group);
		}
	}

	private JSONObject _getApplicationsMenuContextJSONObject(
			ResourceRequest resourceRequest, ResourceResponse resourceResponse)
		throws Exception {

		HttpServletRequest httpServletRequest = _portal.getHttpServletRequest(
			resourceRequest);
		ThemeDisplay themeDisplay = (ThemeDisplay)resourceRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		return JSONUtil.put(
			"cms", _getCMSJSONObject(httpServletRequest, themeDisplay)
		).put(
			"items",
			_getPanelCategoriesJSONArray(
				httpServletRequest, resourceRequest, themeDisplay)
		).put(
			"portletNamespace", resourceResponse.getNamespace()
		).put(
			"sites",
			_getSitesJSONObject(
				httpServletRequest, resourceRequest, resourceResponse,
				themeDisplay)
		);
	}

	private JSONObject _getCMSJSONObject(
		HttpServletRequest httpServletRequest, ThemeDisplay themeDisplay) {

		return JSONUtil.put(
			"active",
			StringUtil.startsWith(
				themeDisplay.getURLCurrent(),
				themeDisplay.getPathFriendlyURLPublic() +
					GroupConstants.CMS_FRIENDLY_URL)
		).put(
			"firstTimeAccess",
			() -> {
				Company company = themeDisplay.getCompany();

				ExpandoBridge bridge = company.getExpandoBridge();

				return !bridge.hasAttribute("cmsFirstTimeAccess");
			}
		).put(
			"key", "cms"
		).put(
			"label", LanguageUtil.get(httpServletRequest, "content-hub")
		).put(
			"url",
			themeDisplay.getPathFriendlyURLPublic() +
				GroupConstants.CMS_FRIENDLY_URL + "/home"
		);
	}

	private List<Group> _getMySiteGroups(
			List<Group> recentGroups, ResourceRequest resourceRequest,
			ThemeDisplay themeDisplay)
		throws Exception {

		List<Group> mySiteGroups = new ArrayList<>();

		if (!_isShowAllSites(themeDisplay.getPermissionChecker())) {
			User user = themeDisplay.getUser();

			_addMySiteGroups(
				user.getMySiteGroups(
					new String[] {
						Company.class.getName(), Group.class.getName(),
						Organization.class.getName()
					},
					QueryUtil.ALL_POS),
				mySiteGroups, recentGroups, resourceRequest, themeDisplay);

			return mySiteGroups;
		}

		int size = recentGroups.size() + _MAX_SITES + 1;
		int start = 0;

		while (true) {
			List<Group> groups = _groupLocalService.getActiveGroups(
				themeDisplay.getCompanyId(), true, true, start, start + size,
				null);

			_addMySiteGroups(
				groups, mySiteGroups, recentGroups, resourceRequest,
				themeDisplay);

			if ((mySiteGroups.size() > _MAX_SITES) || (groups.size() < size)) {
				break;
			}

			start += size;
		}

		return mySiteGroups;
	}

	private JSONArray _getPanelCategoriesJSONArray(
			HttpServletRequest httpServletRequest,
			ResourceRequest resourceRequest, ThemeDisplay themeDisplay)
		throws Exception {

		JSONArray panelCategoriesJSONArray = _jsonFactory.createJSONArray();

		List<PanelCategory> applicationsMenuPanelCategories =
			_panelCategoryHelper.getChildPanelCategories(
				PanelCategoryKeys.APPLICATIONS_MENU, themeDisplay);

		_processPanelCategories(
			applicationsMenuPanelCategories, httpServletRequest,
			panelCategoriesJSONArray,
			ParamUtil.getString(resourceRequest, "selectedPortletId"),
			themeDisplay);

		return panelCategoriesJSONArray;
	}

	private String _getSelectedCategoryKey(String portletId) {
		List<PanelCategory> childPanelCategories =
			PanelCategoryRegistryUtil.getChildPanelCategories(
				PanelCategoryKeys.APPLICATIONS_MENU);

		for (PanelCategory panelCategory : childPanelCategories) {
			if (_panelCategoryHelper.containsPortlet(
					portletId, panelCategory.getKey())) {

				return panelCategory.getKey();
			}
		}

		return null;
	}

	private JSONArray _getSitesJSONArray(
			List<Group> groups, ResourceRequest resourceRequest,
			ThemeDisplay themeDisplay)
		throws Exception {

		JSONArray recentSitesJSONArray = _jsonFactory.createJSONArray();

		boolean applicationMenuApp = _isApplicationMenuApp(resourceRequest);

		for (Group group : groups) {
			recentSitesJSONArray.put(
				JSONUtil.put(
					"current",
					!applicationMenuApp &&
					(group.getGroupId() == themeDisplay.getScopeGroupId())
				).put(
					"key", group.getGroupKey()
				).put(
					"label", group.getDescriptiveName(themeDisplay.getLocale())
				).put(
					"logoURL", group.getLogoURL(themeDisplay, false)
				).put(
					"url", _groupURLProvider.getGroupURL(group, resourceRequest)
				));
		}

		return recentSitesJSONArray;
	}

	private JSONObject _getSitesJSONObject(
			HttpServletRequest httpServletRequest,
			ResourceRequest resourceRequest, ResourceResponse resourceResponse,
			ThemeDisplay themeDisplay)
		throws Exception {

		JSONObject sitesJSONObject = _jsonFactory.createJSONObject();

		List<Group> recentGroups = _recentGroupManager.getRecentGroups(
			httpServletRequest);

		List<Group> mySiteGroups = _getMySiteGroups(
			recentGroups, resourceRequest, themeDisplay);

		int count = recentGroups.size() + mySiteGroups.size();

		if (count <= 1) {
			return sitesJSONObject;
		}

		if (ListUtil.isNotEmpty(recentGroups)) {
			sitesJSONObject.put(
				"recentSites",
				_getSitesJSONArray(
					ListUtil.subList(recentGroups, 0, _MAX_SITES),
					resourceRequest, themeDisplay));
		}

		if (ListUtil.isNotEmpty(mySiteGroups) &&
			(recentGroups.size() < _MAX_SITES)) {

			sitesJSONObject.put(
				"mySites",
				_getSitesJSONArray(
					ListUtil.subList(
						mySiteGroups, 0, _MAX_SITES - recentGroups.size()),
					resourceRequest, themeDisplay));
		}

		if (count > _MAX_SITES) {
			sitesJSONObject.put(
				"viewAllURL",
				_getViewAllURL(resourceRequest, resourceResponse));
		}

		return sitesJSONObject;
	}

	private String _getViewAllURL(
		ResourceRequest resourceRequest, ResourceResponse resourceResponse) {

		SiteItemSelectorCriterion siteItemSelectorCriterion =
			new SiteItemSelectorCriterion();

		siteItemSelectorCriterion.setDesiredItemSelectorReturnTypes(
			new URLItemSelectorReturnType());

		return String.valueOf(
			_itemSelector.getItemSelectorURL(
				RequestBackedPortletURLFactoryUtil.create(resourceRequest),
				resourceResponse.getNamespace() + "selectSite",
				siteItemSelectorCriterion));
	}

	private boolean _hasGroupURL(
			Group group, ResourceRequest resourceRequest,
			ThemeDisplay themeDisplay)
		throws Exception {

		Layout layout = _layoutLocalService.fetchFirstLayout(
			group.getGroupId(), false,
			LayoutConstants.DEFAULT_PARENT_LAYOUT_ID);

		if (layout != null) {
			return Validator.isNotNull(
				_groupURLProvider.getGroupURL(group, resourceRequest));
		}

		Layout privateLayout = _layoutLocalService.fetchFirstLayout(
			group.getGroupId(), true, LayoutConstants.DEFAULT_PARENT_LAYOUT_ID);

		if ((privateLayout != null) &&
			!LayoutPermissionUtil.contains(
				themeDisplay.getPermissionChecker(), privateLayout, true,
				ActionKeys.VIEW)) {

			return false;
		}

		return Validator.isNotNull(
			_groupURLProvider.getGroupURL(group, resourceRequest));
	}

	private boolean _isApplicationMenuApp(ResourceRequest resourceRequest) {
		String selectedPortletId = ParamUtil.getString(
			resourceRequest, "selectedPortletId");

		if (Validator.isNull(selectedPortletId) ||
			!_panelCategoryHelper.isApplicationsMenuApp(selectedPortletId)) {

			return false;
		}

		return true;
	}

	private boolean _isShowAllSites(PermissionChecker permissionChecker) {
		if (permissionChecker.isCompanyAdmin() ||
			GroupPermissionUtil.contains(permissionChecker, ActionKeys.VIEW)) {

			return true;
		}

		return false;
	}

	private void _processPanelCategories(
			List<PanelCategory> applicationsMenuPanelCategories,
			HttpServletRequest httpServletRequest,
			JSONArray panelCategoriesJSONArray, String selectedPortletId,
			ThemeDisplay themeDisplay)
		throws Exception {

		String selectedCategoryKey = _getSelectedCategoryKey(selectedPortletId);

		for (PanelCategory panelCategory : applicationsMenuPanelCategories) {
			PanelApp panelApp = _panelAppRegistry.getFirstAvailablePanelApp(
				panelCategory.getKey(), themeDisplay.getPermissionChecker(),
				themeDisplay.getScopeGroup());

			if (panelApp == null) {
				continue;
			}

			panelCategoriesJSONArray.put(
				JSONUtil.put(
					"active",
					StringUtil.equals(
						panelCategory.getKey(), selectedCategoryKey)
				).put(
					"homeURL", panelApp.getPortletURL(httpServletRequest)
				).put(
					"key", panelCategory.getKey()
				).put(
					"label", panelCategory.getLabel(themeDisplay.getLocale())
				));
		}
	}

	private static final int _MAX_SITES = 3;

	@Reference
	private GroupLocalService _groupLocalService;

	@Reference
	private GroupURLProvider _groupURLProvider;

	@Reference
	private ItemSelector _itemSelector;

	@Reference
	private JSONFactory _jsonFactory;

	@Reference
	private LayoutLocalService _layoutLocalService;

	@Reference
	private PanelAppRegistry _panelAppRegistry;

	private PanelCategoryHelper _panelCategoryHelper;

	@Reference
	private Portal _portal;

	@Reference(
		policy = ReferencePolicy.DYNAMIC,
		policyOption = ReferencePolicyOption.GREEDY
	)
	private volatile RecentGroupManager _recentGroupManager;

}