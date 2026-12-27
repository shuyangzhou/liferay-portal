/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.product.navigation.site.administration.internal.util;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Organization;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.util.PropsValues;
import com.liferay.site.manager.RecentGroupManager;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author Shuyang Zhou
 */
public class SiteSelectorUtil {

	public static boolean isShowSiteSelector(
			HttpServletRequest httpServletRequest,
			RecentGroupManager recentGroupManager, User user)
		throws PortalException {

		List<Group> mySiteGroups = user.getMySiteGroups(
			new String[] {
				Company.class.getName(), Group.class.getName(),
				Organization.class.getName()
			},
			PropsValues.MY_SITES_MAX_ELEMENTS);

		if (!mySiteGroups.isEmpty()) {
			return true;
		}

		List<Group> recentGroups = recentGroupManager.getRecentGroups(
			httpServletRequest);

		return !recentGroups.isEmpty();
	}

}