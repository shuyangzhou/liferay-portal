/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.oauth.client.admin.web.internal.display.context;

import com.liferay.portal.kernel.portlet.LiferayPortletResponse;

import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Arthur Chan
 */
public abstract class BaseManagementToolbarDisplayContext {

	public BaseManagementToolbarDisplayContext(
		PortletURL currentURLObj, HttpServletRequest httpServletRequest,
		LiferayPortletResponse liferayPortletResponse) {

		this.currentURLObj = currentURLObj;
		this.httpServletRequest = httpServletRequest;
		this.liferayPortletResponse = liferayPortletResponse;
	}

	protected PortletURL currentURLObj;
	protected HttpServletRequest httpServletRequest;
	protected LiferayPortletResponse liferayPortletResponse;

}