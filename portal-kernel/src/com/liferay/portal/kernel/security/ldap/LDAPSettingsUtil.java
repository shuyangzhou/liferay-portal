/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.security.ldap;

import com.liferay.portal.kernel.module.service.Snapshot;

/**
 * @author Edward Han
 */
public class LDAPSettingsUtil {

	public static String[] getErrorPasswordHistoryKeywords(long companyId) {
		LDAPSettings ldapSettings = _ldapSettingsSnapshot.get();

		return ldapSettings.getErrorPasswordHistoryKeywords(companyId);
	}

	public static boolean isPasswordPolicyEnabled(long companyId) {
		LDAPSettings ldapSettings = _ldapSettingsSnapshot.get();

		return ldapSettings.isPasswordPolicyEnabled(companyId);
	}

	public static boolean isPasswordPolicyEnabled(
		long ldapServerId, long companyId) {

		LDAPSettings ldapSettings = _ldapSettingsSnapshot.get();

		return ldapSettings.isPasswordPolicyEnabled(ldapServerId, companyId);
	}

	private static final Snapshot<LDAPSettings> _ldapSettingsSnapshot =
		new Snapshot<>(LDAPSettingsUtil.class, LDAPSettings.class);

}