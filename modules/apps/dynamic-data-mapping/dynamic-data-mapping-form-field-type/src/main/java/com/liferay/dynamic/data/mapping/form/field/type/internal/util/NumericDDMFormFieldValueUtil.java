/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.field.type.internal.util;

import java.math.BigDecimal;

/**
 * @author Shuyang Zhou
 */
public class NumericDDMFormFieldValueUtil {

	public static boolean hasLargeExponent(Number number) {
		if ((number instanceof BigDecimal bigDecimal) &&
			(Math.abs((long)bigDecimal.scale()) > 1000)) {

			return true;
		}

		return false;
	}

}