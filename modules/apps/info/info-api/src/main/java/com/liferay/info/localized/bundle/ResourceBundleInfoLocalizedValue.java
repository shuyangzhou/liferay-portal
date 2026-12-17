/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.info.localized.bundle;

import com.liferay.info.localized.InfoLocalizedValue;
import com.liferay.petra.lang.HashUtil;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.ResourceBundleUtil;

import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * @author Jorge Ferrer
 */
public class ResourceBundleInfoLocalizedValue
	implements InfoLocalizedValue<String> {

	public ResourceBundleInfoLocalizedValue(Class<?> clazz, String valueKey) {
		_clazz = clazz;
		_valueKey = valueKey;
	}

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof ResourceBundleInfoLocalizedValue)) {
			return false;
		}

		ResourceBundleInfoLocalizedValue resourceBundleInfoLocalizedValue =
			(ResourceBundleInfoLocalizedValue)object;

		return Objects.equals(
			resourceBundleInfoLocalizedValue._valueKey, _valueKey);
	}

	@Override
	public Set<Locale> getAvailableLocales() {
		return LanguageUtil.getAvailableLocales();
	}

	@Override
	public Locale getDefaultLocale() {
		return LocaleUtil.getSiteDefault();
	}

	@Override
	public String getValue() {
		return getValue(getDefaultLocale());
	}

	@Override
	public String getValue(Locale locale) {
		return LanguageUtil.get(
			ResourceBundleUtil.getBundle(locale, _clazz), _valueKey);
	}

	@Override
	public int hashCode() {
		return HashUtil.hash(0, _valueKey);
	}

	private final Class<?> _clazz;
	private final String _valueKey;

}