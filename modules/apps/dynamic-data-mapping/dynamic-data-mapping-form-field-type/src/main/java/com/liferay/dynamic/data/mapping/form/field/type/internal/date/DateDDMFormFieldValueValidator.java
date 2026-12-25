/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.field.type.internal.date;

import com.liferay.dynamic.data.mapping.form.field.type.DDMFormFieldValueValidationException;
import com.liferay.dynamic.data.mapping.form.field.type.DDMFormFieldValueValidator;
import com.liferay.dynamic.data.mapping.form.field.type.constants.DDMFormFieldTypeConstants;
import com.liferay.dynamic.data.mapping.form.validation.util.DateParameterUtil;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.Value;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.Validator;

import java.time.format.DateTimeParseException;

import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Marcela Cunha
 * @author Pedro Queiroz
 */
@Component(
	property = {
		"ddm.form.field.type.name=" + DDMFormFieldTypeConstants.DATE,
		"ddm.form.field.type.name=" + DDMFormFieldTypeConstants.DATE_TIME
	},
	service = DDMFormFieldValueValidator.class
)
public class DateDDMFormFieldValueValidator
	implements DDMFormFieldValueValidator {

	@Override
	public void validate(DDMFormField ddmFormField, Value value)
		throws DDMFormFieldValueValidationException {

		for (Locale availableLocale : value.getAvailableLocales()) {
			_validateDateValue(ddmFormField, value.getString(availableLocale));
		}
	}

	@Reference
	protected JSONFactory jsonFactory;

	private void _validateDateValue(
			DDMFormField ddmFormField, String valueString)
		throws DDMFormFieldValueValidationException {

		if (Validator.isNull(valueString)) {
			return;
		}

		try {
			if (DateParameterUtil.getLocalDate(valueString) != null) {
				return;
			}
		}
		catch (DateTimeParseException dateTimeParseException) {
			if (_log.isDebugEnabled()) {
				_log.debug(dateTimeParseException);
			}
		}

		throw new DDMFormFieldValueValidationException(
			String.format(
				"Invalid date input for date field \"%s\"",
				ddmFormField.getName()));
	}

	private static final Log _log = LogFactoryUtil.getLog(
		DateDDMFormFieldValueValidator.class);

}