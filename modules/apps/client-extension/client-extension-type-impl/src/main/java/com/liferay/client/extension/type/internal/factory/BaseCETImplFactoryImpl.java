/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.client.extension.type.internal.factory;

import com.liferay.client.extension.exception.ClientExtensionEntryTypeSettingsException;
import com.liferay.client.extension.type.CET;
import com.liferay.client.extension.type.annotation.CETProperty;
import com.liferay.client.extension.type.factory.CETImplFactory;
import com.liferay.portal.kernel.exception.PortalException;

import java.lang.reflect.Method;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Iván Zaera Avellón
 */
public abstract class BaseCETImplFactoryImpl<T extends CET>
	implements CETImplFactory<T> {

	public BaseCETImplFactoryImpl(Class<T> cetClass) {
		_urlCETPropertyNames = _getURLCETPropertyNames(cetClass);
	}

	@Override
	public boolean isURLCETPropertyName(String name) {
		return _urlCETPropertyNames.contains(name);
	}

	protected void validateFriendlyURLMapping(String friendlyURLMapping)
		throws PortalException {

		Matcher matcher = _friendlyURLMappingPattern.matcher(
			friendlyURLMapping);

		if (!matcher.matches()) {
			throw new ClientExtensionEntryTypeSettingsException(
				"Invalid friendly URL mapping: " + friendlyURLMapping,
				"friendly-url-mapping-x-is-invalid", friendlyURLMapping);
		}
	}

	private Set<String> _getURLCETPropertyNames(Class<? extends CET> cetClass) {
		Set<String> urlCETPropertyNames = new HashSet<>();

		for (Method method : cetClass.getDeclaredMethods()) {
			CETProperty cetProperty = method.getAnnotation(CETProperty.class);

			CETProperty.Type type = cetProperty.type();

			if (!type.isURL()) {
				continue;
			}

			urlCETPropertyNames.add(cetProperty.name());
		}

		return urlCETPropertyNames;
	}

	private static final Pattern _friendlyURLMappingPattern = Pattern.compile(
		"[A-Za-z0-9-_]*");

	private final Set<String> _urlCETPropertyNames;

}