/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.http.servlet.internal.context;

import com.liferay.portal.kernel.util.ProxyUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Collections;
import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Shuyang Zhou
 */
public class LiferayDispatchTargetsTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testAddRequestParameters() {
		LiferayDispatchTargets liferayDispatchTargets =
			new LiferayDispatchTargets(
				null, null, null, "a&b=&c=1&c=&d%20e&f%20g=h%20i", null, null,
				null);

		liferayDispatchTargets.addRequestParameters(
			(HttpServletRequest)ProxyUtil.newProxyInstance(
				LiferayDispatchTargetsTest.class.getClassLoader(),
				new Class<?>[] {HttpServletRequest.class},
				(proxy, method, args) -> Collections.emptyMap()));

		Map<String, String[]> parameterMap =
			liferayDispatchTargets.getParameterMap();

		Assert.assertArrayEquals(new String[] {""}, parameterMap.get("a"));
		Assert.assertArrayEquals(new String[] {""}, parameterMap.get("b"));
		Assert.assertArrayEquals(new String[] {"1", ""}, parameterMap.get("c"));
		Assert.assertArrayEquals(new String[] {""}, parameterMap.get("d e"));
		Assert.assertArrayEquals(new String[] {"h i"}, parameterMap.get("f g"));
		Assert.assertEquals(parameterMap.toString(), 5, parameterMap.size());
	}

}