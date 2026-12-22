/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.model.listener;

import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.CommerceOrderItem;
import com.liferay.commerce.model.impl.CommerceOrderImpl;
import com.liferay.commerce.model.impl.CommerceOrderItemImpl;
import com.liferay.commerce.order.engine.CommerceOrderEngine;
import com.liferay.commerce.service.CommerceOrderItemLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CommerceOrderItemModelListenerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testOnAfterUpdateWithChangedDiscountAmount() {
		CommerceOrderItemModelListener commerceOrderItemModelListener =
			new CommerceOrderItemModelListener();

		ReflectionTestUtil.setFieldValue(
			commerceOrderItemModelListener, "_commerceOrderEngine",
			ProxyUtil.newProxyInstance(
				CommerceOrderEngine.class.getClassLoader(),
				new Class<?>[] {CommerceOrderEngine.class},
				(proxy, method, args) -> null));

		CommerceOrderItem customerCommerceOrderItem =
			_createCommerceOrderItem();

		List<CommerceOrderItem> updatedCommerceOrderItems = new ArrayList<>();

		ReflectionTestUtil.setFieldValue(
			commerceOrderItemModelListener, "_commerceOrderItemLocalService",
			ProxyUtil.newProxyInstance(
				CommerceOrderItemLocalService.class.getClassLoader(),
				new Class<?>[] {CommerceOrderItemLocalService.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("getCommerceOrderItem")) {
						return customerCommerceOrderItem;
					}

					if (name.equals("updateCommerceOrderItem")) {
						updatedCommerceOrderItems.add(
							(CommerceOrderItem)args[0]);

						return args[0];
					}

					throw new UnsupportedOperationException(name);
				}));

		CommerceOrderItem commerceOrderItem = _createCommerceOrderItem();

		commerceOrderItem.setCustomerCommerceOrderItemId(
			RandomTestUtil.randomLong());
		commerceOrderItem.setDiscountAmount(new BigDecimal("5"));

		commerceOrderItemModelListener.onAfterUpdate(
			_createCommerceOrderItem(), commerceOrderItem);

		Assert.assertEquals(
			new BigDecimal("5"), customerCommerceOrderItem.getDiscountAmount());
		Assert.assertEquals(
			updatedCommerceOrderItems.toString(), 1,
			updatedCommerceOrderItems.size());
	}

	private CommerceOrderItem _createCommerceOrderItem() {
		CommerceOrder commerceOrder = new CommerceOrderImpl();

		CommerceOrderItem commerceOrderItem = new CommerceOrderItemImpl() {

			@Override
			public CommerceOrder getCommerceOrder() {
				return commerceOrder;
			}

		};

		commerceOrderItem.setDiscountAmount(BigDecimal.ZERO);
		commerceOrderItem.setFinalPrice(BigDecimal.ZERO);
		commerceOrderItem.setQuantity(BigDecimal.ONE);
		commerceOrderItem.setShippedQuantity(BigDecimal.ZERO);
		commerceOrderItem.setUnitPrice(BigDecimal.ZERO);

		return commerceOrderItem;
	}

}