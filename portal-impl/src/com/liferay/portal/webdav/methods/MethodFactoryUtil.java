/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.webdav.methods;

import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.webdav.WebDAVException;
import com.liferay.portal.kernel.webdav.methods.Method;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

/**
 * @author Brian Wing Shun Chan
 */
public class MethodFactoryUtil {

	public static Method create(HttpServletRequest httpServletRequest)
		throws WebDAVException {

		String method = httpServletRequest.getMethod();

		Method methodImpl = _methods.get(StringUtil.toUpperCase(method));

		if (methodImpl == null) {
			throw new WebDAVException(
				"Method " + method + " is not implemented");
		}

		return methodImpl;
	}

	private static final Map<String, Method> _methods =
		HashMapBuilder.<String, Method>put(
			Method.COPY, new CopyMethodImpl()
		).put(
			Method.DELETE, new DeleteMethodImpl()
		).put(
			Method.GET, new GetMethodImpl()
		).put(
			Method.HEAD, new HeadMethodImpl()
		).put(
			Method.LOCK, new LockMethodImpl()
		).put(
			Method.MKCOL, new MkcolMethodImpl()
		).put(
			Method.MOVE, new MoveMethodImpl()
		).put(
			Method.OPTIONS, new OptionsMethodImpl()
		).put(
			Method.PROPFIND, new PropfindMethodImpl()
		).put(
			Method.PROPPATCH, new ProppatchMethodImpl()
		).put(
			Method.PUT, new PutMethodImpl()
		).put(
			Method.UNLOCK, new UnlockMethodImpl()
		).build();

}