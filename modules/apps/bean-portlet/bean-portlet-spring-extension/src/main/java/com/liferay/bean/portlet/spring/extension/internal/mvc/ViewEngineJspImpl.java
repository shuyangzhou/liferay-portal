/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bean.portlet.spring.extension.internal.mvc;

import com.liferay.petra.string.StringPool;

import jakarta.annotation.ManagedBean;
import jakarta.annotation.Priority;

import jakarta.mvc.engine.ViewEngine;
import jakarta.mvc.engine.ViewEngineContext;
import jakarta.mvc.engine.ViewEngineException;

import jakarta.portlet.PortletContext;
import jakarta.portlet.PortletRequest;
import jakarta.portlet.PortletRequestDispatcher;
import jakarta.portlet.PortletResponse;

import jakarta.ws.rs.core.Configuration;

/**
 * @author Neil Griffin
 */
@ManagedBean
@Priority(ViewEngine.PRIORITY_BUILTIN)
public class ViewEngineJspImpl implements ViewEngine {

	public ViewEngineJspImpl(
		Configuration configuration, PortletContext portletContext) {

		_configuration = configuration;
		_portletContext = portletContext;
	}

	@Override
	public void processView(ViewEngineContext viewEngineContext)
		throws ViewEngineException {

		String viewPath = viewEngineContext.getView();

		if (!viewPath.startsWith(StringPool.SLASH)) {
			String viewFolder = (String)_configuration.getProperty(
				ViewEngine.VIEW_FOLDER);

			if (viewFolder == null) {
				viewFolder = ViewEngine.DEFAULT_VIEW_FOLDER;
			}
			else if (!viewFolder.endsWith(StringPool.SLASH)) {
				viewFolder = viewFolder.concat(StringPool.SLASH);
			}

			viewPath = viewFolder.concat(viewPath);
		}

		PortletRequestDispatcher requestDispatcher =
			_portletContext.getRequestDispatcher(viewPath);

		try {
			requestDispatcher.include(
				viewEngineContext.getRequest(PortletRequest.class),
				viewEngineContext.getResponse(PortletResponse.class));
		}
		catch (Exception exception) {
			throw new ViewEngineException(exception);
		}
	}

	@Override
	public boolean supports(String view) {
		if ((view != null) &&
			(view.endsWith(".jsp") || view.endsWith(".jspx"))) {

			return true;
		}

		return false;
	}

	private final Configuration _configuration;
	private final PortletContext _portletContext;

}