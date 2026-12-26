/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portlet;

import com.liferay.portal.kernel.model.PortletApp;
import com.liferay.portal.kernel.model.PortletFilter;
import com.liferay.portlet.internal.FilterConfigImpl;

import jakarta.portlet.PortletContext;
import jakarta.portlet.filter.FilterConfig;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author Brian Wing Shun Chan
 */
public class FilterConfigFactory {

	public static FilterConfig create(
		PortletFilter portletFilter, PortletContext portletContext) {

		PortletApp portletApp = portletFilter.getPortletApp();

		Map<String, FilterConfig> filterConfigs = _pool.computeIfAbsent(
			portletApp.getServletContextName(),
			servletContextName -> new ConcurrentHashMap<>());

		return filterConfigs.computeIfAbsent(
			portletFilter.getFilterName(),
			filterName -> new FilterConfigImpl(
				filterName, portletContext, portletFilter.getInitParams()));
	}

	public static void destroy(PortletFilter portletFilter) {
		PortletApp portletApp = portletFilter.getPortletApp();

		_pool.remove(portletApp.getServletContextName());
	}

	private FilterConfigFactory() {
	}

	private static final Map<String, Map<String, FilterConfig>> _pool =
		new ConcurrentHashMap<>();

}