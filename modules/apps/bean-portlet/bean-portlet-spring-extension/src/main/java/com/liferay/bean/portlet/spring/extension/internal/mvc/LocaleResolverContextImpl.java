/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bean.portlet.spring.extension.internal.mvc;

import com.liferay.portal.kernel.util.StringUtil;

import jakarta.mvc.locale.LocaleResolverContext;

import jakarta.portlet.PortletRequest;

import jakarta.ws.rs.core.Configuration;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.UriInfo;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * @author Neil Griffin
 */
public class LocaleResolverContextImpl implements LocaleResolverContext {

	public LocaleResolverContextImpl(
		List<Locale> acceptableLanguages, Configuration configuration,
		PortletRequest portletRequest, UriInfo uriInfo) {

		_acceptableLanguages = acceptableLanguages;
		_configuration = configuration;
		_portletRequest = portletRequest;
		_uriInfo = uriInfo;
	}

	@Override
	public List<Locale> getAcceptableLanguages() {
		return _acceptableLanguages;
	}

	@Override
	public Configuration getConfiguration() {
		return _configuration;
	}

	@Override
	public Cookie getCookie(String name) {
		jakarta.servlet.http.Cookie[] cookies = _portletRequest.getCookies();

		if (cookies == null) {
			return null;
		}

		for (jakarta.servlet.http.Cookie cookie : cookies) {
			if (Objects.equals(cookie.getName(), name)) {
				return new Cookie(cookie.getName(), cookie.getValue());
			}
		}

		return null;
	}

	@Override
	public String getHeaderString(String name) {
		List<String> values = Collections.list(
			_portletRequest.getProperties(name));

		if (values.isEmpty()) {
			return null;
		}

		return StringUtil.merge(values);
	}

	@Override
	public Request getRequest() {
		return new RequestImpl();
	}

	@Override
	public UriInfo getUriInfo() {
		return _uriInfo;
	}

	private final List<Locale> _acceptableLanguages;
	private final Configuration _configuration;
	private final PortletRequest _portletRequest;
	private final UriInfo _uriInfo;

}