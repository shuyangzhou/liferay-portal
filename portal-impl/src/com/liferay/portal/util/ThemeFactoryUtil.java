/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.util;

import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.PrefsPropsUtil;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.PropsUtil;

/**
 * @author Harrison Schueler
 */
public class ThemeFactoryUtil {

	public static String getDefaultRegularThemeId(long companyId) {
		String defaultRegularThemeId = PrefsPropsUtil.getString(
			companyId, PropsKeys.DEFAULT_REGULAR_THEME_ID);

		if (defaultRegularThemeId.equals(
				PropsUtil.get(PropsKeys.DEFAULT_REGULAR_THEME_ID)) &&
			(FeatureFlagManagerUtil.isEnabled(companyId, "LPD-57922") ||
			 FeatureFlagManagerUtil.isEnabled(companyId, "LPD-84497"))) {

			defaultRegularThemeId = "prism_WAR_prismtheme";
		}

		return PortalUtil.getJsSafePortletId(defaultRegularThemeId);
	}

}