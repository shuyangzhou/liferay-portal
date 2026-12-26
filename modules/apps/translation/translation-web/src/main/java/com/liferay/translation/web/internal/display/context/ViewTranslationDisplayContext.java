/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.translation.web.internal.display.context;

import com.liferay.info.field.InfoField;
import com.liferay.info.field.InfoFieldSet;
import com.liferay.info.field.InfoFieldSetEntry;
import com.liferay.info.field.InfoFieldValue;
import com.liferay.info.form.InfoForm;
import com.liferay.info.item.InfoItemFieldValues;
import com.liferay.info.localized.InfoLocalizedValue;
import com.liferay.portal.kernel.language.LanguageUtil;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.translation.snapshot.TranslationSnapshot;

import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @author Adolfo Pérez
 */
public class ViewTranslationDisplayContext
	extends BaseTranslationDisplayContext {

	public ViewTranslationDisplayContext(
		HttpServletRequest httpServletRequest, InfoForm infoForm,
		TranslationSnapshot translationSnapshot) {

		super(httpServletRequest);

		_httpServletRequest = httpServletRequest;
		_infoForm = infoForm;
		_translationSnapshot = translationSnapshot;
	}

	public String getInfoFieldLabel(InfoField infoField) {
		InfoLocalizedValue<String> labelInfoLocalizedValue =
			infoField.getLabelInfoLocalizedValue();

		return labelInfoLocalizedValue.getValue(
			PortalUtil.getLocale(_httpServletRequest));
	}

	public List<InfoFieldSetEntry> getInfoFieldSetEntries() {
		return _infoForm.getInfoFieldSetEntries();
	}

	public String getInfoFieldSetLabel(
		InfoFieldSetEntry infoFieldSetEntry, Locale locale) {

		if (infoFieldSetEntry instanceof InfoFieldSet) {
			InfoFieldSet infoFieldSet = (InfoFieldSet)infoFieldSetEntry;

			return infoFieldSet.getLabel(locale);
		}

		return null;
	}

	public String getSourceLanguageId() {
		return LanguageUtil.getLanguageId(getSourceLocale());
	}

	public Locale getSourceLocale() {
		return _translationSnapshot.getSourceLocale();
	}

	public List<String> getStringValues(InfoField infoField, Locale locale) {
		List<String> stringValues = new ArrayList<>();

		InfoItemFieldValues infoItemFieldValues =
			_translationSnapshot.getInfoItemFieldValues();

		for (InfoFieldValue<Object> infoFieldValue :
				infoItemFieldValues.getInfoFieldValues(
					infoField.getUniqueId())) {

			stringValues.add(
				GetterUtil.getString(infoFieldValue.getValue(locale)));
		}

		return stringValues;
	}

	public String getTargetLanguageId() {
		return LanguageUtil.getLanguageId(getTargetLocale());
	}

	public Locale getTargetLocale() {
		return _translationSnapshot.getTargetLocale();
	}

	private final HttpServletRequest _httpServletRequest;
	private final InfoForm _infoForm;
	private final TranslationSnapshot _translationSnapshot;

}