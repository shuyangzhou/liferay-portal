/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.web.internal.search;

/**
 * @author Andrea Di Giorgi
 */
public class CommerceOrderDisplayTerms {

	public static final String ADVANCE_STATUS = "advanceStatus";

	public static final String CHANNEL = "channel";

	public static final String COMMERCE_ACCOUNT_ID = "commerceAccountId";

	public static final String END_CREATE_DATE = "endCreateDate";

	public static final String END_CREATE_DATE_DAY = END_CREATE_DATE + "Day";

	public static final String END_CREATE_DATE_MONTH =
		END_CREATE_DATE + "Month";

	public static final String END_CREATE_DATE_YEAR = END_CREATE_DATE + "Year";

	public static final String ORDER_STATUS = "orderStatus";

	public static final String START_CREATE_DATE = "startCreateDate";

	public static final String START_CREATE_DATE_DAY =
		START_CREATE_DATE + "Day";

	public static final String START_CREATE_DATE_MONTH =
		START_CREATE_DATE + "Month";

	public static final String START_CREATE_DATE_YEAR =
		START_CREATE_DATE + "Year";

	public static final String[] VALID_TERMS = {
		ADVANCE_STATUS, CHANNEL, COMMERCE_ACCOUNT_ID, END_CREATE_DATE,
		END_CREATE_DATE_DAY, END_CREATE_DATE_MONTH, END_CREATE_DATE_YEAR,
		ORDER_STATUS, START_CREATE_DATE, START_CREATE_DATE_DAY,
		START_CREATE_DATE_MONTH, START_CREATE_DATE_YEAR
	};

}