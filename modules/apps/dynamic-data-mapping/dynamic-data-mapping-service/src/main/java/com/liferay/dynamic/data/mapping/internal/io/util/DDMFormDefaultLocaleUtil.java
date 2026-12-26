/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.internal.io.util;

import com.liferay.dynamic.data.mapping.model.DDMForm;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.DDMFormFieldOptions;
import com.liferay.dynamic.data.mapping.model.LocalizedValue;

import java.util.List;
import java.util.Locale;

/**
 * @author Shuyang Zhou
 */
public class DDMFormDefaultLocaleUtil {

	public static void setLocalizedValuesDefaultLocale(DDMForm ddmForm) {
		_setLocalizedValuesDefaultLocale(
			ddmForm.getDDMFormFields(), ddmForm.getDefaultLocale());
	}

	private static void _setDefaultLocale(
		Locale defaultLocale, LocalizedValue localizedValue) {

		if (localizedValue != null) {
			localizedValue.setDefaultLocale(defaultLocale);
		}
	}

	private static void _setLocalizedValuesDefaultLocale(
		List<DDMFormField> ddmFormFields, Locale defaultLocale) {

		for (DDMFormField ddmFormField : ddmFormFields) {
			_setDefaultLocale(defaultLocale, ddmFormField.getLabel());
			_setDefaultLocale(defaultLocale, ddmFormField.getPredefinedValue());
			_setDefaultLocale(defaultLocale, ddmFormField.getStyle());
			_setDefaultLocale(defaultLocale, ddmFormField.getTip());

			DDMFormFieldOptions ddmFormFieldOptions =
				ddmFormField.getDDMFormFieldOptions();

			if (ddmFormFieldOptions != null) {
				ddmFormFieldOptions.setDefaultLocale(defaultLocale);
			}

			_setLocalizedValuesDefaultLocale(
				ddmFormField.getNestedDDMFormFields(), defaultLocale);
		}
	}

}