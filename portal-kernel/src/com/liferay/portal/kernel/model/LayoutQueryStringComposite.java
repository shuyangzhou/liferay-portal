/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.model;

/**
 * @author Sergio González
 */
public class LayoutQueryStringComposite {

	public LayoutQueryStringComposite(
		Layout layout, String friendlyURL, String queryString) {

		_layout = layout;
		_friendlyURL = friendlyURL;
		_queryString = queryString;
	}

	public String getFriendlyURL() {
		return _friendlyURL;
	}

	public Layout getLayout() {
		return _layout;
	}

	public String getQueryString() {
		return _queryString;
	}

	public void setLayout(Layout layout) {
		_layout = layout;
	}

	private final String _friendlyURL;
	private Layout _layout;
	private final String _queryString;

}