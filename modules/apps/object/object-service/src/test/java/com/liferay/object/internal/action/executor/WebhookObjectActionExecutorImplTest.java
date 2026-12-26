/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.internal.action.executor;

import com.liferay.object.model.ObjectAction;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.json.JSONObjectImpl;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.Http;
import com.liferay.portal.kernel.util.UnicodePropertiesBuilder;
import com.liferay.portal.security.key.secret.SecretResolver;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.net.HttpURLConnection;

import java.util.Map;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

/**
 * @author Caio Farias
 */
public class WebhookObjectActionExecutorImplTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Test
	public void testExecute() throws Exception {
		WebhookObjectActionExecutorImpl webhookObjectActionExecutorImpl =
			new WebhookObjectActionExecutorImpl();

		SecretResolver secretResolver = Mockito.mock(SecretResolver.class);

		long companyId = RandomTestUtil.randomLong();
		long objectActionId = RandomTestUtil.randomLong();
		String secret = RandomTestUtil.randomString();

		String resolvedSecret = RandomTestUtil.randomString();

		Mockito.when(
			secretResolver.resolve(
				companyId,
				StringBundler.concat(
					ObjectAction.class.getSimpleName(), StringPool.SLASH,
					companyId, StringPool.SLASH, objectActionId, "/secret"),
				secret)
		).thenReturn(
			resolvedSecret
		);

		ReflectionTestUtil.setFieldValue(
			webhookObjectActionExecutorImpl, "_secretResolver", secretResolver);

		Http http = Mockito.mock(Http.class);

		Mockito.when(
			http.URLtoString(Mockito.any(Http.Options.class))
		).thenAnswer(
			invocationOnMock -> {
				Http.Options options = invocationOnMock.getArgument(0);

				Http.Response response = options.getResponse();

				response.setResponseCode(HttpURLConnection.HTTP_OK);

				return null;
			}
		);

		ReflectionTestUtil.setFieldValue(
			webhookObjectActionExecutorImpl, "_http", http);

		webhookObjectActionExecutorImpl.execute(
			companyId, objectActionId,
			UnicodePropertiesBuilder.put(
				"secret", secret
			).put(
				"url", "https://" + RandomTestUtil.randomString()
			).put(
				"urlLocalNetworkAccessEnabled", "true"
			).build(),
			new JSONObjectImpl(), RandomTestUtil.randomLong());

		ArgumentCaptor<Http.Options> argumentCaptor = ArgumentCaptor.forClass(
			Http.Options.class);

		Mockito.verify(
			http
		).URLtoString(
			argumentCaptor.capture()
		);

		Http.Options options = argumentCaptor.getValue();

		Map<String, String> headers = options.getHeaders();

		Assert.assertEquals(resolvedSecret, headers.get("x-api-key"));
	}

}