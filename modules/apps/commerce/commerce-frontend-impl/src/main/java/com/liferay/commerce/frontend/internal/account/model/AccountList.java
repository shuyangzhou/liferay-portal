/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.frontend.internal.account.model;

import java.util.List;

/**
 * @author Alessio Antonio Rendina
 */
public class AccountList {

	public AccountList(List<Account> accounts, int count) {
		this(accounts, count, null, true);
	}

	public AccountList(String[] errorMessages) {
		this(null, 0, errorMessages, false);
	}

	public List<Account> getAccounts() {
		return _accounts;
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

	private AccountList(
		List<Account> accounts, int count, String[] errorMessages,
		boolean success) {

		_accounts = accounts;
		_count = count;
		_errorMessages = errorMessages;
		_success = success;
	}

	private final List<Account> _accounts;
	private final int _count;
	private final String[] _errorMessages;
	private final boolean _success;

}