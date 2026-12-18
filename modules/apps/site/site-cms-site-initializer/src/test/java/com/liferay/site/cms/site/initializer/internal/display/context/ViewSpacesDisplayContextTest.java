/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.display.context;

import com.liferay.headless.asset.library.dto.v1_0.AssetLibrary;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;
import com.liferay.portal.vulcan.pagination.Page;
import com.liferay.portal.vulcan.pagination.Pagination;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class ViewSpacesDisplayContextTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetAssetLibraries() {
		List<AssetLibrary> pinnedByMeAssetLibraries = _createAssetLibraries(
			5, 1);

		ViewSpacesDisplayContext viewSpacesDisplayContext =
			new ViewSpacesDisplayContext(
				null,
				(HttpServletRequest)ProxyUtil.newProxyInstance(
					HttpServletRequest.class.getClassLoader(),
					new Class<?>[] {HttpServletRequest.class},
					(proxy, method, arguments) -> null),
				null, null);

		Collection<AssetLibrary> assetLibraries = ReflectionTestUtil.invoke(
			viewSpacesDisplayContext, "_getAssetLibraries",
			new Class<?>[] {Page.class, Page.class},
			Page.of(_createAssetLibraries(5, 6), Pagination.of(1, 5), 10),
			Page.of(pinnedByMeAssetLibraries, Pagination.of(1, 5), 6));

		Assert.assertEquals(pinnedByMeAssetLibraries, assetLibraries);
	}

	private List<AssetLibrary> _createAssetLibraries(int count, long firstId) {
		List<AssetLibrary> assetLibraries = new ArrayList<>();

		for (long id = firstId; id < (firstId + count); id++) {
			AssetLibrary assetLibrary = new AssetLibrary();

			assetLibrary.setId(id);

			assetLibraries.add(assetLibrary);
		}

		return assetLibraries;
	}

}