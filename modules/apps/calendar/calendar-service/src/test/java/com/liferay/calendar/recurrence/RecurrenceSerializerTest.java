/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.calendar.recurrence;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Arrays;
import java.util.Calendar;
import java.util.TimeZone;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class RecurrenceSerializerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDeserializeMonths() {
		String data = "RRULE:FREQ=YEARLY;INTERVAL=1;BYMONTH=1,12;BYDAY=2MO";

		Recurrence recurrence = RecurrenceSerializer.deserialize(
			data, TimeZone.getTimeZone(StringPool.UTC));

		Assert.assertEquals(
			Arrays.asList(Calendar.JANUARY, Calendar.DECEMBER),
			recurrence.getMonths());

		Assert.assertEquals(data, RecurrenceSerializer.serialize(recurrence));
	}

}