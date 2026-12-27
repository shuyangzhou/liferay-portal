/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.fragment.internal.util;

import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.StringUtil;

import java.util.function.Predicate;

/**
 * @author Shuyang Zhou
 */
public class FragmentKeyUtil {

	public static String generateKey(
		int maxLength, String name, Predicate<String> predicate) {

		String key = StringUtil.replace(
			getKey(name), CharPool.SPACE, CharPool.DASH);

		int count = 0;
		String curKey = key;

		while (predicate.test(curKey)) {
			String suffix = StringPool.DASH + count++;

			int endIndex = Math.min(key.length(), maxLength - suffix.length());

			curKey = key.substring(0, endIndex) + suffix;
		}

		return curKey;
	}

	public static String getKey(String key) {
		if (key == null) {
			return StringPool.BLANK;
		}

		return StringUtil.toLowerCase(key.trim());
	}

}