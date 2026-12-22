/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.search.web.internal.util;

import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPSpecificationOptionFacetsUtilTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetCPSpecificationOptionKeyFromIndexFieldName() {
		_testGetCPSpecificationOptionKeyFromIndexFieldName(
			"shoe-size", "ca_ES_VALENCIA");
		_testGetCPSpecificationOptionKeyFromIndexFieldName(
			"shoe-size", "en_US");
		_testGetCPSpecificationOptionKeyFromIndexFieldName(
			"shoe_size", "en_US");
	}

	private void _testGetCPSpecificationOptionKeyFromIndexFieldName(
		String key, String languageId) {

		Assert.assertEquals(
			key,
			CPSpecificationOptionFacetsUtil.
				getCPSpecificationOptionKeyFromIndexFieldName(
					CPSpecificationOptionFacetsUtil.getIndexFieldName(
						key, languageId)));
	}

}