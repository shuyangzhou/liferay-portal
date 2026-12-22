/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.web.internal.search;

import com.liferay.osb.patcher.configuration.PatcherConfiguration;
import com.liferay.osb.patcher.model.PatcherBuild;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.portal.kernel.search.SearchContext;
import com.liferay.portal.kernel.search.filter.BooleanFilter;
import com.liferay.portal.kernel.search.filter.TermFilter;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class PatcherBuildIndexerTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testDoDelete() throws Exception {
		List<Long> deletedIds = new ArrayList<>();

		PatcherBuildIndexer patcherBuildIndexer = new PatcherBuildIndexer() {

			@Override
			protected void deleteDocument(long companyId, long field1) {
				deletedIds.add(field1);
			}

		};

		long patcherBuildId = RandomTestUtil.randomLong();

		patcherBuildIndexer.doDelete(
			(PatcherBuild)ProxyUtil.newProxyInstance(
				PatcherBuild.class.getClassLoader(),
				new Class<?>[] {PatcherBuild.class},
				(proxy, method, args) -> {
					String methodName = method.getName();

					if (methodName.equals("getPatcherBuildId")) {
						return patcherBuildId;
					}

					return RandomTestUtil.randomLong();
				}));

		Assert.assertEquals(
			Collections.singletonList(patcherBuildId), deletedIds);
	}

	@Test
	public void testPostProcessContextBooleanFilter() throws Exception {
		PatcherBuildIndexer patcherBuildIndexer = new PatcherBuildIndexer();

		ReflectionTestUtil.setFieldValue(
			patcherBuildIndexer, "_patcherConfiguration",
			ProxyUtil.newProxyInstance(
				PatcherConfiguration.class.getClassLoader(),
				new Class<?>[] {PatcherConfiguration.class},
				(proxy, method, args) -> false));

		long patcherProjectVersionId = RandomTestUtil.randomLong();
		SearchContext searchContext = new SearchContext();

		searchContext.setAttribute(
			"patcherProjectVersionId", patcherProjectVersionId);

		BooleanFilter booleanFilter = new BooleanFilter();

		patcherBuildIndexer.postProcessContextBooleanFilter(
			booleanFilter, searchContext);

		List<String> values = TransformUtil.transform(
			booleanFilter.getMustBooleanClauses(),
			booleanClause -> {
				TermFilter termFilter = (TermFilter)booleanClause.getClause();

				if (Objects.equals(
						termFilter.getField(), "patcherProjectVersionId")) {

					return termFilter.getValue();
				}

				return null;
			});

		Assert.assertEquals(
			Collections.singletonList(String.valueOf(patcherProjectVersionId)),
			values);
	}

}