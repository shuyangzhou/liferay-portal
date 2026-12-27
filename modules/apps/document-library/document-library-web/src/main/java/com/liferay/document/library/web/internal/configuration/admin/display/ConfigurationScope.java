/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.web.internal.configuration.admin.display;

import com.liferay.configuration.admin.constants.ConfigurationAdminPortletKeys;
import com.liferay.portal.configuration.metatype.annotations.ExtendedObjectClassDefinition;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.portlet.PortletRequest;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class ConfigurationScope {

	public static ConfigurationScope create(
		HttpServletRequest httpServletRequest) {

		String portletId = PortalUtil.getPortletId(
			(PortletRequest)httpServletRequest.getAttribute(
				JavaConstants.JAKARTA_PORTLET_REQUEST));
		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		if (ConfigurationAdminPortletKeys.INSTANCE_SETTINGS.equals(portletId)) {
			return new ConfigurationScope(
				ExtendedObjectClassDefinition.Scope.COMPANY,
				themeDisplay.getCompanyId());
		}

		if (ConfigurationAdminPortletKeys.SITE_SETTINGS.equals(portletId)) {
			return new ConfigurationScope(
				ExtendedObjectClassDefinition.Scope.GROUP,
				themeDisplay.getScopeGroupId());
		}

		return new ConfigurationScope(
			ExtendedObjectClassDefinition.Scope.SYSTEM, 0);
	}

	public ExtendedObjectClassDefinition.Scope getScope() {
		return _scope;
	}

	public long getScopePK() {
		return _scopePK;
	}

	private ConfigurationScope(
		ExtendedObjectClassDefinition.Scope scope, long scopePK) {

		_scope = scope;
		_scopePK = scopePK;
	}

	private final ExtendedObjectClassDefinition.Scope _scope;
	private final long _scopePK;

}