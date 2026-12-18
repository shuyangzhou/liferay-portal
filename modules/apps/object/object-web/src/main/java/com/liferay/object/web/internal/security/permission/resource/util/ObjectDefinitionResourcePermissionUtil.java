/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.web.internal.security.permission.resource.util;

import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.rest.dto.v1_0.ObjectEntry;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermissionRegistryUtil;

/**
 * @author Guilherme Camacho
 */
public class ObjectDefinitionResourcePermissionUtil {

	public static boolean hasModelResourcePermission(
			boolean defaultStorageType, String className, Long objectEntryId,
			String actionId)
		throws PortalException {

		if (!defaultStorageType) {
			return true;
		}

		ModelResourcePermission<com.liferay.object.model.ObjectEntry>
			modelResourcePermission =
				ModelResourcePermissionRegistryUtil.getModelResourcePermission(
					className);

		return modelResourcePermission.contains(
			PermissionThreadLocal.getPermissionChecker(), objectEntryId,
			actionId);
	}

	public static boolean hasModelResourcePermission(
			ObjectDefinition objectDefinition, ObjectEntry objectEntry,
			String actionId)
		throws PortalException {

		return hasModelResourcePermission(
			objectDefinition.isDefaultStorageType(),
			objectDefinition.getClassName(), objectEntry.getId(), actionId);
	}

}