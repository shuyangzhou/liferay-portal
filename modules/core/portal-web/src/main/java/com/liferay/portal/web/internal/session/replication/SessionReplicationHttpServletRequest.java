/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.web.internal.session.replication;

import com.liferay.portal.kernel.servlet.PersistentHttpServletRequestWrapper;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * @author Dante Wang
 */
public class SessionReplicationHttpServletRequest
	extends PersistentHttpServletRequestWrapper {

	public SessionReplicationHttpServletRequest(
		HttpServletRequest httpServletRequest) {

		super(httpServletRequest);
	}

	@Override
	public HttpSession getSession() {
		return _wrap(super.getSession());
	}

	@Override
	public HttpSession getSession(boolean create) {
		return _wrap(super.getSession(create));
	}

	private HttpSession _wrap(HttpSession httpSession) {
		if (httpSession == null) {
			return null;
		}

		HttpServletRequest httpServletRequest =
			(HttpServletRequest)getRequest();

		ServletContext servletContext = httpServletRequest.getServletContext();

		httpSession = new SessionReplicationHttpSessionWrapper(
			httpSession,
			(SessionReplicationHttpSessionWrapper)servletContext.getAttribute(
				httpSession.getId()));

		servletContext.setAttribute(httpSession.getId(), httpSession);

		return httpSession;
	}

}