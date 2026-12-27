/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.content.page.editor.web.internal.sidebar.panel;

import com.liferay.layout.security.permission.resource.LayoutContentModelResourcePermission;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.service.permission.LayoutPermission;

/**
 * @author Shuyang Zhou
 */
public class ContentPageEditorSidebarPanelUtil {

	public static boolean containsRestrictedUpdatePermission(
		LayoutPermission layoutPermission, PermissionChecker permissionChecker,
		long plid) {

		try {
			return layoutPermission.containsLayoutRestrictedUpdatePermission(
				permissionChecker, plid);
		}
		catch (Exception exception) {
			if (_log.isDebugEnabled()) {
				_log.debug(exception);
			}
		}

		return false;
	}

	public static boolean containsUpdatePermission(
		LayoutPermission layoutPermission,
		LayoutContentModelResourcePermission modelResourcePermission,
		PermissionChecker permissionChecker, long plid) {

		try {
			if (layoutPermission.containsLayoutUpdatePermission(
					permissionChecker, plid) ||
				modelResourcePermission.contains(
					permissionChecker, plid, ActionKeys.UPDATE)) {

				return true;
			}
		}
		catch (Exception exception) {
			if (_log.isDebugEnabled()) {
				_log.debug(exception);
			}
		}

		return false;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		ContentPageEditorSidebarPanelUtil.class);

}