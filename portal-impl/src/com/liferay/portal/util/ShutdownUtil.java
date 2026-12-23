/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.util;

import com.liferay.petra.string.StringPool;

import java.util.Date;

/**
 * @author Brian Wing Shun Chan
 */
public class ShutdownUtil {

	public static void cancel() {
		_date = null;
		_message = null;
	}

	public static long getInProcess() {
		Date date = _date;

		if (date == null) {
			return 0;
		}

		return date.getTime() - System.currentTimeMillis();
	}

	public static String getMessage() {
		return _message;
	}

	public static boolean isInProcess() {
		Date date = _date;

		if (date == null) {
			return false;
		}

		return date.after(new Date());
	}

	public static boolean isShutdown() {
		Date date = _date;

		if (date == null) {
			return false;
		}

		return date.before(new Date());
	}

	public static void shutdown(long milliseconds) {
		shutdown(milliseconds, StringPool.BLANK);
	}

	public static void shutdown(long milliseconds, String message) {
		_date = new Date(System.currentTimeMillis() + milliseconds);
		_message = message;
	}

	private static volatile Date _date;
	private static volatile String _message;

}