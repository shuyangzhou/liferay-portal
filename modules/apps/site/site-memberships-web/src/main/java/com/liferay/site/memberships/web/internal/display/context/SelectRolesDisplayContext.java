/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.memberships.web.internal.display.context;

import com.liferay.depot.util.DepotRoleUtil;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.role.RoleConstants;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.service.permission.RolePermissionUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;

import jakarta.portlet.RenderRequest;
import jakarta.portlet.RenderResponse;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Objects;

/**
 * @author Eudaldo Alonso
 */
public class SelectRolesDisplayContext extends BaseRolesDisplayContext {

	public SelectRolesDisplayContext(
		HttpServletRequest httpServletRequest, RenderRequest renderRequest,
		RenderResponse renderResponse) {

		super(httpServletRequest, renderRequest, renderResponse);
	}

	@Override
	protected List<Role> filterRoles(
			List<Role> roles, ThemeDisplay themeDisplay)
		throws PortalException {

		return DepotRoleUtil.filter(
			getGroupId(),
			TransformUtil.transform(
				roles,
				role -> {
					if (Objects.equals(
							role.getName(), RoleConstants.ORGANIZATION_USER) ||
						Objects.equals(
							role.getName(), RoleConstants.SITE_MEMBER) ||
						!RolePermissionUtil.contains(
							themeDisplay.getPermissionChecker(),
							themeDisplay.getScopeGroupId(), role.getRoleId(),
							ActionKeys.VIEW)) {

						return null;
					}

					return role;
				}));
	}

	@Override
	protected String getMVCPath() {
		return "/select_site_role.jsp";
	}

}