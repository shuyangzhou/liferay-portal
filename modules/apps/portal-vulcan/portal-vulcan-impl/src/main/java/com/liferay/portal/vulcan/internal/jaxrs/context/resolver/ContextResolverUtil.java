/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.vulcan.internal.jaxrs.context.resolver;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.liferay.portal.vulcan.extension.EntityExtensionHandler;

import jakarta.ws.rs.InternalServerErrorException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.ext.ContextResolver;
import jakarta.ws.rs.ext.Providers;

/**
 * @author Shuyang Zhou
 */
public class ContextResolverUtil {

	public static EntityExtensionHandler getEntityExtensionHandler(
		Class<?> clazz, MediaType mediaType, Providers providers) {

		ContextResolver<EntityExtensionHandler> contextResolver =
			providers.getContextResolver(
				EntityExtensionHandler.class, mediaType);

		if (contextResolver == null) {
			return null;
		}

		return contextResolver.getContext(clazz);
	}

	public static ObjectMapper getObjectMapper(
		Class<?> clazz, Class<? extends ObjectMapper> contextType,
		MediaType mediaType, Providers providers) {

		ContextResolver<? extends ObjectMapper> contextResolver =
			providers.getContextResolver(contextType, mediaType);

		if (contextResolver != null) {
			ObjectMapper objectMapper = contextResolver.getContext(clazz);

			if (objectMapper != null) {
				return objectMapper;
			}
		}

		throw new InternalServerErrorException(
			"Unable to generate object mapper for class " + clazz);
	}

}