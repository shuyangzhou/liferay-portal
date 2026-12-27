/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.evaluator.internal.validation;

import com.liferay.dynamic.data.mapping.form.validation.DDMValidation;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.util.ResourceBundleUtil;

import java.util.Locale;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseDDMValidation implements DDMValidation {

	public BaseDDMValidation(
		String labelKey, String name, String parameterMessageKey,
		String template) {

		_labelKey = labelKey;
		_name = name;
		_parameterMessageKey = parameterMessageKey;
		_template = template;
	}

	@Override
	public String getLabel(Locale locale) {
		return language.get(
			ResourceBundleUtil.getModuleAndPortalResourceBundle(
				locale, getClass()),
			_labelKey);
	}

	@Override
	public String getName() {
		return _name;
	}

	@Override
	public String getParameterMessage(Locale locale) {
		if (_parameterMessageKey == null) {
			return StringPool.BLANK;
		}

		return language.get(
			ResourceBundleUtil.getModuleAndPortalResourceBundle(
				locale, getClass()),
			_parameterMessageKey);
	}

	@Override
	public String getTemplate() {
		return _template;
	}

	@Reference
	protected Language language;

	private final String _labelKey;
	private final String _name;
	private final String _parameterMessageKey;
	private final String _template;

}