/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.admin.web.internal.frontend.taglib.clay.servlet.taglib;

import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.model.LayoutConstants;
import com.liferay.portal.kernel.service.LayoutLocalServiceUtil;

import jakarta.portlet.PortletURL;

/**
 * @author Shuyang Zhou
 */
public class AddLayoutURLUtil {

	public static String getAddLayoutURL(
		PortletURL addLayoutURL, boolean emptyLayout, long selPlid) {

		if (selPlid == LayoutConstants.DEFAULT_PLID) {
			return addLayoutURL.toString();
		}

		Layout layout = LayoutLocalServiceUtil.fetchLayout(selPlid);

		if ((layout != null) && layout.isTypeEmpty()) {
			addLayoutURL.setParameter(
				"emptyLayout", String.valueOf(emptyLayout));
			addLayoutURL.setParameter(
				"externalReferenceCode", layout.getExternalReferenceCode());
		}

		return addLayoutURL.toString();
	}

}