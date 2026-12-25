/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.evaluator.internal.function;

import com.liferay.dynamic.data.mapping.expression.DDMExpressionFunction;
import com.liferay.dynamic.data.mapping.form.validation.util.DateParameterUtil;
import com.liferay.portal.kernel.util.Validator;

import java.sql.Timestamp;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @author Carolina Barbosa
 */
public class PastDatesFunction
	implements DDMExpressionFunction.Function2<Object, Object, Boolean> {

	public static final String NAME = "pastDates";

	@Override
	public Boolean apply(Object object1, Object object2) {
		if (Validator.isNull(object1) || Validator.isNull(object2)) {
			return false;
		}

		LocalDateTime localDateTime = _toLocalDateTime(object1);

		if ((object1 instanceof Timestamp) && _isDate(object2)) {
			localDateTime = localDateTime.truncatedTo(ChronoUnit.DAYS);
		}

		return !localDateTime.isAfter(_toLocalDateTime(object2));
	}

	@Override
	public String getName() {
		return NAME;
	}

	private boolean _isDate(Object object) {
		Matcher matcher = _pattern.matcher(object.toString());

		return matcher.matches();
	}

	private LocalDateTime _toLocalDateTime(Object object) {
		if (object instanceof Timestamp timestamp) {
			return timestamp.toLocalDateTime();
		}

		return DateParameterUtil.getLocalDateTime(object.toString());
	}

	private static final Pattern _pattern = Pattern.compile(
		"\\d{4}-\\d{2}-\\d{2}( 00:00:00\\.0)?");

}