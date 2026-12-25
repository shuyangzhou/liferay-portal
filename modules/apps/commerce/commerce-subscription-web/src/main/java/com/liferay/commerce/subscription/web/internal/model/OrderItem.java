/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.subscription.web.internal.model;

import java.math.BigDecimal;

/**
 * @author Luca Pellizzon
 */
public class OrderItem {

	public OrderItem(
		String sku, String name, String price, String discount,
		BigDecimal quantity, String total) {

		_sku = sku;
		_name = name;
		_price = price;
		_discount = discount;
		_quantity = quantity;
		_total = total;
	}

	public String getDiscount() {
		return _discount;
	}

	public String getName() {
		return _name;
	}

	public String getPrice() {
		return _price;
	}

	public BigDecimal getQuantity() {
		return _quantity;
	}

	public String getSku() {
		return _sku;
	}

	public String getTotal() {
		return _total;
	}

	private final String _discount;
	private final String _name;
	private final String _price;
	private final BigDecimal _quantity;
	private final String _sku;
	private final String _total;

}