/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.impl;

import com.liferay.commerce.product.constants.CPConstants;
import com.liferay.commerce.product.exception.CPDefinitionOptionValueRelKeyException;
import com.liferay.commerce.product.model.CPDefinitionOptionRel;
import com.liferay.commerce.product.model.CPDefinitionOptionValueRel;
import com.liferay.commerce.product.model.impl.CPDefinitionOptionRelImpl;
import com.liferay.commerce.product.model.impl.CPDefinitionOptionValueRelImpl;
import com.liferay.commerce.product.service.persistence.CPDefinitionOptionValueRelPersistence;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.FriendlyURLNormalizer;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.math.BigDecimal;

import java.util.Collections;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPDefinitionOptionValueRelLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testUpdateCPDefinitionOptionValueRelWithShortDateKey()
		throws Exception {

		_testUpdateCPDefinitionOptionValueRelWithShortDateKey("1-15");
		_testUpdateCPDefinitionOptionValueRelWithShortDateKey(
			"1-15-2025-10-30-2-days");
	}

	private void _testUpdateCPDefinitionOptionValueRelWithShortDateKey(
			String key)
		throws Exception {

		CPDefinitionOptionRel cpDefinitionOptionRel =
			new CPDefinitionOptionRelImpl();

		cpDefinitionOptionRel.setCommerceOptionTypeKey(
			CPConstants.PRODUCT_OPTION_SELECT_DATE_KEY);

		CPDefinitionOptionValueRel cpDefinitionOptionValueRel =
			new CPDefinitionOptionValueRelImpl() {

				@Override
				public CPDefinitionOptionRel getCPDefinitionOptionRel() {
					return cpDefinitionOptionRel;
				}

			};

		CPDefinitionOptionValueRelLocalServiceImpl
			cpDefinitionOptionValueRelLocalServiceImpl =
				new CPDefinitionOptionValueRelLocalServiceImpl();

		ReflectionTestUtil.setFieldValue(
			cpDefinitionOptionValueRelLocalServiceImpl,
			"_friendlyURLNormalizer",
			ProxyUtil.newProxyInstance(
				FriendlyURLNormalizer.class.getClassLoader(),
				new Class<?>[] {FriendlyURLNormalizer.class},
				(proxy, method, args) -> args[0]));
		ReflectionTestUtil.setFieldValue(
			cpDefinitionOptionValueRelLocalServiceImpl,
			"cpDefinitionOptionValueRelPersistence",
			ProxyUtil.newProxyInstance(
				CPDefinitionOptionValueRelPersistence.class.getClassLoader(),
				new Class<?>[] {CPDefinitionOptionValueRelPersistence.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("findByPrimaryKey")) {
						return cpDefinitionOptionValueRel;
					}

					return null;
				}));

		try {
			cpDefinitionOptionValueRelLocalServiceImpl.
				updateCPDefinitionOptionValueRel(
					cpDefinitionOptionValueRel.
						getCPDefinitionOptionValueRelId(),
					0, key, Collections.emptyMap(), false, BigDecimal.ZERO, 0,
					BigDecimal.ONE, null, new ServiceContext());

			Assert.fail();
		}
		catch (CPDefinitionOptionValueRelKeyException
					cpDefinitionOptionValueRelKeyException) {

			Assert.assertEquals(
				"Invalid key",
				cpDefinitionOptionValueRelKeyException.getMessage());
		}
	}

}