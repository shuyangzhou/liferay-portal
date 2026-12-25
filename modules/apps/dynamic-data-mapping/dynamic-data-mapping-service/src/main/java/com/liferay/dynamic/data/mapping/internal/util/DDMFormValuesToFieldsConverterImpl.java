/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.internal.util;

import com.liferay.dynamic.data.mapping.form.field.type.DDMFormFieldType;
import com.liferay.dynamic.data.mapping.form.field.type.DDMFormFieldTypeServicesRegistry;
import com.liferay.dynamic.data.mapping.model.DDMForm;
import com.liferay.dynamic.data.mapping.model.DDMFormField;
import com.liferay.dynamic.data.mapping.model.DDMStructure;
import com.liferay.dynamic.data.mapping.model.LocalizedValue;
import com.liferay.dynamic.data.mapping.model.Value;
import com.liferay.dynamic.data.mapping.storage.DDMFormFieldValue;
import com.liferay.dynamic.data.mapping.storage.DDMFormValues;
import com.liferay.dynamic.data.mapping.storage.Field;
import com.liferay.dynamic.data.mapping.storage.Fields;
import com.liferay.dynamic.data.mapping.storage.constants.FieldConstants;
import com.liferay.dynamic.data.mapping.util.DDMFormValuesConverterUtil;
import com.liferay.dynamic.data.mapping.util.DDMFormValuesToFieldsConverter;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.util.LocaleUtil;
import com.liferay.portal.kernel.util.MapUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Marcellus Tavares
 */
