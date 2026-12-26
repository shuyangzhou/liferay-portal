/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.rest.internal.jaxrs.exception.mapper;

import com.liferay.change.tracking.exception.CTLocalizedException;
import com.liferay.portal.language.LanguageResources;
import com.liferay.portal.vulcan.accept.language.AcceptLanguage;
import com.liferay.portal.vulcan.jaxrs.exception.mapper.BaseExceptionMapper;
import com.liferay.portal.vulcan.jaxrs.exception.mapper.Problem;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.osgi.service.component.annotations.Component;

/**
 * @author Shuyang Zhou
 */
@Component(
	property = {
		"osgi.jaxrs.application.select=(osgi.jaxrs.name=Liferay.Change.Tracking.REST)",
		"osgi.jaxrs.extension=true",
		"osgi.jaxrs.name=Liferay.Change.Tracking.REST.CTLocalizedExceptionMapper"
	},
	service = ExceptionMapper.class
)
public class CTLocalizedExceptionMapper
	extends BaseExceptionMapper<CTLocalizedException> {

	@Override
	protected Problem getProblem(CTLocalizedException ctLocalizedException) {
		return new Problem(
			Response.Status.BAD_REQUEST,
			ctLocalizedException.formatMessage(
				LanguageResources.getResourceBundle(
					_acceptLanguage.getPreferredLocale())));
	}

	@Context
	private AcceptLanguage _acceptLanguage;

}