/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.internal.data.source;

import com.liferay.account.model.AccountEntry;
import com.liferay.commerce.constants.CommerceWebKeys;
import com.liferay.commerce.context.CommerceContext;
import com.liferay.commerce.product.catalog.CPCatalogEntry;
import com.liferay.commerce.product.constants.CPWebKeys;
import com.liferay.commerce.product.data.source.CPDataSourceResult;
import com.liferay.commerce.product.helper.CPDefinitionHelper;
import com.liferay.commerce.product.permission.CommerceProductViewPermission;
import com.liferay.commerce.shop.by.diagram.model.CSDiagramEntry;
import com.liferay.commerce.shop.by.diagram.service.CSDiagramEntryLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CSDiagramEntryCPDataSourceImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetResult() throws Exception {
		CSDiagramEntryCPDataSourceImpl csDiagramEntryCPDataSourceImpl =
			new CSDiagramEntryCPDataSourceImpl();

		ReflectionTestUtil.setFieldValue(
			csDiagramEntryCPDataSourceImpl, "_commerceProductViewPermission",
			_createProxy(
				CommerceProductViewPermission.class,
				Collections.singletonMap("contains", true)));
		ReflectionTestUtil.setFieldValue(
			csDiagramEntryCPDataSourceImpl, "_cpDefinitionHelper",
			_createProxy(
				CPDefinitionHelper.class,
				Collections.singletonMap(
					"getCPCatalogEntry",
					_createProxy(
						CPCatalogEntry.class, Collections.emptyMap()))));

		List<CSDiagramEntry> csDiagramEntries = new ArrayList<>();

		for (int index = 0; index < 5; index++) {
			csDiagramEntries.add(
				_createProxy(
					CSDiagramEntry.class,
					Collections.singletonMap(
						"getCPDefinitionId", (long)index)));
		}

		ReflectionTestUtil.setFieldValue(
			csDiagramEntryCPDataSourceImpl, "_csDiagramEntryLocalService",
			_createProxy(
				CSDiagramEntryLocalService.class,
				Collections.singletonMap(
					"getCPDefinitionRelatedCSDiagramEntries",
					csDiagramEntries)));
		ReflectionTestUtil.setFieldValue(
			csDiagramEntryCPDataSourceImpl, "_portal",
			_createProxy(Portal.class, Collections.emptyMap()));

		HttpServletRequest httpServletRequest = _getHttpServletRequest();

		CPDataSourceResult cpDataSourceResult =
			csDiagramEntryCPDataSourceImpl.getResult(httpServletRequest, 0, 2);

		List<CPCatalogEntry> cpCatalogEntries =
			cpDataSourceResult.getCPCatalogEntries();

		Assert.assertEquals(
			cpCatalogEntries.toString(), 2, cpCatalogEntries.size());

		Assert.assertEquals(5, cpDataSourceResult.getLength());

		cpDataSourceResult = csDiagramEntryCPDataSourceImpl.getResult(
			httpServletRequest, 4, 6);

		cpCatalogEntries = cpDataSourceResult.getCPCatalogEntries();

		Assert.assertEquals(
			cpCatalogEntries.toString(), 1, cpCatalogEntries.size());

		Assert.assertEquals(5, cpDataSourceResult.getLength());
	}

	private <T> T _createProxy(
		Class<T> clazz, Map<String, Object> returnValues) {

		return clazz.cast(
			ProxyUtil.newProxyInstance(
				clazz.getClassLoader(), new Class<?>[] {clazz},
				(proxy, method, args) -> returnValues.get(method.getName())));
	}

	private HttpServletRequest _getHttpServletRequest() {
		Map<String, Object> attributes = HashMapBuilder.<String, Object>put(
			CommerceWebKeys.COMMERCE_CONTEXT,
			_createProxy(
				CommerceContext.class,
				HashMapBuilder.<String, Object>put(
					"getAccountEntry",
					_createProxy(
						AccountEntry.class,
						Collections.singletonMap(
							"getAccountEntryId", RandomTestUtil.randomLong()))
				).put(
					"getCommerceChannelGroupId", RandomTestUtil.randomLong()
				).build())
		).put(
			CPWebKeys.CP_CATALOG_ENTRY,
			_createProxy(
				CPCatalogEntry.class,
				Collections.singletonMap(
					"getCPDefinitionId", RandomTestUtil.randomLong()))
		).build();

		return (HttpServletRequest)ProxyUtil.newProxyInstance(
			HttpServletRequest.class.getClassLoader(),
			new Class<?>[] {HttpServletRequest.class},
			(proxy, method, args) -> {
				if (Objects.equals(method.getName(), "getAttribute")) {
					return attributes.get(args[0]);
				}

				return null;
			});
	}

}