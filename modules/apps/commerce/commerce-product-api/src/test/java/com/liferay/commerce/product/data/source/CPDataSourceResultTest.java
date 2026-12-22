/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.data.source;

import com.liferay.commerce.product.catalog.CPCatalogEntry;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPDataSourceResultTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testToString() {
		CPDataSourceResult cpDataSourceResult = new CPDataSourceResult(
			Collections.emptyList(), 0);

		Assert.assertEquals(
			"{data=[], length=0}", cpDataSourceResult.toString());

		cpDataSourceResult = new CPDataSourceResult(
			Arrays.asList(_getCPCatalogEntry("a"), _getCPCatalogEntry("b")), 2);

		Assert.assertEquals(
			"{data=[a, b], length=2}", cpDataSourceResult.toString());
	}

	private CPCatalogEntry _getCPCatalogEntry(String name) {
		return (CPCatalogEntry)ProxyUtil.newProxyInstance(
			CPCatalogEntry.class.getClassLoader(),
			new Class<?>[] {CPCatalogEntry.class},
			(proxy, method, args) -> {
				if (Objects.equals(method.getName(), "toString")) {
					return name;
				}

				return null;
			});
	}

}