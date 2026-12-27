/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.workflow.web.internal.util.filter;

import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

/**
 * @author Leonardo Barros
 */
@RunWith(Parameterized.class)
public class KeywordsPredicateTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Parameterized.Parameters(
		name = "expectedResult={0}, keywords={1}, text={2}"
	)
	public static List<Object[]> data() {
		return Arrays.asList(
			new Object[][] {
				{true, "Single", "Single Approver"},
				{true, "Appr", "Single Approver"},
				{false, "Approver", "A Different Definition"},
				{true, "Single Approver", "Single Approver Definition"},
				{false, "Single Approver", "A Different Definition"},
				{true, "Single Approver", "Single Approver by Default"},
				{true, "", "Single Approver"}
			});
	}

	@Test
	public void testFilter() {
		KeywordsPredicate<String> keywordsPredicate = new KeywordsPredicate<>(
			Function.identity(), keywords);

		Assert.assertEquals(expectedResult, keywordsPredicate.test(text));
	}

	@Parameterized.Parameter
	public boolean expectedResult;

	@Parameterized.Parameter(1)
	public String keywords;

	@Parameterized.Parameter(2)
	public String text;

}