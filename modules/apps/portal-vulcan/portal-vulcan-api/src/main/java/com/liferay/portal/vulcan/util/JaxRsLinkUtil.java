/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.vulcan.util;

import jakarta.ws.rs.core.UriInfo;

/**
 * @author Brian Wing Shun Chan
 */
public class JaxRsLinkUtil {

	public static String getJaxRsLink(
		String applicationPath, Class<?> clazz, String methodName,
		UriInfo uriInfo, Object... values) {

		return UriInfoUtil.getBaseUriBuilder(
			applicationPath, uriInfo
		).path(
			clazz
		).path(
			clazz, methodName
		).build(
			values, false
		).toString();
	}

}