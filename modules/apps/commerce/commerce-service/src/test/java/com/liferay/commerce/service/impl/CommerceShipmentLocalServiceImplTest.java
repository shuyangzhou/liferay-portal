/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.service.impl;

import com.liferay.commerce.constants.CommerceShipmentConstants;
import com.liferay.commerce.internal.search.spi.model.query.contributor.CommerceShipmentModelPreFilterContributor;
import com.liferay.commerce.model.CommerceShipment;
import com.liferay.portal.kernel.dao.orm.QueryUtil;
import com.liferay.portal.kernel.search.BaseModelSearchResult;
import com.liferay.portal.kernel.search.SearchContext;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CommerceShipmentLocalServiceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetCommerceShipmentsWithShipmentStatuses()
		throws Exception {

		List<SearchContext> searchContexts = new ArrayList<>();

		CommerceShipmentLocalServiceImpl commerceShipmentLocalServiceImpl =
			new CommerceShipmentLocalServiceImpl() {

				@Override
				public BaseModelSearchResult<CommerceShipment>
					searchCommerceShipments(SearchContext searchContext) {

					searchContexts.add(searchContext);

					List<CommerceShipment> commerceShipments =
						Collections.emptyList();

					return new BaseModelSearchResult<>(commerceShipments, 0);
				}

			};

		commerceShipmentLocalServiceImpl.getCommerceShipments(
			RandomTestUtil.randomLong(),
			new long[] {RandomTestUtil.randomLong()}, null, null,
			new int[] {CommerceShipmentConstants.SHIPMENT_STATUS_SHIPPED},
			false, QueryUtil.ALL_POS, QueryUtil.ALL_POS);

		Assert.assertEquals(
			searchContexts.toString(), 1, searchContexts.size());

		CommerceShipmentModelPreFilterContributor
			commerceShipmentModelPreFilterContributor =
				new CommerceShipmentModelPreFilterContributor();

		BooleanFilter booleanFilter = new BooleanFilter();

		commerceShipmentModelPreFilterContributor.contribute(
			booleanFilter, null, searchContexts.get(0));

		Assert.assertTrue(booleanFilter.hasClauses());
	}

}