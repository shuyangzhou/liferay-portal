/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.redirect.web.internal.util;

import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.LayoutSet;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.HttpComponentsUtil;

import java.net.IDN;

import java.util.NavigableMap;

/**
 * @author Alejandro Tardín
 */
public class RedirectUtil {

	public static String getGroupBaseURL(ThemeDisplay themeDisplay) {
		StringBuilder groupBaseURL = new StringBuilder();

		groupBaseURL.append(themeDisplay.getPortalURL());

		Group group = themeDisplay.getScopeGroup();

		LayoutSet layoutSet = group.getPublicLayoutSet();

		if (!_hasHostname(
				HttpComponentsUtil.getDomain(themeDisplay.getPortalURL()),
				layoutSet.getVirtualHostnames())) {

			groupBaseURL.append(group.getPathFriendlyURL(false, themeDisplay));
			groupBaseURL.append(
				HttpComponentsUtil.decodeURL(group.getFriendlyURL()));
		}

		return groupBaseURL.toString();
	}

	private static boolean _hasHostname(
		String hostname, NavigableMap<String, String> virtualHostnames) {

		if (virtualHostnames.containsKey(hostname) ||
			(hostname.contains("xn--") &&
			 virtualHostnames.containsKey(IDN.toUnicode(hostname)))) {

			return true;
		}

		return false;
	}

}