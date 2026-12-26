/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.vulcan.internal.jaxrs.exception.mapper;

import com.fasterxml.jackson.databind.JsonMappingException;

import com.liferay.petra.string.StringBundler;

/**
 * @author Shuyang Zhou
 */
public class JsonMappingExceptionUtil {

	public static String getPath(JsonMappingException jsonMappingException) {
		StringBundler sb = new StringBundler();

		for (JsonMappingException.Reference reference :
				jsonMappingException.getPath()) {

			String fieldName = reference.getFieldName();

			if (fieldName == null) {
				sb.append("[");
				sb.append(reference.getIndex());
				sb.append("]");

				continue;
			}

			if (sb.index() > 0) {
				sb.append(".");
			}

			sb.append(fieldName);
		}

		return sb.toString();
	}

}