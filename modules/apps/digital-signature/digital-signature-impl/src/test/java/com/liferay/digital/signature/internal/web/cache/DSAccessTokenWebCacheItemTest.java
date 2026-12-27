/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.signature.internal.web.cache;

import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.model.CompanyConstants;
import com.liferay.portal.kernel.settings.SystemSettingsLocator;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.Base64;
import com.liferay.portal.kernel.util.Http;
import com.liferay.portal.kernel.util.HttpUtil;
import com.liferay.portal.kernel.webcache.WebCacheException;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;

import java.util.Arrays;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;

/**
 * @author Shuyang Zhou
 */
public class DSAccessTokenWebCacheItemTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testConvert() throws Exception {
		JSONFactoryUtil jsonFactoryUtil = new JSONFactoryUtil();

		jsonFactoryUtil.setJSONFactory(new JSONFactoryImpl());

		String accessToken = RandomTestUtil.randomString();
		String rsaPrivateKey = _generateRSAPrivateKey();

		JSONObject jsonObject = _convert(
			JSONUtil.put("access_token", accessToken), rsaPrivateKey);

		Assert.assertEquals(accessToken, jsonObject.getString("access_token"));

		WebCacheException webCacheException = Assert.assertThrows(
			WebCacheException.class,
			() -> _convert(
				JSONUtil.put("error", "consent_required"), rsaPrivateKey));

		Throwable throwable = webCacheException.getCause();

		Assert.assertEquals(
			"DocuSign did not return an access token: " +
				"{\"error\":\"consent_required\"}",
			throwable.getMessage());

		Assert.assertThrows(
			WebCacheException.class,
			() -> _convert(JSONUtil.put("access_token", accessToken), null));
	}

	@Test
	public void testGetPEMDoubleEscapedLineBreaks() {
		Assert.assertEquals(
			_PEM,
			_getPEM(
				"-----BEGIN RSA PRIVATE KEY-----\\\\nAAAABBBBCCCC\\\\n" +
					"DDDDEEEEFFFF\\\\n-----END RSA PRIVATE KEY-----"));
	}

	@Test
	public void testGetPEMEscapedLineBreaks() {
		Assert.assertEquals(
			_PEM,
			_getPEM(
				"-----BEGIN RSA PRIVATE KEY-----\\nAAAABBBBCCCC\\n" +
					"DDDDEEEEFFFF\\n-----END RSA PRIVATE KEY-----"));
	}

	@Test
	public void testGetPEMGluedBeginMarker() {
		Assert.assertEquals(
			_PEM,
			_getPEM(
				"-----BEGIN RSA PRIVATE KEY-----AAAABBBBCCCC\n" +
					"DDDDEEEEFFFF\n-----END RSA PRIVATE KEY-----"));
	}

	@Test
	public void testGetPEMIsUnchanged() {
		Assert.assertEquals(_PEM, _getPEM(_PEM));
	}

	@Test
	public void testGetPEMNullKey() {
		Assert.assertEquals("", _getPEM(null));
	}

	private JSONObject _convert(JSONObject jsonObject, String rsaPrivateKey)
		throws Exception {

		try (MockedStatic<HttpUtil> httpUtilMockedStatic = Mockito.mockStatic(
				HttpUtil.class)) {

			httpUtilMockedStatic.when(
				() -> HttpUtil.URLtoString(Mockito.any(Http.Options.class))
			).thenReturn(
				jsonObject.toString()
			);

			DSAccessTokenWebCacheItem dsAccessTokenWebCacheItem =
				new DSAccessTokenWebCacheItem(
					"https://" + RandomTestUtil.randomString(), "api-username",
					CompanyConstants.SYSTEM, "sandbox", "integration-key",
					rsaPrivateKey,
					new SystemSettingsLocator(RandomTestUtil.randomString()));

			return dsAccessTokenWebCacheItem.convert(null);
		}
	}

	private String _generateRSAPrivateKey() throws Exception {
		KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");

		keyPairGenerator.initialize(2048);

		KeyPair keyPair = keyPairGenerator.generateKeyPair();

		PrivateKey privateKey = keyPair.getPrivate();

		byte[] bytes = privateKey.getEncoded();

		String encodedPrivateKey = Base64.encode(
			Arrays.copyOfRange(bytes, 26, bytes.length));

		return "-----BEGIN RSA PRIVATE KEY-----\n" + encodedPrivateKey +
			"\n-----END RSA PRIVATE KEY-----";
	}

	private String _getPEM(String rsaPrivateKey) {
		DSAccessTokenWebCacheItem dsAccessTokenWebCacheItem =
			new DSAccessTokenWebCacheItem(
				"https://" + RandomTestUtil.randomString(), "api-username",
				CompanyConstants.SYSTEM, "sandbox", "integration-key",
				rsaPrivateKey,
				new SystemSettingsLocator(RandomTestUtil.randomString()));

		byte[] rsaPrivateKeyBytes = ReflectionTestUtil.getFieldValue(
			dsAccessTokenWebCacheItem, "_rsaPrivateKeyBytes");

		return new String(rsaPrivateKeyBytes);
	}

	private static final String _PEM =
		"-----BEGIN RSA PRIVATE KEY-----\nAAAABBBBCCCC\nDDDDEEEEFFFF" +
			"\n-----END RSA PRIVATE KEY-----";

}