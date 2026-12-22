/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.web.internal.display.context;

import com.liferay.commerce.product.catalog.CPCatalogEntry;
import com.liferay.commerce.product.content.web.internal.configuration.CPPublisherPortletInstanceConfiguration;
import com.liferay.commerce.product.data.source.CPDataSourceResult;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.portlet.PortletPreferences;
import jakarta.portlet.RenderRequest;

import java.util.ArrayList;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.springframework.mock.web.MockHttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class CPPublisherDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetCPDataSourceResult() throws Exception {
		List<CPCatalogEntry> cpCatalogEntries = new ArrayList<>();

		for (int i = 0; i < 5; i++) {
			cpCatalogEntries.add(
				(CPCatalogEntry)ProxyUtil.newProxyInstance(
					CPCatalogEntry.class.getClassLoader(),
					new Class<?>[] {CPCatalogEntry.class},
					(proxy, method, args) -> null));
		}

		MockHttpServletRequest mockHttpServletRequest =
			new MockHttpServletRequest();

		mockHttpServletRequest.setAttribute(
			JavaConstants.JAKARTA_PORTLET_REQUEST,
			ProxyUtil.newProxyInstance(
				RenderRequest.class.getClassLoader(),
				new Class<?>[] {RenderRequest.class},
				(proxy, method, args) -> ProxyUtil.newProxyInstance(
					PortletPreferences.class.getClassLoader(),
					new Class<?>[] {PortletPreferences.class},
					(preferencesProxy, preferencesMethod, preferencesArgs) -> {
						if (preferencesArgs[0].equals("selectionStyle")) {
							return "manual";
						}

						return preferencesArgs[1];
					})));

		CPPublisherDisplayContext cpPublisherDisplayContext =
			new CPPublisherDisplayContext(
				null,
				(ConfigurationProvider)ProxyUtil.newProxyInstance(
					ConfigurationProvider.class.getClassLoader(),
					new Class<?>[] {ConfigurationProvider.class},
					(proxy, method, args) -> ProxyUtil.newProxyInstance(
						CPPublisherPortletInstanceConfiguration.class.
							getClassLoader(),
						new Class<?>[] {
							CPPublisherPortletInstanceConfiguration.class
						},
						(configurationProxy, configurationMethod,
						 configurationArgs) -> 20)),
				null, null, null, null, null, null, null, null, null, null,
				null, null, null, null, null, mockHttpServletRequest, null) {

				@Override
				public List<CPCatalogEntry> getCPCatalogEntries() {
					return cpCatalogEntries;
				}

			};

		ReflectionTestUtil.setFieldValue(
			cpPublisherDisplayContext, "_searchContainer",
			new SearchContainer<CPCatalogEntry>() {

				@Override
				public int getEnd() {
					return 40;
				}

				@Override
				public int getStart() {
					return 20;
				}

			});

		CPDataSourceResult cpDataSourceResult =
			cpPublisherDisplayContext.getCPDataSourceResult();

		Assert.assertEquals(5, cpDataSourceResult.getLength());

		List<CPCatalogEntry> pageCPCatalogEntries =
			cpDataSourceResult.getCPCatalogEntries();

		Assert.assertEquals(
			pageCPCatalogEntries.toString(), 0, pageCPCatalogEntries.size());
	}

}