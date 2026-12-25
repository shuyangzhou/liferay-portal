/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.account.admin.web.internal.portlet.action.util;

import com.liferay.account.constants.AccountPortletKeys;
import com.liferay.portal.kernel.service.PortletPreferencesLocalService;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.PortletKeys;
import com.liferay.portal.kernel.util.PrefsParamUtil;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.portlet.PortletRequest;

/**
 * @author Shuyang Zhou
 */
public class AutomaticSiteMembershipUtil {

	public static boolean isEnabled(
		PortletPreferencesLocalService portletPreferencesLocalService,
		PortletRequest portletRequest) {

		String portletId = PortalUtil.getPortletId(portletRequest);

		if (!portletId.equals(AccountPortletKeys.ACCOUNT_ENTRIES_MANAGEMENT)) {
			return false;
		}

		ThemeDisplay themeDisplay = (ThemeDisplay)portletRequest.getAttribute(
			WebKeys.THEME_DISPLAY);

		return PrefsParamUtil.getBoolean(
			portletPreferencesLocalService.getPreferences(
				themeDisplay.getCompanyId(), PortletKeys.PREFS_OWNER_ID_DEFAULT,
				PortletKeys.PREFS_OWNER_TYPE_LAYOUT, themeDisplay.getPlid(),
				portletId),
			portletRequest, "enableAutomaticSiteMembership", true);
	}

}