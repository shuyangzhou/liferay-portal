/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.form.field.type.internal.search.location;

import com.liferay.dynamic.data.mapping.form.field.type.DDMFormFieldValueRenderer;
import com.liferay.dynamic.data.mapping.form.field.type.constants.DDMFormFieldTypeConstants;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.LocalizedValue;
import com.liferay.dynamic.data.mapping.model.Value;
import com.liferay.dynamic.data.mapping.storage.DDMFormFieldValue;
import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.json.JSONException;
import com.liferay.portal.kernel.json.JSONFactory;
import com.liferay.portal.kernel.json.JSONObject;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.HtmlUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Marcela Cunha
 */
@Component(
	property = "ddm.form.field.type.name=" + DDMFormFieldTypeConstants.SEARCH_LOCATION,
	service = DDMFormFieldValueRenderer.class
)
public class SearchLocationDDMFormFieldValueRenderer
	implements DDMFormFieldValueRenderer {

	@Override
	public String render(DDMFormFieldValue ddmFormFieldValue, Locale locale) {
		JSONObject jsonObject = _getJSONObject(ddmFormFieldValue, locale);

		List<String> values = new ArrayList<>();

		values.add(jsonObject.getString("place"));

		DDMFormField ddmFormField = ddmFormFieldValue.getDDMFormField();

		LocalizedValue visibleFields = (LocalizedValue)ddmFormField.getProperty(
			"visibleFields");

		if (visibleFields != null) {
			for (String visibleField :
					StringUtil.split(
						StringUtil.removeChars(
							GetterUtil.getString(
								visibleFields.getString(locale)),
							CharPool.CLOSE_BRACKET, CharPool.OPEN_BRACKET,
							CharPool.QUOTE))) {

				values.add(jsonObject.getString(visibleField.trim()));
			}
		}

		values.replaceAll(String::trim);
		values.removeIf(String::isEmpty);

		return HtmlUtil.escape(
			StringUtil.merge(values, StringPool.COMMA_AND_SPACE));
	}

	@Override
	public String render(
		String ddmFormFieldName, DDMFormFieldValue ddmFormFieldValue,
		Locale locale) {

		JSONObject jsonObject = _getJSONObject(ddmFormFieldValue, locale);

		return HtmlUtil.escape(jsonObject.getString(ddmFormFieldName));
	}

	private JSONObject _getJSONObject(
		DDMFormFieldValue ddmFormFieldValue, Locale locale) {

		Value value = ddmFormFieldValue.getValue();

		String valueString = value.getString(locale);

		if (Validator.isNull(valueString)) {
			return _jsonFactory.createJSONObject();
		}

		try {
			return _jsonFactory.createJSONObject(valueString);
		}
		catch (JSONException jsonException) {
			if (_log.isDebugEnabled()) {
				_log.debug(jsonException);
			}
		}

		return _jsonFactory.createJSONObject();
	}

	private static final Log _log = LogFactoryUtil.getLog(
		SearchLocationDDMFormFieldValueRenderer.class);

	@Reference
	private JSONFactory _jsonFactory;

}