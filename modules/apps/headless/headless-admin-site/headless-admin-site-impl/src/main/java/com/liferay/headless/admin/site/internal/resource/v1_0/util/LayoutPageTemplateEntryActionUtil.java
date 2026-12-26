/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.admin.site.internal.resource.v1_0.util;

import com.liferay.layout.page.template.constants.LayoutPageTemplateActionKeys;
import com.liferay.layout.page.template.constants.LayoutPageTemplateConstants;
import com.liferay.layout.page.template.model.LayoutPageTemplateEntry;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.vulcan.util.ActionUtil;

import jakarta.ws.rs.core.UriInfo;

import java.util.Map;

/**
 * @author Shuyang Zhou
 */
public class LayoutPageTemplateEntryActionUtil {

	public static Map<String, Map<String, String>> getDesignLibraryActions(
		Object contextScopeChecker, String designLibraryExternalReferenceCode,
		LayoutPageTemplateEntry layoutPageTemplateEntry,
		boolean markableAsDefault,
		ModelResourcePermission<LayoutPageTemplateEntry>
			modelResourcePermission,
		Class<?> resourceClass, String schemaName, UriInfo uriInfo) {

		Map<String, String> templateParameterMap = HashMapBuilder.put(
			"designLibraryExternalReferenceCode",
			designLibraryExternalReferenceCode
		).put(
			StringUtil.lowerCaseFirstLetter(schemaName) +
				"ExternalReferenceCode",
			layoutPageTemplateEntry.getExternalReferenceCode()
		).build();

		return HashMapBuilder.<String, Map<String, String>>put(
			() -> {
				if (!layoutPageTemplateEntry.isDraft()) {
					return "copy";
				}

				return null;
			},
			() -> _addCopyAction(
				contextScopeChecker, layoutPageTemplateEntry,
				"postDesignLibrary" + schemaName + "Copy", resourceClass,
				templateParameterMap, uriInfo)
		).put(
			() -> {
				if (!layoutPageTemplateEntry.isDraft()) {
					return "copyWithPermission";
				}

				return null;
			},
			() -> _addCopyAction(
				contextScopeChecker, layoutPageTemplateEntry,
				"postDesignLibrary" + schemaName + "CopyWithPermission",
				resourceClass, templateParameterMap, uriInfo)
		).put(
			"delete",
			_addAction(
				ActionKeys.DELETE, contextScopeChecker, layoutPageTemplateEntry,
				"deleteDesignLibrary" + schemaName, modelResourcePermission,
				resourceClass, templateParameterMap, uriInfo)
		).put(
			"get",
			_addAction(
				ActionKeys.VIEW, contextScopeChecker, layoutPageTemplateEntry,
				"getDesignLibrary" + schemaName, modelResourcePermission,
				resourceClass, templateParameterMap, uriInfo)
		).put(
			() -> {
				if (markableAsDefault && layoutPageTemplateEntry.isApproved() &&
					!layoutPageTemplateEntry.isDefaultTemplate()) {

					return "markAsDefault";
				}

				return null;
			},
			() -> _addAction(
				ActionKeys.UPDATE, contextScopeChecker, layoutPageTemplateEntry,
				"postDesignLibrary" + schemaName + "MarkAsDefault",
				modelResourcePermission, resourceClass, templateParameterMap,
				uriInfo)
		).put(
			"permissions",
			_addAction(
				ActionKeys.PERMISSIONS, contextScopeChecker,
				layoutPageTemplateEntry,
				"getDesignLibrary" + schemaName + "PermissionsPage",
				modelResourcePermission, resourceClass, templateParameterMap,
				uriInfo)
		).put(
			() -> {
				if (layoutPageTemplateEntry.isDefaultTemplate()) {
					return "unmarkAsDefault";
				}

				return null;
			},
			() -> _addAction(
				ActionKeys.UPDATE, contextScopeChecker, layoutPageTemplateEntry,
				"postDesignLibrary" + schemaName + "UnmarkAsDefault",
				modelResourcePermission, resourceClass, templateParameterMap,
				uriInfo)
		).put(
			"update",
			_addAction(
				ActionKeys.UPDATE, contextScopeChecker, layoutPageTemplateEntry,
				"patchDesignLibrary" + schemaName, modelResourcePermission,
				resourceClass, templateParameterMap, uriInfo)
		).build();
	}

	private static Map<String, String> _addAction(
		String actionName, Object contextScopeChecker,
		LayoutPageTemplateEntry layoutPageTemplateEntry, String methodName,
		ModelResourcePermission<LayoutPageTemplateEntry>
			modelResourcePermission,
		Class<?> resourceClass, Map<String, String> templateParameterMap,
		UriInfo uriInfo) {

		return ActionUtil.addAction(
			actionName, resourceClass,
			layoutPageTemplateEntry.getLayoutPageTemplateEntryId(), methodName,
			contextScopeChecker, modelResourcePermission, templateParameterMap,
			uriInfo);
	}

	private static Map<String, String> _addCopyAction(
		Object contextScopeChecker,
		LayoutPageTemplateEntry layoutPageTemplateEntry, String methodName,
		Class<?> resourceClass, Map<String, String> templateParameterMap,
		UriInfo uriInfo) {

		return ActionUtil.addAction(
			LayoutPageTemplateActionKeys.ADD_LAYOUT_PAGE_TEMPLATE_ENTRY,
			resourceClass, layoutPageTemplateEntry.getGroupId(), methodName,
			contextScopeChecker, null,
			LayoutPageTemplateConstants.RESOURCE_NAME,
			layoutPageTemplateEntry.getGroupId(), templateParameterMap,
			uriInfo);
	}

}