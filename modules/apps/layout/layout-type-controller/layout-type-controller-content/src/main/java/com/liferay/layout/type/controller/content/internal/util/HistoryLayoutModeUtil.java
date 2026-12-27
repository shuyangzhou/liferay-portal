/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.type.controller.content.internal.util;

import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class HistoryLayoutModeUtil {

	public static boolean isHistoryLayoutMode(
		HttpServletRequest httpServletRequest) {

		String layoutMode = ParamUtil.getString(httpServletRequest, "p_l_mode");

		if (!Constants.HISTORY.equals(layoutMode)) {
			return false;
		}

		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		if (themeDisplay == null) {
			return false;
		}

		Layout layout = themeDisplay.getLayout();

		if ((layout == null) || !layout.isDraftLayout() ||
			!layout.isTypeContent()) {

			return false;
		}

		return true;
	}

}