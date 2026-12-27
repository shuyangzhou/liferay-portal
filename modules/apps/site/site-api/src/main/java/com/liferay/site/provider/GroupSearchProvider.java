/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.provider;

import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.GroupConstants;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.service.GroupLocalServiceUtil;
import com.liferay.portal.kernel.service.permission.GroupPermissionUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.LinkedHashMapBuilder;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.site.search.GroupSearch;

import jakarta.portlet.PortletRequest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/**
 * @author Julio Camarero
 */
public class GroupSearchProvider {

	public static void setResultsAndTotal(
			List<String> classNames, long[] excludedGroupIds,
			GroupSearch groupSearch, PortletRequest portletRequest)
		throws PortalException {

		setResultsAndTotal(
			ActionKeys.VIEW, classNames, excludedGroupIds, groupSearch,
			portletRequest);
	}

	public static void setResultsAndTotal(
			String actionId, List<String> classNames, long[] excludedGroupIds,
			GroupSearch groupSearch, PortletRequest portletRequest)
		throws PortalException {

		boolean filterManageableGroups = _isFilterManageableGroups(
			portletRequest);
		String keywords = ParamUtil.getString(portletRequest, "keywords");

		long parentGroupId = _getParentGroupId(
			filterManageableGroups, portletRequest);
		boolean search = Validator.isNotNull(keywords);

		if (!search && filterManageableGroups && (parentGroupId <= 0)) {
			groupSearch.setResultsAndTotal(
				ListUtil.sort(
					_getAllGroups(actionId, classNames, portletRequest),
					groupSearch.getOrderByComparator()));

			return;
		}

		long[] classNameIds = TransformUtil.transformToLongArray(
			classNames, PortalUtil::getClassNameId);
		LinkedHashMap<String, Object> groupParams = _getGroupParams(
			actionId, classNames, excludedGroupIds, filterManageableGroups,
			parentGroupId, portletRequest, search);
		ThemeDisplay themeDisplay = (ThemeDisplay)portletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		if (search) {
			groupSearch.setResultsAndTotal(
				() -> GroupLocalServiceUtil.search(
					themeDisplay.getCompanyId(), classNameIds, keywords,
					groupParams, groupSearch.getStart(), groupSearch.getEnd(),
					groupSearch.getOrderByComparator()),
				GroupLocalServiceUtil.searchCount(
					themeDisplay.getCompanyId(), classNameIds, keywords,
					new LinkedHashMap<>(groupParams)));
		}
		else {
			long groupId = ParamUtil.getLong(
				portletRequest, "groupId",
				GroupConstants.DEFAULT_PARENT_GROUP_ID);

			groupSearch.setResultsAndTotal(
				() -> GroupLocalServiceUtil.search(
					themeDisplay.getCompanyId(), classNameIds, groupId,
					keywords, groupParams, groupSearch.getStart(),
					groupSearch.getEnd(), groupSearch.getOrderByComparator()),
				GroupLocalServiceUtil.searchCount(
					themeDisplay.getCompanyId(), classNameIds, groupId,
					keywords, new LinkedHashMap<>(groupParams)));
		}
	}

	private static List<Group> _getAllGroups(
			String actionId, List<String> classNames,
			PortletRequest portletRequest)
		throws PortalException {

		ThemeDisplay themeDisplay = (ThemeDisplay)portletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		User user = themeDisplay.getUser();

		List<Group> groups = user.getMySiteGroups(
			ArrayUtil.toStringArray(classNames), QueryUtil.ALL_POS);

		long groupId = ParamUtil.getLong(
			portletRequest, "groupId", GroupConstants.DEFAULT_PARENT_GROUP_ID);

		if (groupId != GroupConstants.DEFAULT_PARENT_GROUP_ID) {
			groups.clear();

			groups.add(GroupLocalServiceUtil.getGroup(groupId));
		}

		if (actionId.equals(ActionKeys.VIEW)) {
			return groups;
		}

		List<Group> permittedGroups = new ArrayList<>(groups.size());

		PermissionChecker permissionChecker =
			themeDisplay.getPermissionChecker();

		for (Group group : groups) {
			if (!GroupPermissionUtil.contains(
					permissionChecker, group, actionId)) {

				continue;
			}

			permittedGroups.add(group);
		}

		return permittedGroups;
	}

	private static LinkedHashMap<String, Object> _getGroupParams(
			String actionId, List<String> classNames, long[] excludedGroupIds,
			boolean filterManageableGroups, long parentGroupId,
			PortletRequest portletRequest, boolean search)
		throws PortalException {

		LinkedHashMap<String, Object> groupParams =
			LinkedHashMapBuilder.<String, Object>put(
				"actionId", actionId
			).put(
				"excludedGroupIds", ListUtil.fromArray(excludedGroupIds)
			).put(
				"site", Boolean.TRUE
			).build();

		if (!search) {
			return groupParams;
		}

		if (filterManageableGroups) {
			groupParams.put(
				"groupsTree",
				_getAllGroups(actionId, classNames, portletRequest));

			ThemeDisplay themeDisplay =
				(ThemeDisplay)portletRequest.getAttribute(
					WebKeys.THEME_DISPLAY);

			User user = themeDisplay.getUser();

			groupParams.put("usersGroups", user.getUserId());
		}
		else if (parentGroupId > 0) {
			List<Group> groupsTree = ListUtil.fromArray(
				GroupLocalServiceUtil.getGroup(parentGroupId));

			groupParams.put("groupsTree", groupsTree);
		}

		return groupParams;
	}

	private static long _getParentGroupId(
		boolean filterManageableGroups, PortletRequest portletRequest) {

		Group group = null;

		long groupId = ParamUtil.getLong(
			portletRequest, "groupId", GroupConstants.DEFAULT_PARENT_GROUP_ID);

		if (groupId > 0) {
			group = GroupLocalServiceUtil.fetchGroup(groupId);
		}

		if (group != null) {
			return group.getGroupId();
		}

		if (filterManageableGroups) {
			return GroupConstants.ANY_PARENT_GROUP_ID;
		}

		return GroupConstants.DEFAULT_PARENT_GROUP_ID;
	}

	private static boolean _isFilterManageableGroups(
		PortletRequest portletRequest) {

		ThemeDisplay themeDisplay = (ThemeDisplay)portletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		PermissionChecker permissionChecker =
			themeDisplay.getPermissionChecker();

		if (permissionChecker.isCompanyAdmin() ||
			GroupPermissionUtil.contains(permissionChecker, ActionKeys.VIEW)) {

			return false;
		}

		return true;
	}

}