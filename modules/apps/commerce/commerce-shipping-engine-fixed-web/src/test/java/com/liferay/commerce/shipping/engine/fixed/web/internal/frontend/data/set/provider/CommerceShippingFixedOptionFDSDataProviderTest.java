/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.shipping.engine.fixed.web.internal.frontend.data.set.provider;

import com.liferay.commerce.model.CommerceShippingMethodWrapper;
import com.liferay.commerce.service.CommerceShippingMethodLocalService;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOption;
import com.liferay.commerce.shipping.engine.fixed.model.CommerceShippingFixedOptionWrapper;
import com.liferay.commerce.shipping.engine.fixed.service.CommerceShippingFixedOptionService;
import com.liferay.commerce.shipping.engine.fixed.web.internal.model.ShippingFixedOption;
import com.liferay.frontend.data.set.provider.search.FDSKeywords;
import com.liferay.frontend.data.set.provider.search.FDSPagination;
import com.liferay.portal.kernel.model.Company;
import com.liferay.portal.kernel.search.Sort;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.List;
import java.util.Locale;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class CommerceShippingFixedOptionFDSDataProviderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetItems() throws Exception {
		CommerceShippingFixedOptionFDSDataProvider
			commerceShippingFixedOptionFDSDataProvider =
				new CommerceShippingFixedOptionFDSDataProvider();

		ReflectionTestUtil.setFieldValue(
			commerceShippingFixedOptionFDSDataProvider,
			"_commerceShippingFixedOptionService",
			ProxyUtil.newProxyInstance(
				CommerceShippingFixedOptionService.class.getClassLoader(),
				new Class<?>[] {CommerceShippingFixedOptionService.class},
				(proxy, method, args) -> ListUtil.fromArray(
					_createCommerceShippingFixedOption(1),
					_createCommerceShippingFixedOption(2))));
		ReflectionTestUtil.setFieldValue(
			commerceShippingFixedOptionFDSDataProvider,
			"_commerceShippingMethodLocalService",
			ProxyUtil.newProxyInstance(
				CommerceShippingMethodLocalService.class.getClassLoader(),
				new Class<?>[] {CommerceShippingMethodLocalService.class},
				(proxy, method, args) -> new CommerceShippingMethodWrapper(
					null) {

					@Override
					public long getGroupId() {
						return RandomTestUtil.randomLong();
					}

				}));

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		ThemeDisplay themeDisplay = new ThemeDisplay();

		themeDisplay.setCompany(
			(Company)ProxyUtil.newProxyInstance(
				Company.class.getClassLoader(), new Class<?>[] {Company.class},
				(proxy, method, args) -> RandomTestUtil.randomLong()));
		themeDisplay.setLocale(LocaleUtil.US);

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY, themeDisplay);

		List<ShippingFixedOption> shippingFixedOptions =
			commerceShippingFixedOptionFDSDataProvider.getItems(
				(FDSKeywords)ProxyUtil.newProxyInstance(
					FDSKeywords.class.getClassLoader(),
					new Class<?>[] {FDSKeywords.class},
					(proxy, method, args) -> null),
				(FDSPagination)ProxyUtil.newProxyInstance(
					FDSPagination.class.getClassLoader(),
					new Class<?>[] {FDSPagination.class},
					(proxy, method, args) -> 0),
				mockHttpServletRequest, new Sort("priority", true));

		ShippingFixedOption shippingFixedOption = shippingFixedOptions.get(0);

		Assert.assertEquals(2, shippingFixedOption.getPriority(), 0);

		shippingFixedOption = shippingFixedOptions.get(1);

		Assert.assertEquals(1, shippingFixedOption.getPriority(), 0);

		Assert.assertEquals(
			shippingFixedOptions.toString(), 2, shippingFixedOptions.size());
	}

	private CommerceShippingFixedOption _createCommerceShippingFixedOption(
		double priority) {

		return new CommerceShippingFixedOptionWrapper(null) {

			@Override
			public long getCommerceShippingFixedOptionId() {
				return RandomTestUtil.randomLong();
			}

			@Override
			public String getDescription(Locale locale) {
				return RandomTestUtil.randomString();
			}

			@Override
			public String getName(Locale locale) {
				return RandomTestUtil.randomString();
			}

			@Override
			public double getPriority() {
				return priority;
			}

		};
	}

}