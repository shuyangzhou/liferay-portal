/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.util;

import com.liferay.petra.function.UnsafeFunction;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.language.LanguageUtil;

/**
 * @author Akhash Ramprakash
 */
public class UniqueUtil {

	public static String getUniqueValue(
			String languageKey, int maxLength,
			UnsafeFunction<String, Boolean, PortalException> unsafeFunction,
			String value)
		throws PortalException {

		String languageValue = LanguageUtil.get(
			LocaleUtil.getSiteDefault(), languageKey);

		String uniqueValue = _appendSuffix(maxLength, languageValue, value);

		for (int i = 1;; i++) {
			if (unsafeFunction.apply(uniqueValue)) {
				return uniqueValue;
			}

			uniqueValue = _appendSuffix(
				maxLength, languageValue + StringPool.SPACE + i, value);
		}
	}

	public static String getUniqueValue(
			String languageKey,
			UnsafeFunction<String, Boolean, PortalException> unsafeFunction,
			String value)
		throws PortalException {

		return getUniqueValue(
			languageKey, Integer.MAX_VALUE, unsafeFunction, value);
	}

	private static String _appendSuffix(
		int maxLength, String suffix, String value) {

		String valueWithSuffix = StringUtil.appendParentheticalSuffix(
			value, suffix);

		int excessLength = valueWithSuffix.length() - maxLength;

		if (excessLength <= 0) {
			return valueWithSuffix;
		}

		return StringUtil.appendParentheticalSuffix(
			value.substring(0, value.length() - excessLength), suffix);
	}

}