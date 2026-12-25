/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.memberships.web.internal.util;

import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.service.GroupLocalServiceUtil;

import java.util.Locale;

/**
 * @author Alejandro Tardín
 */
public class GroupUtil {

	public static String getGroupTypeLabel(long groupId, Locale locale) {
		Group group = GroupLocalServiceUtil.fetchGroup(groupId);

		if (group.isDepot()) {
			return LanguageUtil.get(locale, "asset-library");
		}

		return LanguageUtil.get(locale, "site");
	}

}