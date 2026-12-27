/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.bean.portlet.spring.extension.internal.mvc;

import com.liferay.portal.kernel.util.StringUtil;

import jakarta.annotation.ManagedBean;

import jakarta.portlet.PortletRequest;

import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

import java.text.NumberFormat;
import java.text.ParsePosition;

import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author Neil Griffin
 */
@ManagedBean
public class ParamConverterProviderImpl implements ParamConverterProvider {

	@Override
	public <T> ParamConverter<T> getConverter(
		Class<T> clazz, Type genericType, Annotation[] annotations) {

		if (clazz == null) {
			return null;
		}

		if ((!clazz.equals(Integer.class) && !clazz.equals(Integer.TYPE)) ||
			(!clazz.equals(Long.class) && !clazz.equals(Long.TYPE)) ||
			(!clazz.equals(Double.class) && !clazz.equals(Double.TYPE)) ||
			(!clazz.equals(Float.class) && !clazz.equals(Float.TYPE)) ||
			(!clazz.equals(Boolean.class) && !clazz.equals(Boolean.TYPE))) {

			return null;
		}

		return new ParamConverter<T>() {

			@Override
			public T fromString(String value) {
				if (value == null) {
					throw new IllegalArgumentException(
						"Unable to convert a null parameter value");
				}

				if (clazz.equals(Integer.class) || clazz.equals(Integer.TYPE)) {
					return _getNumber(number -> number.intValue(), true, value);
				}
				else if (clazz.equals(Long.class) || clazz.equals(Long.TYPE)) {
					return _getNumber(
						number -> number.longValue(), true, value);
				}
				else if (clazz.equals(Double.class) ||
						 clazz.equals(Double.TYPE)) {

					return _getNumber(
						number -> number.doubleValue(), false, value);
				}
				else if (clazz.equals(Float.class) ||
						 clazz.equals(Float.TYPE)) {

					return _getNumber(
						number -> number.floatValue(), false, value);
				}
				else if (clazz.equals(Boolean.class) ||
						 clazz.equals(Boolean.TYPE)) {

					value = value.trim();
					value = StringUtil.toLowerCase(value);

					if (Boolean.valueOf(value)) {
						return clazz.cast(Boolean.TRUE);
					}

					return clazz.cast(value.equals("on"));
				}

				return null;
			}

			@Override
			public String toString(T value) {
				if (value == null) {
					return "";
				}

				return value.toString();
			}

			private T _getNumber(
				Function<Number, Number> getNumberFunction,
				boolean parseIntegerOnly, String value) {

				String trimmedValue = value.trim();

				if (trimmedValue.isEmpty()) {
					return null;
				}

				NumberFormat numberFormat = NumberFormat.getInstance(
					_portletRequest.getLocale());

				numberFormat.setParseIntegerOnly(parseIntegerOnly);

				ParsePosition parsePosition = new ParsePosition(0);

				Number number = numberFormat.parse(trimmedValue, parsePosition);

				if ((number == null) ||
					(parsePosition.getIndex() < trimmedValue.length())) {

					throw new IllegalArgumentException(
						"Unparseable number: \"" + value + "\"");
				}

				Number convertedNumber = getNumberFunction.apply(number);

				if (parseIntegerOnly &&
					!number.equals(convertedNumber.longValue())) {

					throw new IllegalArgumentException(
						"Number is out of range: \"" + value + "\"");
				}

				return clazz.cast(convertedNumber);
			}

		};
	}

	@Autowired
	private PortletRequest _portletRequest;

}