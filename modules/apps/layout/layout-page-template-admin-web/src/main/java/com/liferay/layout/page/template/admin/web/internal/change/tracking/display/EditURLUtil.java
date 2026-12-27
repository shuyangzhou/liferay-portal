/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.page.template.admin.web.internal.change.tracking.display;

import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.service.LayoutLocalService;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Constants;
import com.liferay.portal.kernel.util.HttpComponentsUtil;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class EditURLUtil {

	public static String getEditURL(
			HttpServletRequest httpServletRequest,
			LayoutLocalService layoutLocalService, long plid, Portal portal)
		throws PortalException {

		Layout layout = layoutLocalService.fetchLayout(plid);

		if (layout == null) {
			return null;
		}

		Layout draftLayout = layout.fetchDraftLayout();

		if (draftLayout == null) {
			draftLayout = layout;
		}

		return HttpComponentsUtil.addParameters(
			portal.getLayoutFullURL(
				draftLayout,
				(ThemeDisplay)httpServletRequest.getAttribute(
					WebKeys.THEME_DISPLAY)),
			"p_l_back_url", portal.getCurrentURL(httpServletRequest),
			"p_l_mode", Constants.EDIT);
	}

}