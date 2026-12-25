/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.frontend.internal.account.model;

import java.util.List;

/**
 * @author Alessio Antonio Rendina
 */
public class AccountOrganizationList {

	public AccountOrganizationList(
		List<AccountOrganization> organizations, int count) {

		this(count, null, organizations, true);
	}

	public AccountOrganizationList(String[] errorMessages) {
		this(0, errorMessages, null, false);
	}

	public int getCount() {
		return _count;
	}

	public String[] getErrorMessages() {
		return _errorMessages;
	}

	public List<AccountOrganization> getOrganizations() {
		return _organizations;
	}

	public boolean getSuccess() {
		return _success;
	}

	private AccountOrganizationList(
		int count, String[] errorMessages,
		List<AccountOrganization> organizations, boolean success) {

		_count = count;
		_errorMessages = errorMessages;
		_organizations = organizations;
		_success = success;
	}

	private final int _count;
	private final String[] _errorMessages;
	private final List<AccountOrganization> _organizations;
	private final boolean _success;

}