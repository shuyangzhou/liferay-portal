/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.oauth2.provider.shortcut.internal.constants;

import java.util.Arrays;
import java.util.List;

/**
 * @author Stian Sigvartsen
 */
public class OAuth2ProviderShortcutConstants {

	public static final String APPLICATION_NAME =
		"Liferay.JSON.Web.Services.Analytics";

	public static final List<String> scopeAliases = Arrays.asList(
		"analytics.read", "analytics.write");

}