/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.machine.learning.internal.recommendation.info.collection.provider;

import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class
	ProductInteractionCommerceMLRecommendationRelatedInfoItemCollectionProviderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetLabel() {
		ProductInteractionCommerceMLRecommendationRelatedInfoItemCollectionProvider
			productInteractionCommerceMLRecommendationRelatedInfoItemCollectionProvider =
				new ProductInteractionCommerceMLRecommendationRelatedInfoItemCollectionProvider();

		ReflectionTestUtil.setFieldValue(
			productInteractionCommerceMLRecommendationRelatedInfoItemCollectionProvider,
			"_language",
			ProxyUtil.newProxyInstance(
				Language.class.getClassLoader(),
				new Class<?>[] {Language.class},
				(proxy, method, args) -> {
					String name = method.getName();

					if (name.equals("get")) {
						return "translated-" + args[1];
					}

					throw new UnsupportedOperationException(name);
				}));

		Assert.assertEquals(
			"translated-you-may-also-like-product-recommendations",
			productInteractionCommerceMLRecommendationRelatedInfoItemCollectionProvider.
				getLabel(LocaleUtil.US));
	}

}