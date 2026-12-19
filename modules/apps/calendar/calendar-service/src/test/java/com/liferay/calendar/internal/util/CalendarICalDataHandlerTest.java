/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.calendar.internal.util;

import com.liferay.calendar.recurrence.Recurrence;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Calendar;
import java.util.TimeZone;

import net.fortuna.ical4j.model.property.ExDate;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CalendarICalDataHandlerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testToICalExDate() {
		Recurrence recurrence = new Recurrence();
		TimeZone timeZone = TimeZone.getTimeZone("America/Los_Angeles");

		recurrence.addExceptionJCalendar(
			new Calendar.Builder(
			).setDate(
				2026, Calendar.JANUARY, 12
			).setTimeZone(
				timeZone
			).build());

		Calendar startJCalendar = new Calendar.Builder(
		).setDate(
			2026, Calendar.JANUARY, 5
		).setTimeOfDay(
			9, 0, 0
		).setTimeZone(
			timeZone
		).build();

		ExDate exDate = ReflectionTestUtil.invoke(
			new CalendarICalDataHandler(), "_toICalExDate",
			new Class<?>[] {Recurrence.class, long.class, TimeZone.class},
			recurrence, startJCalendar.getTimeInMillis(), timeZone);

		Assert.assertEquals("20260112T090000", exDate.getValue());
	}

}