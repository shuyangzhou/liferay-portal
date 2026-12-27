/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.wiki.navigation.web.internal.portlet.action;

import com.liferay.portal.kernel.portlet.ConfigurationAction;
import com.liferay.wiki.navigation.web.internal.constants.WikiNavigationPortletKeys;

import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;

/**
 * @author Sergio González
 */
@Component(
	property = "jakarta.portlet.name=" + WikiNavigationPortletKeys.PAGE_MENU,
	service = ConfigurationAction.class
)
public class WikiNavigationPageMenuConfigurationAction
	extends BaseWikiNavigationConfigurationAction {

	@Override
	public String getJspPath(HttpServletRequest httpServletRequest) {
		return "/page_menu/configuration.jsp";
	}

}