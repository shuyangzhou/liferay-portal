/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.frontend.internal.account.model;

import java.util.List;

/**
 * @author Alessio Antonio Rendina
 */
public class OrderList {

	public OrderList(List<Order> orders, int count) {
		this(count, null, orders, true);
	}

	public OrderList(String[] errorMessages) {
		this(0, errorMessages, null, false);
	}

	public int getCount() {
		return _count;
	}

	public String[] getErrorMessages() {
		return _errorMessages;
	}

	public List<Order> getOrders() {
		return _orders;
	}

	public boolean getSuccess() {
		return _success;
	}

	private OrderList(
		int count, String[] errorMessages, List<Order> orders,
		boolean success) {

		_count = count;
		_errorMessages = errorMessages;
		_orders = orders;
		_success = success;
	}

	private final int _count;
	private final String[] _errorMessages;
	private final List<Order> _orders;
	private final boolean _success;

}