/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.service.impl;

import com.liferay.portal.kernel.aop.InCompany;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Role;
import com.liferay.portal.kernel.model.UserGroup;
import com.liferay.portal.kernel.service.permission.UserGroupRolePermissionUtil;
import com.liferay.portal.service.base.UserGroupGroupRoleServiceBaseImpl;

/**
 * @author Brett Swaim
 * @author Akos Thurzo
 */
public class UserGroupGroupRoleServiceImpl
	extends UserGroupGroupRoleServiceBaseImpl {

	@Override
	public void addUserGroupGroupRoles(
			@InCompany(model = UserGroup.class) long userGroupId,
			@InCompany(model = Group.class) long groupId, long[] roleIds)
		throws PortalException {

		checkPermission(groupId, roleIds);

		userGroupGroupRoleLocalService.addUserGroupGroupRoles(
			userGroupId, groupId, roleIds);
	}

	@Override
	public void addUserGroupGroupRoles(
			long[] userGroupIds, @InCompany(model = Group.class) long groupId,
			@InCompany(model = Role.class) long roleId)
		throws PortalException {

		checkPermission(groupId, new long[] {roleId});

		userGroupGroupRoleLocalService.addUserGroupGroupRoles(
			userGroupIds, groupId, roleId);
	}

	@Override
	public void deleteUserGroupGroupRoles(
			@InCompany(model = UserGroup.class) long userGroupId,
			@InCompany(model = Group.class) long groupId, long[] roleIds)
		throws PortalException {

		checkPermission(groupId, roleIds);

		userGroupGroupRoleLocalService.deleteUserGroupGroupRoles(
			userGroupId, groupId, roleIds);
	}

	@Override
	public void deleteUserGroupGroupRoles(
			long[] userGroupIds, @InCompany(model = Group.class) long groupId,
			@InCompany(model = Role.class) long roleId)
		throws PortalException {

		checkPermission(groupId, new long[] {roleId});

		userGroupGroupRoleLocalService.deleteUserGroupGroupRoles(
			userGroupIds, groupId, roleId);
	}

	protected void checkPermission(long groupId, long[] roleIds)
		throws PortalException {

		for (long roleId : roleIds) {
			UserGroupRolePermissionUtil.check(
				getPermissionChecker(), groupId, roleId);
		}
	}

}