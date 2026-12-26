/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.increment;

import com.liferay.portal.kernel.test.rule.CodeCoverageAssertor;

import java.util.Date;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class OverrideIncrementTest {

	@ClassRule
	public static final CodeCoverageAssertor codeCoverageAssertor =
		CodeCoverageAssertor.INSTANCE;

	@Test
	public void testConstructorAndFactory() {
		Date date1 = new Date(1);

		DateOverrideIncrement dateOverrideIncrement1 =
			new DateOverrideIncrement(date1);

		Assert.assertEquals(date1, dateOverrideIncrement1.getValue());

		Date date2 = new Date(2);

		DateOverrideIncrement dateOverrideIncrement2 =
			dateOverrideIncrement1.createOverrideIncrement(date2);

		Assert.assertNotSame(dateOverrideIncrement1, dateOverrideIncrement2);
		Assert.assertEquals(date2, dateOverrideIncrement2.getValue());
	}

	@Test
	public void testIncreaseForNew() {
		Date date1 = new Date(1);

		DateOverrideIncrement dateOverrideIncrement = new DateOverrideIncrement(
			date1);

		Date date2 = new Date(2);

		OverrideIncrement<Date> overrideIncrement =
			dateOverrideIncrement.increaseForNew(date2);

		Assert.assertNotSame(dateOverrideIncrement, overrideIncrement);

		Assert.assertEquals(date1, dateOverrideIncrement.getValue());
		Assert.assertEquals(date2, overrideIncrement.getValue());

		overrideIncrement = dateOverrideIncrement.increaseForNew(new Date(0));

		Assert.assertNotSame(dateOverrideIncrement, overrideIncrement);

		Assert.assertEquals(date1, dateOverrideIncrement.getValue());
		Assert.assertEquals(date1, overrideIncrement.getValue());
	}

}