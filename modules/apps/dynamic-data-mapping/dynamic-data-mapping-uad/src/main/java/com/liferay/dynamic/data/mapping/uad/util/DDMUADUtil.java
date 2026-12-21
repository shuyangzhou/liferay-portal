/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.uad.util;

import com.liferay.portal.kernel.util.Time;

import java.util.Date;
import java.util.Map;

/**
 * @author Gabriel Ibson
 * @author Marcos Martins
 */
public class DDMUADUtil {

	public static void formatCreateDate(Map<String, Object> fieldValues) {
		Date createDate = (Date)fieldValues.get("createDate");

		if (createDate != null) {
			fieldValues.put(
				"createDate",
				Time.getSimpleDate(createDate, "MMM dd yyyy 'at' HH:mm"));
		}
	}

}