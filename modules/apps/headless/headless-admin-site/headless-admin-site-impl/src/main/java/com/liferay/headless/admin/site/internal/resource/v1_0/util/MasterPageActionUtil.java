/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.admin.site.internal.resource.v1_0.util;

import com.liferay.headless.admin.site.internal.resource.v1_0.MasterPageResourceImpl;
import com.liferay.layout.page.template.model.LayoutPageTemplateEntry;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;

import jakarta.ws.rs.core.UriInfo;

import java.util.Map;

/**
 * @author Georgel Pop
 */
public class MasterPageActionUtil {

	public static Map<String, Map<String, String>> getDesignLibraryActions(
		Object contextScopeChecker, String designLibraryExternalReferenceCode,
		LayoutPageTemplateEntry layoutPageTemplateEntry,
		ModelResourcePermission<LayoutPageTemplateEntry>
			modelResourcePermission,
		UriInfo uriInfo) {

		return LayoutPageTemplateEntryActionUtil.getDesignLibraryActions(
			contextScopeChecker, designLibraryExternalReferenceCode,
			layoutPageTemplateEntry, true, modelResourcePermission,
			MasterPageResourceImpl.class, "MasterPage", uriInfo);
	}

}