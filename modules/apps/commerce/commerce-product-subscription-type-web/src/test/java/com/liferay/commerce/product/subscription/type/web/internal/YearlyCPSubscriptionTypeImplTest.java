/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.subscription.type.web.internal;

import com.liferay.commerce.product.subscription.type.web.internal.constants.CPSubscriptionTypeConstants;
import com.liferay.portal.kernel.util.CalendarFactoryUtil;
import com.liferay.portal.kernel.util.TimeZoneUtil;
import com.liferay.portal.kernel.util.UnicodeProperties;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Calendar;
import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class YearlyCPSubscriptionTypeImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetSubscriptionNextIterationDate() {
		_testGetSubscriptionNextIterationDate(
			_getDate(10, Calendar.MARCH, 2027),
			_getDate(10, Calendar.MARCH, 2026),
			UnicodePropertiesBuilder.create(
				true
			).put(
				"yearlyMode",
				String.valueOf(CPSubscriptionTypeConstants.MODE_ORDER_DATE)
			).build());
		_testGetSubscriptionNextIterationDate(
			_getDate(15, Calendar.JANUARY, 2027),
			_getDate(10, Calendar.MARCH, 2026),
			_createUnicodeProperties(Calendar.JANUARY, 15));
		_testGetSubscriptionNextIterationDate(
			_getDate(28, Calendar.FEBRUARY, 2027),
			_getDate(30, Calendar.JANUARY, 2026),
			_createUnicodeProperties(Calendar.FEBRUARY, 29));
	}

	private UnicodeProperties _createUnicodeProperties(
		int month, int monthDay) {

		return UnicodePropertiesBuilder.create(
			true
		).put(
			"month", String.valueOf(month)
		).put(
			"monthDay", String.valueOf(monthDay)
		).put(
			"yearlyMode",
			String.valueOf(CPSubscriptionTypeConstants.MODE_EXACT_DAY_OF_YEAR)
		).build();
	}

	private Date _getDate(int day, int month, int year) {
		Calendar calendar = CalendarFactoryUtil.getCalendar(TimeZoneUtil.GMT);

		calendar.clear();
		calendar.set(year, month, day);

		return calendar.getTime();
	}

	private void _testGetSubscriptionNextIterationDate(
		Date expectedDate, Date lastIterationDate,
		UnicodeProperties unicodeProperties) {

		YearlyCPSubscriptionTypeImpl yearlyCPSubscriptionTypeImpl =
			new YearlyCPSubscriptionTypeImpl();

		Assert.assertEquals(
			expectedDate,
			yearlyCPSubscriptionTypeImpl.getSubscriptionNextIterationDate(
				TimeZoneUtil.GMT, 1, unicodeProperties, lastIterationDate));
	}

}