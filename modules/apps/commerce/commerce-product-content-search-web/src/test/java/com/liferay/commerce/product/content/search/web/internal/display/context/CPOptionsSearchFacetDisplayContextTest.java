/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.search.web.internal.display.context;

import com.liferay.commerce.product.model.CPOption;
import com.liferay.commerce.product.service.CPOptionLocalService;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Locale;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class CPOptionsSearchFacetDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetCPOptionNameInViewerLocale() throws Exception {
		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		mockHttpServletRequest.setAttribute(
			WebKeys.THEME_DISPLAY,
			new ThemeDisplay() {

				@Override
				public Locale getLocale() {
					return LocaleUtil.SPAIN;
				}

			});

		CPOptionsSearchFacetDisplayContext cpOptionsSearchFacetDisplayContext =
			new CPOptionsSearchFacetDisplayContext(
				(ConfigurationProvider)ProxyUtil.newProxyInstance(
					ConfigurationProvider.class.getClassLoader(),
					new Class<?>[] {ConfigurationProvider.class},
					(proxy, method, args) -> null),
				null, mockHttpServletRequest);

		CPOption cpOption = (CPOption)ProxyUtil.newProxyInstance(
			CPOption.class.getClassLoader(), new Class<?>[] {CPOption.class},
			(proxy, method, args) -> {
				Assert.assertEquals("getName", method.getName());

				return String.valueOf(args[0]);
			});

		cpOptionsSearchFacetDisplayContext.setCPOptionLocalService(
			(CPOptionLocalService)ProxyUtil.newProxyInstance(
				CPOptionLocalService.class.getClassLoader(),
				new Class<?>[] {CPOptionLocalService.class},
				(proxy, method, args) -> cpOption));

		Assert.assertEquals(
			LocaleUtil.SPAIN.toString(),
			cpOptionsSearchFacetDisplayContext.getCPOptionName(
				0, "en_US_ATTRIBUTE_size_VALUES_NAMES"));
	}

}