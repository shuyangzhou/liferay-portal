/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.service.impl;

import com.liferay.commerce.product.exception.CPSpecificationOptionTitleException;
import com.liferay.commerce.product.model.CPSpecificationOption;
import com.liferay.commerce.product.model.impl.CPSpecificationOptionImpl;
import com.liferay.commerce.product.service.persistence.CPSpecificationOptionPersistence;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.FriendlyURLNormalizer;
import com.liferay.portal.kernel.util.LocaleThreadLocal;
import com.liferay.portal.kernel.util.LocaleUtil;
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
public class CPSpecificationOptionLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testUpdateCPSpecificationOptionToNewKeyWithoutDefaultTitle()
		throws Exception {

		LanguageUtil languageUtil = new LanguageUtil();

		languageUtil.setLanguage(
			(Language)ProxyUtil.newProxyInstance(
				Language.class.getClassLoader(),
				new Class<?>[] {Language.class},
				(proxy, method, args) -> {
					Assert.assertEquals("getLocale", method.getName());
					Assert.assertEquals("en_US", args[0]);

					return LocaleUtil.US;
				}));

		CPSpecificationOption cpSpecificationOption =
			new CPSpecificationOptionImpl() {

				@Override
				public String getDefaultLanguageId() {
					return "en_US";
				}

			};

		cpSpecificationOption.setCPSpecificationOptionId(
			RandomTestUtil.randomLong());

		CPSpecificationOptionLocalServiceImpl
			cpSpecificationOptionLocalServiceImpl =
				new CPSpecificationOptionLocalServiceImpl();

		ReflectionTestUtil.setFieldValue(
			cpSpecificationOptionLocalServiceImpl, "_friendlyURLNormalizer",
			ProxyUtil.newProxyInstance(
				FriendlyURLNormalizer.class.getClassLoader(),
				new Class<?>[] {FriendlyURLNormalizer.class},
				(proxy, method, args) -> args[0]));
		ReflectionTestUtil.setFieldValue(
			cpSpecificationOptionLocalServiceImpl,
			"cpSpecificationOptionPersistence",
			ProxyUtil.newProxyInstance(
				CPSpecificationOptionPersistence.class.getClassLoader(),
				new Class<?>[] {CPSpecificationOptionPersistence.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("findByPrimaryKey")) {
						return cpSpecificationOption;
					}

					Assert.assertEquals("fetchByC_K", methodName);

					return null;
				}));

		LocaleThreadLocal.setSiteDefaultLocale(LocaleUtil.US);

		try {
			cpSpecificationOptionLocalServiceImpl.updateCPSpecificationOption(
				null, cpSpecificationOption.getCPSpecificationOptionId(), 0,
				new long[0],
				Collections.singletonMap(
					LocaleUtil.GERMANY, RandomTestUtil.randomString()),
				Collections.emptyMap(), false, RandomTestUtil.randomString(), 0,
				true, new ServiceContext());

			Assert.fail();
		}
		catch (CPSpecificationOptionTitleException
					cpSpecificationOptionTitleException) {

			Assert.assertNull(cpSpecificationOptionTitleException.getMessage());
		}
		finally {
			LocaleThreadLocal.setSiteDefaultLocale(null);
		}
	}

}