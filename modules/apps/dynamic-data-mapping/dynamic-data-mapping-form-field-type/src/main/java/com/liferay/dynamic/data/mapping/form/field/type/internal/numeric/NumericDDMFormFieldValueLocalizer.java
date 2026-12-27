/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.field.type.internal.numeric;

import com.liferay.dynamic.data.mapping.form.field.type.DDMFormFieldValueLocalizer;
import com.liferay.dynamic.data.mapping.form.field.type.constants.DDMFormFieldTypeConstants;
import com.liferay.dynamic.data.mapping.form.field.type.internal.util.NumericDDMFormFieldValueUtil;
import com.liferay.dynamic.data.mapping.util.NumericDDMFormFieldUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.math.BigDecimal;

import java.text.DecimalFormat;
import java.text.ParseException;

import java.util.Locale;

import org.osgi.service.component.annotations.Component;

/**
 * @author Rodrigo Paulino
 */
@Component(
	property = "ddm.form.field.type.name=" + DDMFormFieldTypeConstants.NUMERIC,
	service = DDMFormFieldValueLocalizer.class
)
public class NumericDDMFormFieldValueLocalizer
	implements DDMFormFieldValueLocalizer {

	@Override
	public String localize(String value, Locale locale) {
		return localize(value, locale, false);
	}

	@Override
	public String localize(
		String value, Locale locale, boolean editingFieldValue) {

		if (Validator.isDigit(value)) {
			return value;
		}

		try {
			DecimalFormat decimalFormat =
				NumericDDMFormFieldUtil.getDecimalFormat(locale);

			Number number = decimalFormat.parse(
				NumericDDMFormFieldUtil.getFormattedValue(locale, value));

			if (NumericDDMFormFieldValueUtil.hasLargeExponent(number)) {
				return value;
			}

			if (number instanceof BigDecimal bigDecimal) {
				decimalFormat.setMinimumFractionDigits(bigDecimal.scale());
			}

			String formattedNumber = decimalFormat.format(number);

			if (editingFieldValue && _endsWithDecimalSeparator(value)) {
				return formattedNumber.concat(
					String.valueOf(value.charAt(value.length() - 1)));
			}

			return formattedNumber;
		}
		catch (ParseException parseException) {
			if (_log.isDebugEnabled()) {
				_log.debug(
					"Unable to parse number for locale " + locale,
					parseException);
			}
		}

		return value;
	}

	private final boolean _endsWithDecimalSeparator(String value) {
		if (StringUtil.endsWith(value, StringPool.COMMA) ||
			StringUtil.endsWith(value, StringPool.PERIOD)) {

			return true;
		}

		return false;
	}

	private static final Log _log = LogFactoryUtil.getLog(
		NumericDDMFormFieldValueLocalizer.class);

}