/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.memberships.web.internal.display.context;

import com.liferay.depot.util.DepotRoleUtil;
import com.liferay.portal.kernel.dao.search.EmptyOnClickRowChecker;
import com.liferay.portal.kernel.dao.search.RowChecker;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.service.GroupLocalServiceUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portlet.usersadmin.util.UsersAdminUtil;
import com.liferay.site.memberships.web.internal.util.DepotRolesUtil;

import jakarta.portlet.RenderRequest;
import jakarta.portlet.RenderResponse;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author Eudaldo Alonso
 */
public class RolesDisplayContext extends BaseRolesDisplayContext {

	public RolesDisplayContext(
		HttpServletRequest httpServletRequest, RenderRequest renderRequest,
		RenderResponse renderResponse) {

		super(httpServletRequest, renderRequest, renderResponse);
	}

	@Override
	protected List<Role> filterRoles(
			List<Role> roles, ThemeDisplay themeDisplay)
		throws PortalException {

		Group group = GroupLocalServiceUtil.fetchGroup(getGroupId());

		if (group.isDepot()) {
			return DepotRoleUtil.filter(
				getGroupId(),
				DepotRolesUtil.filterGroupRoles(
					themeDisplay.getPermissionChecker(), getGroupId(), roles));
		}

		return UsersAdminUtil.filterGroupRoles(
			themeDisplay.getPermissionChecker(), getGroupId(), roles);
	}

	@Override
	protected String getMVCPath() {
		return "/site_roles.jsp";
	}

	@Override
	protected RowChecker getRowChecker() {
		return new EmptyOnClickRowChecker(renderResponse) {
			{
				setRowIds("rowIdsRole");
			}
		};
	}

}