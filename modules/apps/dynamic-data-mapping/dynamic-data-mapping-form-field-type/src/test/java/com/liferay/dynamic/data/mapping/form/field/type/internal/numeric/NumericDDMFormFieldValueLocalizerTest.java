/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.field.type.internal.numeric;

import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Marcos Martins
 */
public class NumericDDMFormFieldValueLocalizerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testLocalize() {
		String localizedValue = _numericDDMFormFieldValueLocalizer.localize(
			"1000.95", LocaleUtil.US);

		Assert.assertEquals("1000.95", localizedValue);

		Assert.assertEquals(
			"0123",
			_numericDDMFormFieldValueLocalizer.localize("0123", LocaleUtil.US));

		Assert.assertEquals(
			"-0.5",
			_numericDDMFormFieldValueLocalizer.localize("-0,5", LocaleUtil.US));
		Assert.assertEquals(
			"-0,50",
			_numericDDMFormFieldValueLocalizer.localize(
				"-0,50", LocaleUtil.GERMANY));

		Assert.assertEquals(
			"0.00000001",
			_numericDDMFormFieldValueLocalizer.localize("1E-8", LocaleUtil.US));

		Assert.assertEquals(
			"1,50",
			_numericDDMFormFieldValueLocalizer.localize(
				"1,50", LocaleUtil.GERMANY));
		Assert.assertEquals(
			"1.50",
			_numericDDMFormFieldValueLocalizer.localize("1,50", LocaleUtil.US));
		Assert.assertEquals(
			"1,50",
			_numericDDMFormFieldValueLocalizer.localize(
				"1.50", LocaleUtil.GERMANY));
		Assert.assertEquals(
			"1.50",
			_numericDDMFormFieldValueLocalizer.localize("1.50", LocaleUtil.US));
	}

	@Test
	public void testLocalizeWithEditingValueEndingWithPeriod() {
		String localizedValue = _numericDDMFormFieldValueLocalizer.localize(
			"1000.", LocaleUtil.US, true);

		Assert.assertEquals("1000.", localizedValue);
	}

	@Test
	public void testLocalizeWithLargeExponent() {
		Assert.assertEquals(
			"-1,5E-2000",
			_numericDDMFormFieldValueLocalizer.localize(
				"-1,5E-2000", LocaleUtil.US));
		Assert.assertEquals(
			"1E2000",
			_numericDDMFormFieldValueLocalizer.localize(
				"1E2000", LocaleUtil.US));
	}

	@Test
	public void testLocalizeWithNotEditingValueEndingWithPeriod() {
		String localizedValue = _numericDDMFormFieldValueLocalizer.localize(
			"1000.", LocaleUtil.US, false);

		Assert.assertEquals("1000", localizedValue);
	}

	private final NumericDDMFormFieldValueLocalizer
		_numericDDMFormFieldValueLocalizer =
			new NumericDDMFormFieldValueLocalizer();

}