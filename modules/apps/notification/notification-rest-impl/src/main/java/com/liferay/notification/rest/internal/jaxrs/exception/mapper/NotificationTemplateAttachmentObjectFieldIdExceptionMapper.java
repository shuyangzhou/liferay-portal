/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.notification.rest.internal.jaxrs.exception.mapper;

import com.liferay.notification.exception.NotificationTemplateAttachmentObjectFieldIdException;
import com.liferay.portal.vulcan.jaxrs.exception.mapper.BaseExceptionMapper;
import com.liferay.portal.vulcan.jaxrs.exception.mapper.Problem;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.osgi.service.component.annotations.Component;

/**
 * @author Shuyang Zhou
 */
@Component(
	property = {
		"osgi.jaxrs.application.select=(osgi.jaxrs.name=Liferay.Notification.REST)",
		"osgi.jaxrs.extension=true",
		"osgi.jaxrs.name=Liferay.Notification.REST.NotificationTemplateAttachmentObjectFieldIdExceptionMapper"
	},
	service = ExceptionMapper.class
)
public class NotificationTemplateAttachmentObjectFieldIdExceptionMapper
	extends BaseExceptionMapper
		<NotificationTemplateAttachmentObjectFieldIdException> {

	@Override
	protected Problem getProblem(
		NotificationTemplateAttachmentObjectFieldIdException
			notificationTemplateAttachmentObjectFieldIdException) {

		return new Problem(
			Response.Status.BAD_REQUEST,
			"The attachment object fields must be attachment fields of the " +
				"object definition.");
	}

}