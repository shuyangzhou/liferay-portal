/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.batch.engine.internal.reader;

import com.liferay.portal.kernel.util.HashMapBuilder;

import java.util.Map;

/**
 * @author Igor Beslic
 */
public class FieldNameValueMapHandlerFactory {

	public static FieldNameValueMapHandler getFieldNameValueMapHandler(
		String fieldName) {

		if (fieldName.contains(I18nFieldNameValueMapHandler._I18N_INFIX)) {
			return _i18nFieldNameValueMapHandler;
		}

		return _baseFieldNameValueMapHandler;
	}

	public interface FieldNameValueMapHandler {

		public void handle(
			String fieldName, Map<String, Object> fieldNameValueMap,
			String value);

	}

	private static final FieldNameValueMapHandler
		_baseFieldNameValueMapHandler = new BaseFieldNameValueMapHandler();
	private static final FieldNameValueMapHandler
		_i18nFieldNameValueMapHandler = new I18nFieldNameValueMapHandler();

	private static class BaseFieldNameValueMapHandler
		implements FieldNameValueMapHandler {

		@Override
		public void handle(
			String fieldName, Map<String, Object> fieldNameValueMap,
			String value) {

			fieldNameValueMap.put(fieldName, getValue(value));
		}

		protected String getValue(String value) {
			value = value.trim();

			if (value.isEmpty()) {
				return null;
			}

			return value;
		}

	}

	private static class I18nFieldNameValueMapHandler
		extends BaseFieldNameValueMapHandler
		implements FieldNameValueMapHandler {

		@Override
		public void handle(
			String fieldName, Map<String, Object> fieldNameValueMap,
			String value) {

			fieldNameValueMap.put(
				fieldName,
				HashMapBuilder.put(
					fieldName.substring(fieldName.lastIndexOf(_I18N_INFIX) + 6),
					getValue(value)
				).build());
		}

		private static final String _I18N_INFIX = "_i18n_";

	}

}