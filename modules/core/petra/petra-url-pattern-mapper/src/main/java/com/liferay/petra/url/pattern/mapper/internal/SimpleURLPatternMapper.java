/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.petra.url.pattern.mapper.internal;

import com.liferay.petra.url.pattern.mapper.URLPatternMapper;

import java.net.URI;
import java.net.URISyntaxException;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * @author Arthur Chan
 * @author Carlos Sierra Andrés
 * @author Brian Wing Shun Chan
 */
public class SimpleURLPatternMapper<T> implements URLPatternMapper<T> {

	public SimpleURLPatternMapper(Map<String, T> values) {
		for (Map.Entry<String, T> entry : values.entrySet()) {
			_put(entry.getKey(), entry.getValue());
		}
	}

	@Override
	public void consumeValues(Consumer<T> consumer, String urlPath) {
		if (Objects.isNull(urlPath)) {
			return;
		}

		T value = _exactURLPatternValues.get(urlPath);

		if (Objects.nonNull(value)) {
			consumer.accept(value);
		}

		value = _wildcardURLPatternValues.get(urlPath + "/*");

		if (Objects.nonNull(value)) {
			consumer.accept(value);
		}

		int index = 0;

		for (int i = urlPath.length(); i > 0; --i) {
			if ((index < 1) && (urlPath.charAt(i - 1) == '.')) {
				index = i - 1;
			}

			if (urlPath.charAt(i - 1) != '/') {
				continue;
			}

			value = _wildcardURLPatternValues.get(
				urlPath.substring(0, i) + "*");

			if (Objects.isNull(value)) {
				continue;
			}

			consumer.accept(value);
		}

		value = _extensionURLPatternValues.get("*" + urlPath.substring(index));

		if (Objects.nonNull(value)) {
			consumer.accept(value);
		}
	}

	@Override
	public T getValue(String urlPath) {
		if (Objects.isNull(urlPath)) {
			return null;
		}

		T value = _exactURLPatternValues.get(urlPath);

		if (Objects.nonNull(value)) {
			return value;
		}

		value = _wildcardURLPatternValues.get(urlPath + "/*");

		if (Objects.nonNull(value)) {
			return value;
		}

		int index = 0;

		for (int i = urlPath.length(); i > 0; --i) {
			if ((index < 1) && (urlPath.charAt(i - 1) == '.')) {
				index = i - 1;
			}

			if (urlPath.charAt(i - 1) != '/') {
				continue;
			}

			value = _wildcardURLPatternValues.get(
				urlPath.substring(0, i) + "*");

			if (Objects.nonNull(value)) {
				return value;
			}
		}

		return _extensionURLPatternValues.get("*" + urlPath.substring(index));
	}

	private boolean _isExtensionURLPattern(String urlPattern) {

		// Servlet 4 spec 12.1.3
		// Servlet 4 spec 12.2

		if ((urlPattern.length() < 3) || (urlPattern.charAt(0) != '*') ||
			(urlPattern.charAt(1) != '.')) {

			return false;
		}

		for (int i = 2; i < urlPattern.length(); ++i) {
			if ((urlPattern.charAt(i) == '/') ||
				(urlPattern.charAt(i) == '.')) {

				return false;
			}
		}

		return true;
	}

	private boolean _isWildcardURLPattern(String urlPattern) {

		// Servlet 4 spec 12.2

		if ((urlPattern.length() < 2) || (urlPattern.charAt(0) != '/') ||
			(urlPattern.charAt(urlPattern.length() - 1) != '*') ||
			(urlPattern.charAt(urlPattern.length() - 2) != '/')) {

			return false;
		}

		// RFC 3986 3.3

		try {
			String urlPath = urlPattern.substring(0, urlPattern.length() - 1);

			URI uri = new URI("https://test" + urlPath);

			if (!urlPath.contentEquals(uri.getPath())) {
				return false;
			}
		}
		catch (URISyntaxException uriSyntaxException) {
			return false;
		}

		return true;
	}

	private void _put(String urlPattern, T value) {
		if (Objects.isNull(urlPattern) || (urlPattern.length() == 0)) {
			throw new IllegalArgumentException("URL pattern is blank");
		}

		if (_isWildcardURLPattern(urlPattern)) {
			_wildcardURLPatternValues.put(urlPattern, value);

			return;
		}

		if (_isExtensionURLPattern(urlPattern)) {
			_extensionURLPatternValues.put(urlPattern, value);

			return;
		}

		_exactURLPatternValues.put(urlPattern, value);
	}

	private final Map<String, T> _exactURLPatternValues = new HashMap<>();
	private final Map<String, T> _extensionURLPatternValues = new HashMap<>();
	private final Map<String, T> _wildcardURLPatternValues = new HashMap<>();

}