/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.portlet;

import com.liferay.petra.lang.SafeCloseable;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class DefaultFriendlyURLMapperTest {

	@Test
	public void testIsAllPublicRenderParameters() {
		try (SafeCloseable safeCloseable =
				FriendlyURLMapperThreadLocal.setPRPIdentifiersWithSafeCloseable(
					Collections.emptyMap())) {

			Assert.assertTrue(_isAllPublicRenderParameters("mvcPath"));
		}

		try (SafeCloseable safeCloseable =
				FriendlyURLMapperThreadLocal.setPRPIdentifiersWithSafeCloseable(
					HashMapBuilder.put(
						"categoryId", RandomTestUtil.randomString()
					).put(
						"resetCur", RandomTestUtil.randomString()
					).build())) {

			Assert.assertTrue(_isAllPublicRenderParameters());
			Assert.assertTrue(_isAllPublicRenderParameters("categoryId"));
			Assert.assertFalse(
				_isAllPublicRenderParameters("categoryId", "mvcPath"));
			Assert.assertTrue(
				_isAllPublicRenderParameters("categoryId", "resetCur"));
		}
	}

	private boolean _isAllPublicRenderParameters(String... names) {
		Map<String, String> routeParameters = new HashMap<>();

		for (String name : names) {
			routeParameters.put(name, name);
		}

		DefaultFriendlyURLMapper defaultFriendlyURLMapper =
			new DefaultFriendlyURLMapper();

		return defaultFriendlyURLMapper.isAllPublicRenderParameters(
			routeParameters);
	}

}