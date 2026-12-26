/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cookies.banner.web.internal.servlet.taglib;

import com.liferay.configuration.admin.constants.ConfigurationAdminPortletKeys;
import com.liferay.cookies.banner.web.internal.constants.CookiesBannerWebKeys;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.servlet.taglib.BaseJSPDynamicInclude;
import com.liferay.portal.kernel.servlet.taglib.DynamicInclude;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Alvaro Saugar
 */
@Component(
	property = {
		"dynamic.include.key=com.liferay.configuration.admin.web#/edit_configuration.jsp#com.liferay.cookies.configuration.banner.CookiesBannerConfiguration#pre",
		"dynamic.include.key=com.liferay.configuration.admin.web#/edit_configuration.jsp#com.liferay.cookies.configuration.consent.CookiesConsentConfiguration#pre"
	},
	service = DynamicInclude.class
)
public class CookiesConfigurationPreviewJSPDynamicInclude
	extends BaseJSPDynamicInclude {

	@Override
	public void include(
			HttpServletRequest httpServletRequest,
			HttpServletResponse httpServletResponse, String key)
		throws IOException {

		httpServletRequest.setAttribute(
			CookiesBannerWebKeys.COOKIES_BANNER_PREVIEW_HOME_URL,
			_getHomeURL(httpServletRequest));

		super.include(httpServletRequest, httpServletResponse, key);
	}

	@Override
	protected String getJspPath() {
		return "/dynamic_include/cookies_banner_preview_button.jsp";
	}

	private String _getHomeURL(HttpServletRequest httpServletRequest) {
		ThemeDisplay themeDisplay =
			(ThemeDisplay)httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		if (ConfigurationAdminPortletKeys.SITE_SETTINGS.equals(
				_portal.getPortletId(httpServletRequest))) {

			Group group = themeDisplay.getScopeGroup();

			String displayURL = group.getDisplayURL(themeDisplay);

			if (Validator.isNotNull(displayURL)) {
				return displayURL;
			}
		}

		return themeDisplay.getURLHome();
	}

	@Reference
	private Portal _portal;

}