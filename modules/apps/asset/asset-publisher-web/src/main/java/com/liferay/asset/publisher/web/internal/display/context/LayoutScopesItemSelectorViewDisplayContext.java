/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.asset.publisher.web.internal.display.context;

import com.liferay.item.selector.criteria.group.criterion.GroupItemSelectorCriterion;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.service.GroupLocalServiceUtil;
import com.liferay.portal.kernel.service.LayoutLocalServiceUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.site.search.GroupSearch;

import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author Eudaldo Alonso
 */
public class LayoutScopesItemSelectorViewDisplayContext
	extends BaseItemSelectorViewDisplayContext {

	public LayoutScopesItemSelectorViewDisplayContext(
		GroupItemSelectorCriterion groupItemSelectorCriterion,
		HttpServletRequest httpServletRequest, PortletURL portletURL) {

		super(httpServletRequest, portletURL);

		_groupItemSelectorCriterion = groupItemSelectorCriterion;
	}

	@Override
	public long getGroupId() {
		long groupId = super.getGroupId();

		if (groupId <= 0) {
			ThemeDisplay themeDisplay =
				(ThemeDisplay)httpServletRequest.getAttribute(
					WebKeys.THEME_DISPLAY);

			return themeDisplay.getScopeGroupId();
		}

		return groupId;
	}

	@Override
	public GroupSearch getGroupSearch() throws Exception {
		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		long groupId = getGroupId();

		GroupSearch groupSearch = new GroupSearch(
			getPortletRequest(), portletURL);

		groupSearch.setResultsAndTotal(
			() -> _filterLayoutGroups(
				GroupLocalServiceUtil.getGroups(
					themeDisplay.getCompanyId(), Layout.class.getName(),
					groupId, groupSearch.getStart(), groupSearch.getEnd()),
				_groupItemSelectorCriterion.isPrivateLayout()),
			GroupLocalServiceUtil.getGroupsCount(
				themeDisplay.getCompanyId(), Layout.class.getName(), groupId));

		return groupSearch;
	}

	@Override
	public boolean isShowSearch() {
		return false;
	}

	private List<Group> _filterLayoutGroups(
			List<Group> groups, boolean privateLayout)
		throws Exception {

		long[] excludedGroupIds =
			_groupItemSelectorCriterion.getExcludedGroupIds();

		return TransformUtil.transform(
			groups,
			group -> {
				if (!group.isLayout() ||
					ArrayUtil.contains(excludedGroupIds, group.getGroupId())) {

					return null;
				}

				Layout layout = LayoutLocalServiceUtil.getLayout(
					group.getClassPK());

				if (layout.isPrivateLayout() == privateLayout) {
					return group;
				}

				return null;
			});
	}

	private final GroupItemSelectorCriterion _groupItemSelectorCriterion;

}