@Component(service = DDMFormValuesToFieldsConverter.class)
public class DDMFormValuesToFieldsConverterImpl
	implements DDMFormValuesToFieldsConverter {

	@Override
	public Fields convert(
			DDMStructure ddmStructure, DDMFormValues ddmFormValues)
		throws PortalException {

		DDMForm ddmForm = ddmStructure.getFullHierarchyDDMForm(false);

		List<DDMFormFieldValue> ddmFormFieldValues =
			DDMFormValuesConverterUtil.addMissingDDMFormFieldValues(
				ddmForm.getDDMFormFields(),
				ddmFormValues.getDDMFormFieldValuesMap(true));

		Map<String, List<DDMFormFieldValue>> ddmFormFieldValuesListMap =
			new HashMap<>();

		for (DDMFormFieldValue ddmFormFieldValue : ddmFormFieldValues) {
			List<DDMFormFieldValue> ddmFormFieldValuesList =
				ddmFormFieldValuesListMap.computeIfAbsent(
					ddmFormFieldValue.getName(), key -> new ArrayList<>());

			ddmFormFieldValuesList.add(ddmFormFieldValue);

			ddmFormFieldValue.populateNestedDDMFormFieldValuesMap(
				ddmFormFieldValuesListMap);
		}

		Fields fields = new Fields();

		Map<String, Set<Locale>> availableLocalesMap = _getAvailableLocalesMap(
			ddmFormFieldValuesListMap);

		StringBundler fieldDisplayNamesSB = new StringBundler(
			ddmFormFieldValues.size() * 4);

		for (DDMFormFieldValue ddmFormFieldValue : ddmFormFieldValues) {
			_addFields(
				availableLocalesMap, ddmForm, ddmFormFieldValue,
				ddmStructure.getStructureId(), ddmFormValues.getDefaultLocale(),
				fieldDisplayNamesSB, fields);
		}

		if (!ddmFormFieldValues.isEmpty()) {
			fieldDisplayNamesSB.setIndex(fieldDisplayNamesSB.index() - 1);
		}

		fields.put(
			new Field(
				ddmStructure.getStructureId(), DDMImpl.FIELDS_DISPLAY_NAME,
				fieldDisplayNamesSB.toString()));

		return fields;
	}

	private void _addField(
			Map<String, Set<Locale>> availableLocalesMap,
			DDMFormField ddmFormField, DDMFormFieldValue ddmFormFieldValue,
			long ddmStructureId, Locale defaultLocale, Fields fields)
		throws PortalException {

		if ((ddmFormField == null) || ddmFormField.isTransient() ||
			(ddmFormFieldValue.getValue() == null)) {

			return;
		}

		Field field = _createField(
			availableLocalesMap, ddmFormField, ddmFormFieldValue,
			ddmStructureId, defaultLocale);

		Field existingField = fields.get(field.getName());

		if (existingField == null) {
			fields.put(field);

			return;
		}

		for (Locale availableLocale : field.getAvailableLocales()) {
			existingField.addValues(
				availableLocale, field.getValues(availableLocale));
		}
	}

	private void _addFields(
			Map<String, Set<Locale>> availableLocalesMap, DDMForm ddmForm,
			DDMFormFieldValue ddmFormFieldValue, long ddmStructureId,
			Locale defaultLocale, StringBundler fieldDisplayNamesSB,
			Fields fields)
		throws PortalException {

		_addField(
			availableLocalesMap,
			ddmForm.getDDMFormField(ddmFormFieldValue.getName(), true),
			ddmFormFieldValue, ddmStructureId, defaultLocale, fields);

		fieldDisplayNamesSB.append(ddmFormFieldValue.getName());
		fieldDisplayNamesSB.append(DDMImpl.INSTANCE_SEPARATOR);
		fieldDisplayNamesSB.append(ddmFormFieldValue.getInstanceId());
		fieldDisplayNamesSB.append(StringPool.COMMA);

		for (DDMFormFieldValue nestedDDMFormFieldValue :
				ddmFormFieldValue.getNestedDDMFormFieldValues()) {

			_addFields(
				availableLocalesMap, ddmForm, nestedDDMFormFieldValue,
				ddmStructureId, defaultLocale, fieldDisplayNamesSB, fields);
		}
	}

	private Field _createField(
			Map<String, Set<Locale>> availableLocalesMap,
			DDMFormField ddmFormField, DDMFormFieldValue ddmFormFieldValue,
			long ddmStructureId, Locale defaultLocale)
		throws PortalException {

		Field field = new Field();

		field.setDDMStructureId(ddmStructureId);
		field.setDefaultLocale(defaultLocale);
		field.setName(ddmFormFieldValue.getName());

		boolean addValueLocales = false;

		Value value = ddmFormFieldValue.getValue();

		if (MapUtil.isEmpty(value.getValues())) {
			LocalizedValue predefinedValue = ddmFormField.getPredefinedValue();

			if (_isPredefinedValueEmpty(
					ddmFormField, predefinedValue.getValues())) {

				LocalizedValue localizedValue = new LocalizedValue(
					defaultLocale);

				localizedValue.addString(defaultLocale, StringPool.BLANK);

				value = localizedValue;
			}
			else {
				value = predefinedValue;
			}

			addValueLocales = true;
		}

		if (!value.isLocalized()) {
			field.addValue(
				defaultLocale,
				FieldConstants.getSerializable(
					defaultLocale, LocaleUtil.ROOT, ddmFormField.getDataType(),
					value.getString(LocaleUtil.ROOT)));

			return field;
		}

		Set<Locale> availableLocales = new HashSet<>(
			availableLocalesMap.get(ddmFormField.getName()));

		if (addValueLocales) {
			availableLocales.addAll(value.getAvailableLocales());
		}

		for (Locale availableLocale : availableLocales) {
			field.addValue(
				availableLocale,
				FieldConstants.getSerializable(
					availableLocale, availableLocale,
					ddmFormField.getDataType(),
					value.getString(availableLocale)));
		}

		return field;
	}

	private Map<String, Set<Locale>> _getAvailableLocalesMap(
		Map<String, List<DDMFormFieldValue>> ddmFormFieldValuesListMap) {

		Map<String, Set<Locale>> availableLocalesMap = new HashMap<>();

		for (Map.Entry<String, List<DDMFormFieldValue>> entry :
				ddmFormFieldValuesListMap.entrySet()) {

			Set<Locale> availableLocales = new HashSet<>();

			for (DDMFormFieldValue ddmFormFieldValue : entry.getValue()) {
				Value value = ddmFormFieldValue.getValue();

				if (value == null) {
					continue;
				}

				availableLocales.addAll(value.getAvailableLocales());
			}

			availableLocalesMap.put(entry.getKey(), availableLocales);
		}

		return availableLocalesMap;
	}

	private boolean _isPredefinedValueEmpty(
		DDMFormField ddmFormField, Map<Locale, String> valuesMap) {

		if (MapUtil.isEmpty(valuesMap)) {
			return true;
		}

		DDMFormFieldType ddmFormFieldType =
			_ddmFormFieldTypeServicesRegistry.getDDMFormFieldType(
				ddmFormField.getType());

		for (String predefinedValue : valuesMap.values()) {
			if (!ddmFormFieldType.isPredefinedValueEmpty(predefinedValue)) {
				return false;
			}
		}

		return true;
	}

	@Reference
	private DDMFormFieldTypeServicesRegistry _ddmFormFieldTypeServicesRegistry;

}