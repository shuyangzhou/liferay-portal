/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.impl;

import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.exception.CPOptionValueKeyException;
import com.liferay.commerce.product.model.CPOption;
import com.liferay.commerce.product.model.CPOptionValue;
import com.liferay.commerce.product.model.impl.CPOptionImpl;
import com.liferay.commerce.product.model.impl.CPOptionValueImpl;
import com.liferay.commerce.product.service.persistence.CPOptionValuePersistence;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.FriendlyURLNormalizer;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Collections;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPOptionValueLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testUpdateCPOptionValueWithShortDateKey() throws Exception {
		_testUpdateCPOptionValueWithShortDateKey("1-15");
		_testUpdateCPOptionValueWithShortDateKey("1-15-2025-10-30-2-days");
	}

	private void _testUpdateCPOptionValueWithShortDateKey(String key)
		throws Exception {

		CPOption cpOption = new CPOptionImpl();

		cpOption.setCommerceOptionTypeKey(
			CPConstants.PRODUCT_OPTION_SELECT_DATE_KEY);

		CPOptionValue cpOptionValue = new CPOptionValueImpl() {

			@Override
			public CPOption getCPOption() {
				return cpOption;
			}

		};

		CPOptionValueLocalServiceImpl cpOptionValueLocalServiceImpl =
			new CPOptionValueLocalServiceImpl();

		ReflectionTestUtil.setFieldValue(
			cpOptionValueLocalServiceImpl, "_friendlyURLNormalizer",
			ProxyUtil.newProxyInstance(
				FriendlyURLNormalizer.class.getClassLoader(),
				new Class<?>[] {FriendlyURLNormalizer.class},
				(proxy, method, args) -> args[0]));
		ReflectionTestUtil.setFieldValue(
			cpOptionValueLocalServiceImpl, "cpOptionValuePersistence",
			ProxyUtil.newProxyInstance(
				CPOptionValuePersistence.class.getClassLoader(),
				new Class<?>[] {CPOptionValuePersistence.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("findByPrimaryKey")) {
						return cpOptionValue;
					}

					return null;
				}));

		try {
			cpOptionValueLocalServiceImpl.updateCPOptionValue(
				cpOptionValue.getCPOptionValueId(), Collections.emptyMap(), 0,
				key, new ServiceContext());

			Assert.fail();
		}
		catch (CPOptionValueKeyException cpOptionValueKeyException) {
			Assert.assertEquals(
				"Invalid key", cpOptionValueKeyException.getMessage());
		}
	}

}