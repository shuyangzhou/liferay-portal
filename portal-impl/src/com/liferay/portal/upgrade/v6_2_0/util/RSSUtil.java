/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.upgrade.v6_2_0.util;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.PropsKeys;
import com.liferay.portal.kernel.util.PropsUtil;
import com.liferay.portal.kernel.util.StringUtil;

/**
 * @author Sergio González
 */
public class RSSUtil {

	public static String getFeedType(String type, double version) {
		return type + StringPool.UNDERLINE + version;
	}

	public static String getFormatType(String format) {
		if (format == null) {
			return _FORMAT_DEFAULT;
		}

		int x = format.indexOf("atom");

		if (x >= 0) {
			return "atom";
		}

		int y = format.indexOf("rss");

		if (y >= 0) {
			return "rss";
		}

		return _FORMAT_DEFAULT;
	}

	public static double getFormatVersion(String format) {
		if (format == null) {
			return _VERSION_DEFAULT;
		}

		int x = format.indexOf("10");

		if (x >= 0) {
			return 1.0;
		}

		int y = format.indexOf("20");

		if (y >= 0) {
			return 2.0;
		}

		return _VERSION_DEFAULT;
	}

	private static final String _FORMAT_DEFAULT;

	private static final double _VERSION_DEFAULT;

	static {
		String[] parts = StringUtil.split(
			PropsUtil.get(PropsKeys.RSS_FEED_TYPE_DEFAULT),
			StringPool.UNDERLINE);

		if (parts.length == 2) {
			_FORMAT_DEFAULT = GetterUtil.getString(parts[0], "atom");
			_VERSION_DEFAULT = GetterUtil.getDouble(parts[1], 1.0);
		}
		else {
			_FORMAT_DEFAULT = "atom";
			_VERSION_DEFAULT = 1.0;
		}
	}

}