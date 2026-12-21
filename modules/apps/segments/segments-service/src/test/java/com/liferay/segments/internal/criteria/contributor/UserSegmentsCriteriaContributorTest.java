/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.segments.internal.criteria.contributor;

import com.liferay.petra.string.StringBundler;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.segments.criteria.Criteria;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class UserSegmentsCriteriaContributorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testContributeWithDateModified() {
		_assertContribute(
			"(dateModified ge 2025-01-08T00:00:00.000Z and dateModified le " +
				"2025-01-08T23:59:59.999Z) and (firstName eq 'Zoe')",
			"(dateModified eq 2025-01-08T00:00:00.000Z) and (firstName eq " +
				"'Zoe')");
		_assertContribute(
			StringBundler.concat(
				"(dateModified ge 2025-01-08T00:00:00.000Z and dateModified ",
				"le 2025-01-08T23:59:59.999Z) or (dateModified ge ",
				"2025-02-01T00:00:00.000Z and dateModified le ",
				"2025-02-01T23:59:59.999Z)"),
			"(dateModified eq 2025-01-08T00:00:00.000Z) or (dateModified eq " +
				"2025-02-01T00:00:00.000Z)");
	}

	private void _assertContribute(
		String expectedFilterString, String filterString) {

		Criteria criteria = new Criteria();

		_userSegmentsCriteriaContributor.contribute(
			criteria, filterString, Criteria.Conjunction.AND);

		Assert.assertEquals(
			expectedFilterString,
			criteria.getFilterString(Criteria.Type.MODEL));
	}

	private final UserSegmentsCriteriaContributor
		_userSegmentsCriteriaContributor =
			new UserSegmentsCriteriaContributor();

}