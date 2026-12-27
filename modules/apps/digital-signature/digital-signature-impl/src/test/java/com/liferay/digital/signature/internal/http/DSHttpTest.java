/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.signature.internal.http;

import com.liferay.digital.signature.configuration.DigitalSignatureConfiguration;
import com.liferay.digital.signature.configuration.DigitalSignatureConfigurationUtil;
import com.liferay.digital.signature.internal.exception.DSHttpException;
import com.liferay.digital.signature.internal.web.cache.DSAccessTokenWebCacheItem;
import com.liferay.portal.json.JSONFactoryImpl;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.Http;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.io.IOException;

import java.net.HttpURLConnection;
import java.net.SocketTimeoutException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * @author Shuyang Zhou
 */
public class DSHttpTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testGetDocuSignAccessToken() throws Exception {
		_run(
			null, invocationOnMock -> new byte[0],
			() -> {
				PortalException portalException = Assert.assertThrows(
					PortalException.class,
					() -> _dsHttp.get(1, 1, RandomTestUtil.randomString()));

				Assert.assertEquals(
					"Unable to get a DocuSign access token for company 1",
					portalException.getMessage());
			});
	}

	@Test
	public void testGetMaxRetries() {
		Assert.assertEquals(0, _getMaxRetries(-1));
		Assert.assertEquals(0, _getMaxRetries(0));
		Assert.assertEquals(0, _getMaxRetries(19999));
		Assert.assertEquals(0, _getMaxRetries(20000));
		Assert.assertEquals(0, _getMaxRetries(39999));
		Assert.assertEquals(1, _getMaxRetries(40000));
		Assert.assertEquals(1, _getMaxRetries(59999));
		Assert.assertEquals(2, _getMaxRetries(60000));
		Assert.assertEquals(2, _getMaxRetries(Integer.MAX_VALUE));
	}

	@Test
	public void testInvokeAsBytes() throws Exception {
		Assert.assertEquals(
			Arrays.asList(20000, 20000, 20000),
			_getTimeouts(
				() -> _dsHttp.get(1, 1, RandomTestUtil.randomString())));
		Assert.assertEquals(
			Collections.singletonList(60000),
			_getTimeouts(
				() -> _dsHttp.post(1, 1, RandomTestUtil.randomString(), null)));
		Assert.assertEquals(
			Arrays.asList(20000, 20000, 20000),
			_getTimeouts(
				() -> _dsHttp.put(1, 1, RandomTestUtil.randomString(), null)));

		_testInvokeAsBytesResponseCode(
			JSONUtil.put(
				"errorCode", "ENVELOPE_DOES_NOT_EXIST"
			).put(
				"message", "The envelope does not exist."
			).toString(),
			"ENVELOPE_DOES_NOT_EXIST",
			"ENVELOPE_DOES_NOT_EXIST: The envelope does not exist.",
			HttpURLConnection.HTTP_BAD_REQUEST);
		_testInvokeAsBytesResponseCode(
			RandomTestUtil.randomString(), null,
			"DocuSign answered with status 502",
			HttpURLConnection.HTTP_BAD_GATEWAY);
	}

	@Test
	public void testIsSocketTimeout() {
		Assert.assertTrue(
			"A socket timeout is retryable",
			_isSocketTimeout(new SocketTimeoutException()));
		Assert.assertTrue(
			"A wrapped socket timeout is retryable",
			_isSocketTimeout(
				new IOException(
					"Wrapper",
					new IOException("Inner", new SocketTimeoutException()))));
	}

	@Test
	public void testIsSocketTimeoutIgnoresOtherFailures() {
		Assert.assertFalse(
			"A null throwable is not a socket timeout", _isSocketTimeout(null));
		Assert.assertFalse(
			"An unrelated cause chain is not a socket timeout",
			_isSocketTimeout(
				new IOException("Wrapper", new IllegalStateException())));
		Assert.assertFalse(
			"An unrelated failure is not a socket timeout",
			_isSocketTimeout(new IOException("Host name may not be null")));
	}

	private int _getMaxRetries(int httpTimeout) {
		return ReflectionTestUtil.invoke(
			_dsHttp, "_getMaxRetries", new Class<?>[] {int.class}, httpTimeout);
	}

	private List<Integer> _getTimeouts(Runnable runnable) throws Exception {
		List<Integer> timeouts = new ArrayList<>();

		_run(
			Mockito.mock(JSONObject.class),
			invocationOnMock -> {
				Http.Options options = invocationOnMock.getArgument(0);

				timeouts.add(options.getTimeout());

				throw new SocketTimeoutException();
			},
			() -> Assert.assertThrows(
				SocketTimeoutException.class, runnable::run));

		return timeouts;
	}

	private boolean _isSocketTimeout(Throwable throwable) {
		return ReflectionTestUtil.invoke(
			_dsHttp, "_isSocketTimeout", new Class<?>[] {Throwable.class},
			throwable);
	}

	private void _run(
			JSONObject accessTokenJSONObject, Answer<byte[]> answer,
			Runnable runnable)
		throws Exception {

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				DSHttp.class.getName(), LoggerTestUtil.OFF);
			MockedStatic<DigitalSignatureConfigurationUtil>
				digitalSignatureConfigurationUtilMockedStatic =
					Mockito.mockStatic(DigitalSignatureConfigurationUtil.class);
			MockedStatic<DSAccessTokenWebCacheItem>
				dsAccessTokenWebCacheItemMockedStatic = Mockito.mockStatic(
					DSAccessTokenWebCacheItem.class)) {

			DigitalSignatureConfiguration digitalSignatureConfiguration =
				Mockito.mock(DigitalSignatureConfiguration.class);

			Mockito.when(
				digitalSignatureConfiguration.httpTimeout()
			).thenReturn(
				60000
			);

			digitalSignatureConfigurationUtilMockedStatic.when(
				() ->
					DigitalSignatureConfigurationUtil.
						getDigitalSignatureConfiguration(1, 1)
			).thenReturn(
				digitalSignatureConfiguration
			);

			dsAccessTokenWebCacheItemMockedStatic.when(
				() -> DSAccessTokenWebCacheItem.get(
					Mockito.any(), Mockito.any(), Mockito.eq(1L), Mockito.any(),
					Mockito.any(), Mockito.any(), Mockito.any())
			).thenReturn(
				accessTokenJSONObject
			);

			Http http = Mockito.mock(Http.class);

			Mockito.when(
				http.URLtoByteArray(Mockito.any(Http.Options.class))
			).thenAnswer(
				answer
			);

			ReflectionTestUtil.setFieldValue(_dsHttp, "_http", http);

			ReflectionTestUtil.setFieldValue(
				_dsHttp, "_jsonFactory", new JSONFactoryImpl());

			JSONFactoryUtil jsonFactoryUtil = new JSONFactoryUtil();

			jsonFactoryUtil.setJSONFactory(new JSONFactoryImpl());

			runnable.run();
		}
	}

	private void _testInvokeAsBytesResponseCode(
			String body, String expectedErrorCode, String expectedMessage,
			int responseCode)
		throws Exception {

		_run(
			Mockito.mock(JSONObject.class),
			invocationOnMock -> {
				Http.Options options = invocationOnMock.getArgument(0);

				Http.Response response = options.getResponse();

				response.setResponseCode(responseCode);

				return body.getBytes();
			},
			() -> {
				DSHttpException dsHttpException = Assert.assertThrows(
					DSHttpException.class,
					() -> _dsHttp.getAsBytes(
						1, 1, RandomTestUtil.randomString()));

				Assert.assertEquals(
					expectedErrorCode, dsHttpException.getErrorCode());
				Assert.assertEquals(
					expectedMessage, dsHttpException.getMessage());
			});
	}

	private final DSHttp _dsHttp = new DSHttp();

}