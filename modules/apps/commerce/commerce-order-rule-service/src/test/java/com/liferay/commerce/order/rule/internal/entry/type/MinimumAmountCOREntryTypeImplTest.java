/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.order.rule.internal.entry.type;

import com.liferay.commerce.currency.model.CommerceCurrency;
import com.liferay.commerce.currency.service.CommerceCurrencyLocalService;
import com.liferay.commerce.model.CommerceOrder;
import com.liferay.commerce.order.rule.constants.COREntryConstants;
import com.liferay.commerce.order.rule.model.COREntry;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class MinimumAmountCOREntryTypeImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testEvaluateWithOrderCurrency() throws Exception {
		MinimumAmountCOREntryTypeImpl minimumAmountCOREntryTypeImpl =
			new MinimumAmountCOREntryTypeImpl();

		CommerceCurrency ruleCommerceCurrency = _createCommerceCurrency(
			RandomTestUtil.randomString(), BigDecimal.ONE);

		ReflectionTestUtil.setFieldValue(
			minimumAmountCOREntryTypeImpl, "_commerceCurrencyLocalService",
			ProxyUtil.newProxyInstance(
				CommerceCurrencyLocalService.class.getClassLoader(),
				new Class<?>[] {CommerceCurrencyLocalService.class},
				(proxy, method, arguments) -> {
					String methodName = method.getName();

					if (methodName.equals("getCommerceCurrency")) {
						return ruleCommerceCurrency;
					}

					throw new UnsupportedOperationException(methodName);
				}));

		COREntry corEntry = _createCOREntry(
			"100", ruleCommerceCurrency.getCode());

		CommerceCurrency orderCommerceCurrency = _createCommerceCurrency(
			RandomTestUtil.randomString(), new BigDecimal("0.9"));

		Assert.assertFalse(
			minimumAmountCOREntryTypeImpl.evaluate(
				corEntry,
				_createCommerceOrder(
					orderCommerceCurrency, new BigDecimal("89.99"))));
		Assert.assertTrue(
			minimumAmountCOREntryTypeImpl.evaluate(
				corEntry,
				_createCommerceOrder(
					orderCommerceCurrency, new BigDecimal("90"))));
		Assert.assertTrue(
			minimumAmountCOREntryTypeImpl.evaluate(
				corEntry,
				_createCommerceOrder(
					orderCommerceCurrency, new BigDecimal("95"))));
	}

	private COREntry _createCOREntry(String amount, String currencyCode) {
		String typeSettings = UnicodePropertiesBuilder.create(
			true
		).put(
			COREntryConstants.TYPE_MINIMUM_ORDER_AMOUNT_FIELD_AMOUNT, amount
		).put(
			COREntryConstants.TYPE_MINIMUM_ORDER_AMOUNT_FIELD_APPLY_TO,
			COREntryConstants.
				TYPE_MINIMUM_ORDER_AMOUNT_FIELD_APPLY_TO_ORDER_SUBTOTAL
		).put(
			COREntryConstants.TYPE_MINIMUM_ORDER_AMOUNT_FIELD_CURRENCY_CODE,
			currencyCode
		).buildString();

		return (COREntry)ProxyUtil.newProxyInstance(
			COREntry.class.getClassLoader(), new Class<?>[] {COREntry.class},
			(proxy, method, arguments) -> {
				String methodName = method.getName();

				if (methodName.equals("getTypeSettings")) {
					return typeSettings;
				}

				throw new UnsupportedOperationException(methodName);
			});
	}

	private CommerceCurrency _createCommerceCurrency(
		String code, BigDecimal rate) {

		return (CommerceCurrency)ProxyUtil.newProxyInstance(
			CommerceCurrency.class.getClassLoader(),
			new Class<?>[] {CommerceCurrency.class},
			(proxy, method, arguments) -> {
				String methodName = method.getName();

				if (methodName.equals("getCode")) {
					return code;
				}

				if (methodName.equals("getRate")) {
					return rate;
				}

				if (methodName.equals("round")) {
					BigDecimal value = (BigDecimal)arguments[0];

					return value.setScale(2, RoundingMode.HALF_EVEN);
				}

				throw new UnsupportedOperationException(methodName);
			});
	}

	private CommerceOrder _createCommerceOrder(
		CommerceCurrency commerceCurrency, BigDecimal subtotal) {

		return (CommerceOrder)ProxyUtil.newProxyInstance(
			CommerceOrder.class.getClassLoader(),
			new Class<?>[] {CommerceOrder.class},
			(proxy, method, arguments) -> {
				String methodName = method.getName();

				if (methodName.equals("getCommerceCurrency")) {
					return commerceCurrency;
				}

				if (methodName.equals("getCompanyId")) {
					return RandomTestUtil.randomLong();
				}

				if (methodName.equals("getSubtotal") ||
					methodName.equals("getTotal")) {

					return subtotal;
				}

				throw new UnsupportedOperationException(methodName);
			});
	}

}