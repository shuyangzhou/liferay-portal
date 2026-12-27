/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.util;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.test.TestInfo;
import com.liferay.portal.kernel.test.util.RandomTestUtil;

import java.util.Map;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author Alberto Chaparro
 */
public class HttpComponentsUtilTest {

	@Test
	public void testGetParameter() {
		Assert.assertEquals(
			"1",
			HttpComponentsUtil.getParameter(
				"http://example.com?a=1&b=abc==", "a", false));
		Assert.assertEquals(
			"abc==",
			HttpComponentsUtil.getParameter(
				"http://example.com?a=1&b=abc==", "b", false));
	}

	@Test
	@TestInfo("LPD-106200")
	public void testHasHTTPProtocol() {
		String host = RandomTestUtil.randomString() + ".com";

		Assert.assertFalse(HttpComponentsUtil.hasHTTPProtocol("/" + host));
		Assert.assertTrue(HttpComponentsUtil.hasHTTPProtocol("HTTP://" + host));
		Assert.assertTrue(
			HttpComponentsUtil.hasHTTPProtocol("HTTPS://" + host));
		Assert.assertFalse(
			HttpComponentsUtil.hasHTTPProtocol("file:///" + host));
		Assert.assertFalse(HttpComponentsUtil.hasHTTPProtocol("ftp://" + host));
		Assert.assertTrue(HttpComponentsUtil.hasHTTPProtocol("http://" + host));
		Assert.assertTrue(
			HttpComponentsUtil.hasHTTPProtocol("https://" + host));
		Assert.assertFalse(
			HttpComponentsUtil.hasHTTPProtocol("httpx://" + host));
		Assert.assertFalse(HttpComponentsUtil.hasHTTPProtocol(host));

		Assert.assertFalse(
			HttpComponentsUtil.hasHTTPProtocol(StringPool.BLANK));
		Assert.assertFalse(HttpComponentsUtil.hasHTTPProtocol(null));
	}

	@Test
	public void testNormalizePath() {
		Assert.assertEquals("/", HttpComponentsUtil.normalizePath("/x/../.."));
		Assert.assertEquals("/a", HttpComponentsUtil.normalizePath("/../a"));
		Assert.assertEquals(
			"/a", HttpComponentsUtil.normalizePath("/x/../../a"));
		Assert.assertEquals(
			"/a?b=c", HttpComponentsUtil.normalizePath("/x/y/../../../a?b=c"));
	}

	@Test
	public void testParameterMapFromString() {
		Map<String, String[]> parameterMap =
			HttpComponentsUtil.parameterMapFromString("a&b=abc==&c=1&c=id=5");

		Assert.assertArrayEquals(
			new String[] {StringPool.BLANK}, parameterMap.get("a"));
		Assert.assertArrayEquals(new String[] {"abc=="}, parameterMap.get("b"));
		Assert.assertArrayEquals(
			new String[] {"1", "id=5"}, parameterMap.get("c"));
	}

}