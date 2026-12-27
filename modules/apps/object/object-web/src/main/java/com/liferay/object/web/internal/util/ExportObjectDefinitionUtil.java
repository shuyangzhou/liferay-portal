/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.web.internal.util;

import com.liferay.object.admin.rest.dto.v1_0.ObjectDefinition;
import com.liferay.object.admin.rest.dto.v1_0.util.ObjectDefinitionUtil;
import com.liferay.portal.kernel.feature.flag.FeatureFlagManagerUtil;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.security.auth.CompanyThreadLocal;

/**
 * @author Shuyang Zhou
 */
public class ExportObjectDefinitionUtil {

	public static void sanitize(JSONObject jsonObject) {
		JSONObjectSanitizerUtil.sanitize(
			jsonObject,
			new String[] {
				"dateCreated", "dateModified", "id", "listTypeDefinitionId",
				"objectDefinitionId", "objectDefinitionId1",
				"objectDefinitionId2", "objectFieldId", "objectRelationshipId",
				"titleObjectFieldId"
			});
	}

	public static JSONObject toJSONObject(
			JSONFactory jsonFactory, ObjectDefinition objectDefinition)
		throws JSONException {

		ObjectDefinitionUtil.prepareObjectDefinitionForExport(
			jsonFactory, objectDefinition);

		JSONObject jsonObject = jsonFactory.createJSONObject(
			objectDefinition.toString());

		if (!FeatureFlagManagerUtil.isEnabled(
				CompanyThreadLocal.getCompanyId(), "LPS-135430")) {

			jsonObject.remove("storageType");
		}

		sanitize(jsonObject);

		return jsonObject;
	}

}