/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.commerce.core.exception.mapper;

import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.json.JSONUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

/**
 * @author Igor Beslic
 * @author Ivica Cardic
 * @author Zoltán Takács
 */
public abstract class BaseExceptionMapper<E extends Throwable>
	implements ExceptionMapper<E> {

	public abstract String getErrorDescription();

	public abstract Response.Status getStatus();

	@Override
	public Response toResponse(E e) {
		if (_log.isDebugEnabled()) {
			_log.debug("General REST exception", e);
		}

		Response.ResponseBuilder responseBuilder = Response.status(getStatus());

		Response.Status status = getStatus();

		responseBuilder.entity(toJSON(e, status.getStatusCode()));

		responseBuilder.type(MediaType.APPLICATION_JSON_TYPE);

		return responseBuilder.build();
	}

	protected String toJSON(E e, int status) {
		return toJSON(e.getMessage(), status);
	}

	protected String toJSON(String message, int status, Object... args) {
		JSONObject jsonObject = JSONUtil.put(
			"errorDescription", getErrorDescription()
		).put(
			"message", String.valueOf(message)
		).put(
			"status", status
		);

		if (args.length == 0) {
			return jsonObject.toString();
		}

		JSONObject argsJSONObject = JSONFactoryUtil.createJSONObject();

		for (int i = 0; i < (args.length - 1); i = i + 2) {
			argsJSONObject.put(
				String.valueOf(args[i]), String.valueOf(args[i + 1]));
		}

		jsonObject.put("args", argsJSONObject);

		return jsonObject.toString();
	}

	private static final Log _log = LogFactoryUtil.getLog(
		BaseExceptionMapper.class);

}