/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.search.web.internal.display.context.builder;

import com.liferay.commerce.product.content.search.web.internal.configuration.CPOptionFacetsPortletInstanceConfiguration;
import com.liferay.commerce.product.content.search.web.internal.display.context.CPOptionsSearchFacetTermDisplayContext;
import com.liferay.commerce.product.model.CPOption;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.kernel.util.Tuple;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class CPOptionsSearchFacetDisplayContextBuilderTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testBuildTermDisplayContextsCloud() {
		Map<String, Object> configurationValues =
			HashMapBuilder.<String, Object>put(
				"displayStyle", "ddmTemplate_CP-OPTION-FACET-CLOUD-FTL"
			).put(
				"frequenciesVisible", true
			).put(
				"frequencyThreshold", 0
			).put(
				"maxTerms", 10
			).build();

		CPOptionFacetsPortletInstanceConfiguration
			cpOptionFacetsPortletInstanceConfiguration =
				(CPOptionFacetsPortletInstanceConfiguration)
					ProxyUtil.newProxyInstance(
						CPOptionFacetsPortletInstanceConfiguration.class.
							getClassLoader(),
						new Class<?>[] {
							CPOptionFacetsPortletInstanceConfiguration.class
						},
						(proxy, method, args) -> configurationValues.get(
							method.getName()));

		CPOptionsSearchFacetDisplayContextBuilder
			cpOptionsSearchFacetDisplayContextBuilder =
				new CPOptionsSearchFacetDisplayContextBuilder(null) {

					@Override
					protected boolean isSelected(
						CPOption cpOption, String fieldValue) {

						return false;
					}

				};

		ReflectionTestUtil.setFieldValue(
			cpOptionsSearchFacetDisplayContextBuilder,
			"_cpOptionFacetsPortletInstanceConfiguration",
			cpOptionFacetsPortletInstanceConfiguration);

		ReflectionTestUtil.setFieldValue(
			cpOptionsSearchFacetDisplayContextBuilder, "_tuples",
			Arrays.asList(
				new Tuple(null, RandomTestUtil.randomString(), 1),
				new Tuple(null, RandomTestUtil.randomString(), 11)));

		List<CPOptionsSearchFacetTermDisplayContext>
			cpOptionsSearchFacetTermDisplayContexts =
				cpOptionsSearchFacetDisplayContextBuilder.
					buildTermDisplayContexts();

		CPOptionsSearchFacetTermDisplayContext
			cpOptionsSearchFacetTermDisplayContext =
				cpOptionsSearchFacetTermDisplayContexts.get(0);

		Assert.assertEquals(
			1, cpOptionsSearchFacetTermDisplayContext.getPopularity());

		cpOptionsSearchFacetTermDisplayContext =
			cpOptionsSearchFacetTermDisplayContexts.get(1);

		Assert.assertEquals(
			6, cpOptionsSearchFacetTermDisplayContext.getPopularity());

		Assert.assertEquals(
			cpOptionsSearchFacetTermDisplayContexts.toString(), 2,
			cpOptionsSearchFacetTermDisplayContexts.size());
	}

}