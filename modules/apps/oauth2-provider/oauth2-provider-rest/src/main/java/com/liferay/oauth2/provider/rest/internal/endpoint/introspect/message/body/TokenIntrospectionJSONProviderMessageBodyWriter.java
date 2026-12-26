/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.oauth2.provider.rest.internal.endpoint.introspect.message.body;

import com.liferay.oauth2.provider.rest.internal.endpoint.introspect.TokenIntrospection;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;

import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.MessageBodyWriter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.io.OutputStream;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

import java.nio.charset.StandardCharsets;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.cxf.rs.security.oauth2.utils.OAuthConstants;

import org.osgi.service.component.annotations.Component;

/**
 * @author Tomas Polesovsky
 */
@Component(
	property = {
		"osgi.jaxrs.application.select=(osgi.jaxrs.name=Liferay.OAuth2.Application)",
		"osgi.jaxrs.extension=true",
		"osgi.jaxrs.name=TokenIntrospectionJSONProviderMessageBodyWriter"
	},
	service = MessageBodyWriter.class
)
@Produces("application/json")
@Provider
public class TokenIntrospectionJSONProviderMessageBodyWriter
	implements MessageBodyWriter<TokenIntrospection> {

	@Override
	public long getSize(
		TokenIntrospection tokenIntrospection, Class<?> clazz, Type genericType,
		Annotation[] annotations, MediaType mediaType) {

		return -1;
	}

	@Override
	public boolean isWriteable(
		Class<?> clazz, Type genericType, Annotation[] annotations,
		MediaType mediaType) {

		return TokenIntrospection.class.isAssignableFrom(clazz);
	}

	@Override
	public void writeTo(
			TokenIntrospection tokenIntrospection, Class<?> clazz,
			Type genericType, Annotation[] annotations, MediaType mediaType,
			MultivaluedMap<String, Object> httpHeaders,
			OutputStream outputStream)
		throws IOException, WebApplicationException {

		JSONObject jsonObject = JSONUtil.put(
			"active", tokenIntrospection.isActive());

		if (tokenIntrospection.isActive()) {
			if (tokenIntrospection.getAud() != null) {
				List<String> audiencesList = new ArrayList<>(
					tokenIntrospection.getAud());

				audiencesList.removeIf(String::isEmpty);

				if (!audiencesList.isEmpty()) {
					jsonObject.put(
						"aud", JSONUtil.putAll(audiencesList.toArray()));
				}
			}

			jsonObject.put(
				OAuthConstants.ACCESS_TOKEN_TYPE,
				tokenIntrospection.getTokenType()
			).put(
				OAuthConstants.CLIENT_ID, tokenIntrospection.getClientId()
			).put(
				OAuthConstants.SCOPE, tokenIntrospection.getScope()
			).put(
				"exp", tokenIntrospection.getExp()
			).put(
				"iat", tokenIntrospection.getIat()
			).put(
				"iss", tokenIntrospection.getIss()
			).put(
				"sub", tokenIntrospection.getSub()
			).put(
				"username", tokenIntrospection.getUsername()
			);

			Map<String, String> extensions = tokenIntrospection.getExtensions();

			for (Map.Entry<String, String> entry : extensions.entrySet()) {
				jsonObject.put(entry.getKey(), entry.getValue());
			}
		}

		String json = jsonObject.toString();

		outputStream.write(json.getBytes(StandardCharsets.UTF_8));

		outputStream.flush();
	}

}