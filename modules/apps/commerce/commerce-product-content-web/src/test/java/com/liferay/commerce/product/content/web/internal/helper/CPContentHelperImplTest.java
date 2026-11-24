/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.web.internal.helper;

import com.liferay.commerce.product.catalog.CPCatalogEntry;
import com.liferay.commerce.product.content.render.CPContentRenderer;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPContentHelperImplTest {

	@ClassRule
	public static LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetCPContentRenderers() {
		CPContentRenderer cpContentRenderer = new CPContentRenderer() {

			@Override
			public String getKey() {
				return "key";
			}

			@Override
			public String getLabel(Locale locale) {
				return "label";
			}

			@Override
			public void render(
				CPCatalogEntry cpCatalogEntry,
				HttpServletRequest httpServletRequest,
				HttpServletResponse httpServletResponse) {
			}

		};

		List<CPContentRenderer> cpContentRenderers = Collections.singletonList(
			cpContentRenderer);

		CPContentHelperImpl cpContentHelperImpl = new CPContentHelperImpl();

		ReflectionTestUtil.setFieldValue(
			cpContentHelperImpl, "_cpContentRenderersServiceTrackerMap",
			new ServiceTrackerMap<String, List<CPContentRenderer>>() {

				@Override
				public void close() {
				}

				@Override
				public boolean containsKey(String key) {
					return key.equals("simple");
				}

				@Override
				public List<CPContentRenderer> getService(String key) {
					if (key.equals("simple")) {
						return cpContentRenderers;
					}

					return null;
				}

				@Override
				public Set<String> keySet() {
					return Collections.singleton("simple");
				}

				@Override
				public Collection<List<CPContentRenderer>> values() {
					return Collections.singleton(cpContentRenderers);
				}

			});

		Assert.assertSame(
			cpContentRenderers,
			cpContentHelperImpl.getCPContentRenderers("simple"));
		Assert.assertEquals(
			Collections.emptyList(),
			cpContentHelperImpl.getCPContentRenderers("unknown"));
		Assert.assertEquals(
			Collections.emptyList(),
			cpContentHelperImpl.getCPContentRenderers(null));
		Assert.assertEquals(
			Collections.emptyList(),
			cpContentHelperImpl.getCPContentRenderers(""));
	}

}