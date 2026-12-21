/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.servlet.context.helper.order;

import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.EnumMap;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class OrderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testIsAfterOthers() {
		Order order = new Order();

		EnumMap<Order.Path, String[]> routes = order.getRoutes();

		routes.put(Order.Path.AFTER, new String[] {"z", Order.OTHERS});

		Assert.assertTrue(order.isAfter("z"));
		Assert.assertTrue(order.isAfterOthers());
	}

	@Test
	public void testIsBeforeOthers() {
		Order order = new Order();

		EnumMap<Order.Path, String[]> routes = order.getRoutes();

		routes.put(Order.Path.BEFORE, new String[] {"z", Order.OTHERS});

		Assert.assertTrue(order.isBefore("z"));
		Assert.assertTrue(order.isBeforeOthers());
	}

}