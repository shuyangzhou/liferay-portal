/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.internal.criteria.contributor.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Shuyang Zhou
 */
public class DateModifiedFilterStringUtil {

	public static String getDayRangeFilterString(String filterString) {
		Matcher matcher = _pattern.matcher(filterString);

		return matcher.replaceAll(
			"dateModified ge ${date}T00:00:00.000Z and dateModified le " +
				"${date}T23:59:59.999Z");
	}

	private static final Pattern _pattern = Pattern.compile(
		"dateModified eq (?<date>\\d{4}-\\d{2}-\\d{2})" +
			"T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z");

}