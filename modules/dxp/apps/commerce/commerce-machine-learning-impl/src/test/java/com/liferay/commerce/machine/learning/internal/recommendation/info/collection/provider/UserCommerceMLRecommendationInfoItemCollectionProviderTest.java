/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.machine.learning.internal.recommendation.info.collection.provider;

import com.liferay.commerce.product.model.CPDefinition;
import com.liferay.info.collection.provider.CollectionQuery;
import com.liferay.info.pagination.InfoPage;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class UserCommerceMLRecommendationInfoItemCollectionProviderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetCollectionInfoPage() {
		_assertEmpty();

		ServiceContextThreadLocal.pushServiceContext(new ServiceContext());

		try {
			_assertEmpty();
		}
		finally {
			ServiceContextThreadLocal.popServiceContext();
		}
	}

	private void _assertEmpty() {
		InfoPage<CPDefinition> infoPage =
			_userCommerceMLRecommendationInfoItemCollectionProvider.
				getCollectionInfoPage(new CollectionQuery());

		Assert.assertEquals(0, infoPage.getTotalCount());
	}

	private final UserCommerceMLRecommendationInfoItemCollectionProvider
		_userCommerceMLRecommendationInfoItemCollectionProvider =
			new UserCommerceMLRecommendationInfoItemCollectionProvider();

}