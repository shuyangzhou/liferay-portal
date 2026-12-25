/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.util;

import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Igor Beslic
 * @author Brian Wing Shun Chan
 */
public class CPJSONUtil {

	public static JSONArray getJSONArray(JSONObject jsonObject, String key) {
		JSONArray jsonArray = jsonObject.getJSONArray(key);

		if (jsonArray != null) {
			return jsonArray;
		}

		return JSONUtil.put(jsonObject.getString(key));
	}

	public static boolean isEmpty(String json) {
		if (Validator.isNull(json) || Objects.equals(json, "[]") ||
			Objects.equals(json, "{}")) {

			return true;
		}

		return false;
	}

	public static JSONArray toJSONArray(
		Map<String, List<String>>
			cpDefinitionOptionRelKeysCPDefinitionOptionValueRelKeys) {

		JSONArray jsonArray = JSONFactoryUtil.createJSONArray();

		for (Map.Entry<String, List<String>> entry :
				cpDefinitionOptionRelKeysCPDefinitionOptionValueRelKeys.
					entrySet()) {

			List<String> value = entry.getValue();

			jsonArray.put(
				JSONUtil.put(
					"key", entry.getKey()
				).put(
					"skuOptionName", value.get(0)
				).put(
					"skuOptionValueNames",
					JSONFactoryUtil.createJSONArray(
						Collections.singletonList(value.get(1)))
				).put(
					"value",
					JSONFactoryUtil.createJSONArray(
						Collections.singletonList(value.get(2)))
				));
		}

		return jsonArray;
	}

	public static JSONArray toJSONArray(String json) throws JSONException {
		if (JSONUtil.isJSONArray(json)) {
			return JSONFactoryUtil.createJSONArray(json);
		}

		return JSONUtil.put(JSONFactoryUtil.createJSONObject(json));
	}

}