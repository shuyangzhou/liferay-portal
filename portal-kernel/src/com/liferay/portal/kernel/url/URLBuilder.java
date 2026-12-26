/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.kernel.url;

import com.liferay.portal.kernel.util.HttpComponentsUtil;

/**
 * @author Julius Lee
 */
public class URLBuilder {

	public static URLBuilder create(String url) {
		return new URLBuilder(url);
	}

	public URLBuilder addParameter(String name, String value) {
		_url = HttpComponentsUtil.addParameter(_url, name, value);

		return this;
	}

	public String build() {
		return _url;
	}

	public URLBuilder removeParameter(String name) {
		_url = HttpComponentsUtil.removeParameter(_url, name);

		return this;
	}

	public URLBuilder setParameter(String name, String value) {
		_url = HttpComponentsUtil.setParameter(_url, name, value);

		return this;
	}

	private URLBuilder(String url) {
		_url = url;
	}

	private String _url;

}