/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.percentage;

import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.math.BigDecimal;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class PercentageFormatterImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetLocalizedPercentage() {
		_assertLocalizedPercentage("0.5%", "0.5");
		_assertLocalizedPercentage("1%", "1");
		_assertLocalizedPercentage("100%", "100");
		_assertLocalizedPercentage("12.5%", "12.5");
	}

	private void _assertLocalizedPercentage(
		String expectedLocalizedPercentage, String percentage) {

		Assert.assertEquals(
			expectedLocalizedPercentage,
			_percentageFormatterImpl.getLocalizedPercentage(
				LocaleUtil.US, 2, 0, new BigDecimal(percentage)));
	}

	private final PercentageFormatterImpl _percentageFormatterImpl =
		new PercentageFormatterImpl();

}