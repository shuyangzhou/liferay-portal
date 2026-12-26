/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.admin.web.internal.util;

import com.liferay.design.library.util.DesignLibraryUtil;
import com.liferay.layout.page.template.model.LayoutPageTemplateCollection;
import com.liferay.layout.page.template.service.LayoutPageTemplateCollectionLocalServiceUtil;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.theme.ThemeDisplay;

/**
 * @author Jürgen Kappler
 */
public class LayoutPageTemplatePortletUtil {

	public static long getGroupId(
			long layoutPageTemplateCollectionId, ThemeDisplay themeDisplay)
		throws PortalException {

		LayoutPageTemplateCollection layoutPageTemplateCollection =
			LayoutPageTemplateCollectionLocalServiceUtil.
				fetchLayoutPageTemplateCollection(
					layoutPageTemplateCollectionId);

		if ((layoutPageTemplateCollection == null) ||
			(layoutPageTemplateCollection.getGroupId() ==
				themeDisplay.getScopeGroupId()) ||
			!DesignLibraryUtil.isConnectedDesignLibraryGroupId(
				layoutPageTemplateCollection.getGroupId(),
				themeDisplay.getScopeGroupId())) {

			return themeDisplay.getScopeGroupId();
		}

		return layoutPageTemplateCollection.getGroupId();
	}

}