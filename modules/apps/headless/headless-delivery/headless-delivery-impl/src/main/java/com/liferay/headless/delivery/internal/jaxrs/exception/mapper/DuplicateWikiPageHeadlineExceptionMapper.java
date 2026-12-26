/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.delivery.internal.jaxrs.exception.mapper;

import com.liferay.portal.vulcan.jaxrs.exception.mapper.BaseExceptionMapper;
import com.liferay.portal.vulcan.jaxrs.exception.mapper.Problem;
import com.liferay.wiki.exception.DuplicatePageException;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.osgi.service.component.annotations.Component;

/**
 * Converts any {@code DuplicatePageException} to a {@code 409} error.
 *
 * @author Shuyang Zhou
 */
@Component(
	property = {
		"osgi.jaxrs.application.select=(osgi.jaxrs.name=Liferay.Headless.Delivery)",
		"osgi.jaxrs.extension=true",
		"osgi.jaxrs.name=Liferay.Headless.Delivery.DuplicateWikiPageHeadlineExceptionMapper"
	},
	service = ExceptionMapper.class
)
public class DuplicateWikiPageHeadlineExceptionMapper
	extends BaseExceptionMapper<DuplicatePageException> {

	@Override
	protected Problem getProblem(
		DuplicatePageException duplicatePageException) {

		return new Problem(
			Response.Status.CONFLICT,
			"A wiki page already exists with the headline " +
				duplicatePageException.getMessage());
	}

}