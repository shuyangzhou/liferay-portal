/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.util.comparator;

import com.liferay.commerce.model.CommerceShipmentItem;
import com.liferay.portal.kernel.util.DateUtil;
import com.liferay.portal.kernel.util.OrderByComparator;

/**
 * @author Alessio Antonio Rendina
 */
public class CommerceShipmentItemCreateDateComparator
	extends OrderByComparator<CommerceShipmentItem> {

	public static final String ORDER_BY_ASC =
		"createDate ASC, commerceShipmentItemId ASC";

	public static final String ORDER_BY_DESC =
		"createDate DESC, commerceShipmentItemId DESC";

	public static final String[] ORDER_BY_FIELDS = {
		"createDate", "commerceShipmentItemId"
	};

	public static CommerceShipmentItemCreateDateComparator getInstance(
		boolean ascending) {

		if (ascending) {
			return _INSTANCE_ASCENDING;
		}

		return _INSTANCE_DESCENDING;
	}

	@Override
	public int compare(
		CommerceShipmentItem commerceShipmentItem1,
		CommerceShipmentItem commerceShipmentItem2) {

		int value = DateUtil.compareTo(
			commerceShipmentItem1.getCreateDate(),
			commerceShipmentItem2.getCreateDate());

		if (value == 0) {
			value = Long.compare(
				commerceShipmentItem1.getCommerceShipmentItemId(),
				commerceShipmentItem2.getCommerceShipmentItemId());
		}

		if (_ascending) {
			return value;
		}

		return Math.negateExact(value);
	}

	@Override
	public String getOrderBy() {
		if (_ascending) {
			return ORDER_BY_ASC;
		}

		return ORDER_BY_DESC;
	}

	@Override
	public String[] getOrderByFields() {
		return ORDER_BY_FIELDS;
	}

	@Override
	public boolean isAscending() {
		return _ascending;
	}

	private CommerceShipmentItemCreateDateComparator(boolean ascending) {
		_ascending = ascending;
	}

	private static final CommerceShipmentItemCreateDateComparator
		_INSTANCE_ASCENDING = new CommerceShipmentItemCreateDateComparator(
			true);

	private static final CommerceShipmentItemCreateDateComparator
		_INSTANCE_DESCENDING = new CommerceShipmentItemCreateDateComparator(
			false);

	private final boolean _ascending;

}