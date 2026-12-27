/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.llms.web.internal.display.context;

/**
 * @author Jonathan McCann
 */
public class LLMSConfigurationDisplayContext {

	public LLMSConfigurationDisplayContext(String content, boolean enabled) {
		_content = content;
		_enabled = enabled;
	}

	public String getContent() {
		return _content;
	}

	public boolean isEnabled() {
		return _enabled;
	}

	private final String _content;
	private final boolean _enabled;

}