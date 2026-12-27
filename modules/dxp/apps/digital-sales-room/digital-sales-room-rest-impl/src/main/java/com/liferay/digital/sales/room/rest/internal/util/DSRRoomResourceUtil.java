/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.sales.room.rest.internal.util;

import com.liferay.object.exception.ObjectEntryExpirationDateException;
import com.liferay.object.model.ObjectDefinition;
import com.liferay.object.model.ObjectEntry;
import com.liferay.object.service.ObjectEntryService;
import com.liferay.portal.kernel.security.permission.ActionKeys;
import com.liferay.portal.kernel.security.permission.PermissionChecker;
import com.liferay.portal.kernel.security.permission.PermissionThreadLocal;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermission;
import com.liferay.portal.kernel.security.permission.resource.ModelResourcePermissionRegistryUtil;
import com.liferay.portal.kernel.service.permission.GroupPermissionUtil;
import com.liferay.portal.kernel.util.MapUtil;

import java.util.Date;

/**
 * @author Shuyang Zhou
 */
public class DSRRoomResourceUtil {

	public static ObjectEntry getObjectEntry(
			ObjectEntryService objectEntryService, long roomId)
		throws Exception {

		ObjectEntry objectEntry = objectEntryService.getObjectEntry(roomId);

		ObjectDefinition objectDefinition = objectEntry.getObjectDefinition();

		ModelResourcePermission<ObjectEntry> modelResourcePermission =
			ModelResourcePermissionRegistryUtil.getModelResourcePermission(
				objectDefinition.getClassName());

		PermissionChecker permissionChecker =
			PermissionThreadLocal.getPermissionChecker();

		if (!modelResourcePermission.contains(
				permissionChecker, objectEntry, ActionKeys.UPDATE)) {

			GroupPermissionUtil.check(
				permissionChecker,
				MapUtil.getLong(objectEntry.getValues(), "siteId"),
				ActionKeys.ASSIGN_MEMBERS);
		}

		return objectEntry;
	}

	public static void validateExpirationDate(Date expirationDate)
		throws ObjectEntryExpirationDateException {

		if ((expirationDate != null) && expirationDate.before(new Date())) {
			throw new ObjectEntryExpirationDateException(
				"Expiration date must be a future date",
				"expiration-date-must-be-a-future-date");
		}
	}

}