/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.internal.model.listener;

import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.model.impl.CommerceOrderImpl;
import com.liferay.commerce.service.CommerceOrderLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CommerceOrderModelListenerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		ReflectionTestUtil.setFieldValue(
			_commerceOrderModelListener, "_commerceOrderLocalService",
			ProxyUtil.newProxyInstance(
				CommerceOrderLocalService.class.getClassLoader(),
				new Class<?>[] {CommerceOrderLocalService.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("getCommerceOrder")) {
						return _customerCommerceOrder;
					}

					if (name.equals("updateCommerceOrder")) {
						_updatedCommerceOrders.add((CommerceOrder)args[0]);

						return args[0];
					}

					throw new UnsupportedOperationException(name);
				}));
	}

	@Test
	public void testOnAfterUpdateWithChangedAmounts() {
		CommerceOrder commerceOrder = _createCommerceOrder(
			Collections.emptyList());

		commerceOrder.setShippingAmount(new BigDecimal("5"));
		commerceOrder.setSubtotal(new BigDecimal("20"));
		commerceOrder.setTotal(new BigDecimal("25"));

		_commerceOrderModelListener.onAfterUpdate(
			_createCommerceOrder(
				Collections.singletonList(RandomTestUtil.randomLong())),
			commerceOrder);

		Assert.assertEquals(
			new BigDecimal("5"), _customerCommerceOrder.getShippingAmount());
		Assert.assertEquals(
			new BigDecimal("20"), _customerCommerceOrder.getSubtotal());
		Assert.assertEquals(
			new BigDecimal("25"), _customerCommerceOrder.getTotal());
		Assert.assertEquals(
			_updatedCommerceOrders.toString(), 1,
			_updatedCommerceOrders.size());
	}

	@Test
	public void testOnAfterUpdateWithChangedTotalDiscountAmount() {
		CommerceOrder commerceOrder = _createCommerceOrder(
			Collections.emptyList());

		commerceOrder.setTotalDiscountAmount(new BigDecimal("3"));

		_commerceOrderModelListener.onAfterUpdate(
			_createCommerceOrder(
				Collections.singletonList(RandomTestUtil.randomLong())),
			commerceOrder);

		Assert.assertEquals(
			new BigDecimal("3"),
			_customerCommerceOrder.getTotalDiscountAmount());
		Assert.assertEquals(
			_updatedCommerceOrders.toString(), 1,
			_updatedCommerceOrders.size());
	}

	@Test
	public void testOnAfterUpdateWithUnchangedAmounts() {
		_commerceOrderModelListener.onAfterUpdate(
			_createCommerceOrder(
				Collections.singletonList(RandomTestUtil.randomLong())),
			_createCommerceOrder(Collections.emptyList()));

		Assert.assertEquals(
			_updatedCommerceOrders.toString(), 0,
			_updatedCommerceOrders.size());
	}

	private CommerceOrder _createCommerceOrder(
		List<Long> customerCommerceOrderIds) {

		CommerceOrder commerceOrder = new CommerceOrderImpl() {

			@Override
			public List<Long> getCustomerCommerceOrderIds() {
				return customerCommerceOrderIds;
			}

		};

		commerceOrder.setShippingAmount(BigDecimal.ZERO);
		commerceOrder.setShippingDiscountAmount(BigDecimal.ZERO);
		commerceOrder.setSubtotal(BigDecimal.ZERO);
		commerceOrder.setSubtotalDiscountAmount(BigDecimal.ZERO);
		commerceOrder.setTaxAmount(BigDecimal.ZERO);
		commerceOrder.setTotal(BigDecimal.ZERO);
		commerceOrder.setTotalDiscountAmount(BigDecimal.ZERO);

		return commerceOrder;
	}

	private final CommerceOrderModelListener _commerceOrderModelListener =
		new CommerceOrderModelListener();
	private final CommerceOrder _customerCommerceOrder = _createCommerceOrder(
		Collections.emptyList());
	private final List<CommerceOrder> _updatedCommerceOrders =
		new ArrayList<>();

}