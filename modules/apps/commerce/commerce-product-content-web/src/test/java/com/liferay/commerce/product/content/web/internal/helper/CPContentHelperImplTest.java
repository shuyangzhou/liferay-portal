/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.web.internal.helper;

import com.liferay.commerce.product.catalog.CPCatalogEntry;
import com.liferay.commerce.product.content.render.CPContentRenderer;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerCustomizerFactory.ServiceWrapper;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
		CPContentRenderer cpContentRenderer1 = _createCPContentRenderer();
		CPContentRenderer cpContentRenderer2 = _createCPContentRenderer();

		List<ServiceWrapper<CPContentRenderer>>
			cpContentRendererServiceWrappers = Arrays.asList(
				_createServiceWrapper(cpContentRenderer2, "2"),
				_createServiceWrapper(cpContentRenderer1, 1));

		CPContentHelperImpl cpContentHelperImpl = new CPContentHelperImpl();

		ReflectionTestUtil.setFieldValue(
			cpContentHelperImpl, "_cpContentRenderersServiceTrackerMap",
			new ServiceTrackerMap
				<String, List<ServiceWrapper<CPContentRenderer>>>() {

				@Override
				public void close() {
				}

				@Override
				public boolean containsKey(String key) {
					return key.equals("simple");
				}

				@Override
				public List<ServiceWrapper<CPContentRenderer>> getService(
					String key) {

					if (key.equals("simple")) {
						return cpContentRendererServiceWrappers;
					}

					return null;
				}

				@Override
				public Set<String> keySet() {
					return Collections.singleton("simple");
				}

				@Override
				public Collection<List<ServiceWrapper<CPContentRenderer>>>
					values() {

					return Collections.singleton(
						cpContentRendererServiceWrappers);
				}

			});

		Assert.assertEquals(
			Collections.emptyList(),
			cpContentHelperImpl.getCPContentRenderers(""));
		Assert.assertEquals(
			Arrays.asList(cpContentRenderer1, cpContentRenderer2),
			cpContentHelperImpl.getCPContentRenderers("simple"));
		Assert.assertEquals(
			Collections.emptyList(),
			cpContentHelperImpl.getCPContentRenderers("unknown"));
		Assert.assertEquals(
			Collections.emptyList(),
			cpContentHelperImpl.getCPContentRenderers(null));
	}

	private CPContentRenderer _createCPContentRenderer() {
		return new CPContentRenderer() {

			@Override
			public String getKey() {
				return RandomTestUtil.randomString();
			}

			@Override
			public String getLabel(Locale locale) {
				return RandomTestUtil.randomString();
			}

			@Override
			public void render(
				CPCatalogEntry cpCatalogEntry,
				HttpServletRequest httpServletRequest,
				HttpServletResponse httpServletResponse) {
			}

		};
	}

	private ServiceWrapper<CPContentRenderer> _createServiceWrapper(
		CPContentRenderer cpContentRenderer, Object order) {

		return new ServiceWrapper<CPContentRenderer>() {

			@Override
			public Map<String, Object> getProperties() {
				return Collections.singletonMap(
					"commerce.product.content.renderer.order", order);
			}

			@Override
			public CPContentRenderer getService() {
				return cpContentRenderer;
			}

		};
	}

}