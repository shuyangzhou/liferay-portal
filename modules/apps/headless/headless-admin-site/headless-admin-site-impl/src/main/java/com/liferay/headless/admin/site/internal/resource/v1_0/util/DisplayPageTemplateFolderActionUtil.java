/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.admin.site.internal.resource.v1_0.util;

import com.liferay.headless.admin.site.internal.resource.v1_0.DisplayPageTemplateFolderResourceImpl;
import com.liferay.layout.page.template.model.LayoutPageTemplateCollection;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;

import jakarta.ws.rs.core.UriInfo;

import java.util.Map;

/**
 * @author Javier Moral
 */
public class DisplayPageTemplateFolderActionUtil {

	public static Map<String, Map<String, String>> getDesignLibraryActions(
		Object contextScopeChecker, String designLibraryExternalReferenceCode,
		LayoutPageTemplateCollection layoutPageTemplateCollection,
		ModelResourcePermission<LayoutPageTemplateCollection>
			modelResourcePermission,
		UriInfo uriInfo) {

		return LayoutPageTemplateCollectionActionUtil.getDesignLibraryActions(
			contextScopeChecker, designLibraryExternalReferenceCode,
			layoutPageTemplateCollection, modelResourcePermission,
			DisplayPageTemplateFolderResourceImpl.class,
			"DisplayPageTemplateFolder", uriInfo);
	}

}