/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.analytics.settings.rest.internal.util;

import com.liferay.analytics.settings.configuration.AnalyticsConfiguration;
import com.liferay.analytics.settings.rest.constants.FieldAccountConstants;
import com.liferay.analytics.settings.rest.constants.FieldPeopleConstants;
import com.liferay.portal.kernel.util.ArrayUtil;

/**
 * @author Shuyang Zhou
 */
public class SyncedFieldNamesUtil {

	public static String[] getAccountFieldNames(
		AnalyticsConfiguration analyticsConfiguration) {

		return _getOrDefault(
			FieldAccountConstants.FIELD_ACCOUNT_DEFAULTS,
			analyticsConfiguration.syncedAccountFieldNames());
	}

	public static String[] getContactFieldNames(
		AnalyticsConfiguration analyticsConfiguration) {

		return _getOrDefault(
			FieldPeopleConstants.FIELD_CONTACT_DEFAULTS,
			analyticsConfiguration.syncedContactFieldNames());
	}

	public static String[] getUserFieldNames(
		AnalyticsConfiguration analyticsConfiguration) {

		return _getOrDefault(
			FieldPeopleConstants.FIELD_USER_DEFAULTS,
			analyticsConfiguration.syncedUserFieldNames());
	}

	private static String[] _getOrDefault(
		String[] defaultFieldNames, String[] fieldNames) {

		if (ArrayUtil.isEmpty(fieldNames)) {
			return defaultFieldNames;
		}

		return fieldNames;
	}

}