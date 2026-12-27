/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.util;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactoryUtil;

import java.util.List;
import java.util.function.Function;

/**
 * @author Brian Wing Shun Chan
 */
public class Autocomplete {

	public static <T> JSONArray arrayToJSONArray(
		List<? extends T> list, Function<T, ?> textFunction,
		Function<T, ?> valueFunction) {

		String[][] array = new String[list.size()][2];

		for (int i = 0; i < list.size(); i++) {
			T bean = list.get(i);

			Object text = textFunction.apply(bean);

			if (text == null) {
				text = StringPool.BLANK;
			}

			array[i][0] = text.toString();

			Object value = valueFunction.apply(bean);

			if (value == null) {
				value = StringPool.BLANK;
			}

			array[i][1] = value.toString();
		}

		return arrayToJSONArray(array, -1);
	}

	public static JSONArray arrayToJSONArray(String[][] array, int max) {
		if (max <= 0) {
			max = array.length;
		}

		JSONArray jsonArray = JSONFactoryUtil.createJSONArray();

		for (int i = 0; (i < array.length) && (i < max); i++) {
			jsonArray.put(
				HashMapBuilder.put(
					"text", array[i][0]
				).put(
					"value", array[i][1]
				).build());
		}

		return jsonArray;
	}

}