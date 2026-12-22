/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.pricing.web.internal.frontend.data.set.provider;

import com.liferay.commerce.discount.constants.CommerceDiscountConstants;
import com.liferay.commerce.discount.model.CommerceDiscount;
import com.liferay.commerce.discount.service.CommerceDiscountService;
import com.liferay.commerce.pricing.web.internal.model.PricingClassDiscount;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.workflow.WorkflowConstants;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Arrays;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class CommercePricingClassDiscountFDSDataProviderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetItems() throws Exception {
		long commerceDiscountId1 = RandomTestUtil.randomLong();
		long commerceDiscountId2 = RandomTestUtil.randomLong();

		List<CommerceDiscount> commerceDiscounts = Arrays.asList(
			_createCommerceDiscount(commerceDiscountId1, false),
			_createCommerceDiscount(commerceDiscountId2, true));

		CommercePricingClassDiscountFDSDataProvider
			commercePricingClassDiscountFDSDataProvider =
				new CommercePricingClassDiscountFDSDataProvider();

		ReflectionTestUtil.setFieldValue(
			commercePricingClassDiscountFDSDataProvider,
			"_commerceDiscountService",
			ProxyUtil.newProxyInstance(
				CommerceDiscountService.class.getClassLoader(),
				new Class<?>[] {CommerceDiscountService.class},
				(proxy, method, args) -> commerceDiscounts));

		ReflectionTestUtil.setFieldValue(
			commercePricingClassDiscountFDSDataProvider, "_language",
			ProxyUtil.newProxyInstance(
				Language.class.getClassLoader(),
				new Class<?>[] {Language.class},
				(proxy, method, args) -> "translated-" + args[1]));

		List<PricingClassDiscount> pricingClassDiscounts =
			commercePricingClassDiscountFDSDataProvider.getItems(
				() -> null,
				(FDSPagination)ProxyUtil.newProxyInstance(
					FDSPagination.class.getClassLoader(),
					new Class<?>[] {FDSPagination.class},
					(proxy, method, args) -> 0),
				new MockHttpServletRequest(), null);

		PricingClassDiscount pricingClassDiscount = pricingClassDiscounts.get(
			0);

		Assert.assertEquals(
			commerceDiscountId1, pricingClassDiscount.getCommerceDiscountId());
		Assert.assertEquals(
			"translated-product-groups", pricingClassDiscount.getTarget());
		Assert.assertEquals(
			"translated-absolute", pricingClassDiscount.getType());

		pricingClassDiscount = pricingClassDiscounts.get(1);

		Assert.assertEquals(
			commerceDiscountId2, pricingClassDiscount.getCommerceDiscountId());
		Assert.assertEquals(
			"translated-product-groups", pricingClassDiscount.getTarget());
		Assert.assertEquals(
			"translated-percentage", pricingClassDiscount.getType());

		Assert.assertEquals(
			pricingClassDiscounts.toString(), 2, pricingClassDiscounts.size());
	}

	private CommerceDiscount _createCommerceDiscount(
		long commerceDiscountId, boolean usePercentage) {

		return (CommerceDiscount)ProxyUtil.newProxyInstance(
			CommerceDiscount.class.getClassLoader(),
			new Class<?>[] {CommerceDiscount.class},
			(proxy, method, args) -> {
				String methodName = method.getName();

				if (methodName.equals("getCommerceDiscountId")) {
					return commerceDiscountId;
				}

				if (methodName.equals("getStatus")) {
					return WorkflowConstants.STATUS_APPROVED;
				}

				if (methodName.equals("getTarget")) {
					return CommerceDiscountConstants.TARGET_PRODUCT_GROUPS;
				}

				if (methodName.equals("isUsePercentage")) {
					return usePercentage;
				}

				return null;
			});
	}

}