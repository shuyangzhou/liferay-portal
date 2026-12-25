/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.osgi.web.http.servlet.internal.context;

import com.liferay.portal.kernel.util.FileUtil;
import com.liferay.portal.kernel.util.JavaConstants;

import jakarta.servlet.ServletContext;

import java.io.File;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Dante Wang
 */
public class ServletContextHelperDataContext {

	public ServletContextHelperDataContext(
		String contextName, ServletContext parentServletContext,
		File parentServletContextTempDir) {

		_parentServletContext = parentServletContext;

		if (parentServletContextTempDir == null) {
			_servletContextTempDir = null;

			return;
		}

		_servletContextTempDir = new File(
			parentServletContextTempDir, contextName + hashCode());

		_attributesMap.put(
			JavaConstants.JAKARTA_SERVLET_CONTEXT_TEMPDIR,
			_servletContextTempDir);
	}

	public void destroy() {
		if (_servletContextTempDir != null) {
			FileUtil.deltree(_servletContextTempDir);
		}
	}

	public Map<String, Object> getContextAttributesMap() {
		return _attributesMap;
	}

	public ServletContext getServletContext() {
		return _parentServletContext;
	}

	private final Map<String, Object> _attributesMap =
		new ConcurrentHashMap<>();
	private final ServletContext _parentServletContext;
	private final File _servletContextTempDir;

}