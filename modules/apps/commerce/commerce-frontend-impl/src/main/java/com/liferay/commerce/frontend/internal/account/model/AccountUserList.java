/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.frontend.internal.account.model;

import java.util.List;

/**
 * @author Alessio Antonio Rendina
 */
public class AccountUserList {

	public AccountUserList(List<AccountUser> accountUsers, int count) {
		this(accountUsers, count, null, true);
	}

	public AccountUserList(String[] errorMessages) {
		this(null, 0, errorMessages, false);
	}

	public int getCount() {
		return _count;
	}

	public String[] getErrorMessages() {
		return _errorMessages;
	}

	public boolean getSuccess() {
		return _success;
	}

	public List<AccountUser> getUsers() {
		return _accountUsers;
	}

	private AccountUserList(
		List<AccountUser> accountUsers, int count, String[] errorMessages,
		boolean success) {

		_accountUsers = accountUsers;
		_count = count;
		_errorMessages = errorMessages;
		_success = success;
	}

	private final List<AccountUser> _accountUsers;
	private final int _count;
	private final String[] _errorMessages;
	private final boolean _success;

}