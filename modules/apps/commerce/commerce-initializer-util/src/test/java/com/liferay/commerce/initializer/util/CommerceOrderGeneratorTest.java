/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.initializer.util;

import com.liferay.commerce.product.model.CPInstanceUnitOfMeasure;
import com.liferay.commerce.product.model.CPInstanceUnitOfMeasureWrapper;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.math.BigDecimal;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CommerceOrderGeneratorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testRandomQuantity() {
		CommerceOrderGenerator commerceOrderGenerator =
			new CommerceOrderGenerator();

		for (int index = 0; index < 100; index++) {
			BigDecimal quantity = ReflectionTestUtil.invoke(
				commerceOrderGenerator, "_randomQuantity",
				new Class<?>[] {
					BigDecimal.class, BigDecimal.class,
					CPInstanceUnitOfMeasure.class
				},
				BigDecimal.valueOf(3), BigDecimal.valueOf(9),
				new CPInstanceUnitOfMeasureWrapper(null) {

					@Override
					public BigDecimal getIncrementalOrderQuantity() {
						return BigDecimal.valueOf(2);
					}

				});

			Assert.assertTrue(quantity.compareTo(BigDecimal.valueOf(3)) >= 0);
			Assert.assertTrue(quantity.compareTo(BigDecimal.valueOf(9)) <= 0);

			BigDecimal remainder = quantity.remainder(BigDecimal.valueOf(2));

			Assert.assertEquals(0, remainder.signum());
		}
	}

}