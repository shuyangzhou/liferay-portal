/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.journal.web.internal.info.collection.provider;

import com.liferay.dynamic.data.mapping.storage.DDMFormFieldValue;
import com.liferay.dynamic.data.mapping.storage.DDMFormValues;
import com.liferay.info.collection.provider.CollectionQuery;
import com.liferay.info.collection.provider.RepeatableFieldInfoItemCollectionProvider;
import com.liferay.info.exception.NoSuchFormVariationException;
import com.liferay.info.field.InfoFieldSet;
import com.liferay.info.field.InfoFieldSetEntry;
import com.liferay.info.field.InfoFieldValue;
import com.liferay.info.field.RepeatableInfoFieldValue;
import com.liferay.info.form.InfoForm;
import com.liferay.info.item.InfoItemFieldValues;
import com.liferay.info.item.InfoItemReference;
import com.liferay.info.item.InfoItemServiceRegistry;
import com.liferay.info.item.RepeatableInfoFieldValueInfoItemIdentifier;
import com.liferay.info.item.provider.InfoItemFieldValuesProvider;
import com.liferay.info.item.provider.RepeatableFieldsInfoItemFormProvider;
import com.liferay.info.pagination.InfoPage;
import com.liferay.info.pagination.Pagination;
import com.liferay.journal.model.JournalArticle;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.ListUtil;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Víctor Galán
 */
@Component(
	property = "item.class.name=com.liferay.journal.model.JournalArticle",
	service = RepeatableFieldInfoItemCollectionProvider.class
)
public class JournalRepeatableFieldsInfoCollectionProvider
	implements RepeatableFieldInfoItemCollectionProvider {

	@Override
	public InfoPage<RepeatableInfoFieldValue> getCollectionInfoPage(
		CollectionQuery collectionQuery) {

		Object relatedItem = collectionQuery.getRelatedItem();

		if (!(relatedItem instanceof JournalArticle)) {
			return InfoPage.of(Collections.emptyList());
		}

		List<RepeatableInfoFieldValue> repeatableInfoFieldValues =
			new ArrayList<>();

		try {
			JournalArticle journalArticle = (JournalArticle)relatedItem;

			RepeatableFieldsInfoItemFormProvider<?>
				repeatableFieldsInfoItemFormProvider =
					_infoItemServiceRegistry.getFirstInfoItemService(
						RepeatableFieldsInfoItemFormProvider.class,
						JournalArticle.class.getName());

			InfoForm infoForm =
				repeatableFieldsInfoItemFormProvider.
					getRepeatableFieldsInfoForm(
						String.valueOf(journalArticle.getDDMStructureId()));

			Map<String, String[]> configuration =
				collectionQuery.getConfiguration();

			String[] fieldNames = configuration.get("fieldNames");

			InfoFieldSetEntry mainInfoFieldSetEntry =
				infoForm.getInfoFieldSetEntry(fieldNames[0]);

			List<InfoFieldSetEntry> infoFieldSetEntries = new ArrayList<>();

			if (mainInfoFieldSetEntry instanceof InfoFieldSet) {
				InfoFieldSet infoFieldSet = (InfoFieldSet)mainInfoFieldSetEntry;

				infoFieldSetEntries.addAll(infoFieldSet.getAllInfoFields());
			}
			else {
				mainInfoFieldSetEntry = infoForm.getInfoField(fieldNames[0]);

				if (mainInfoFieldSetEntry == null) {
					return InfoPage.of(Collections.emptyList());
				}

				infoFieldSetEntries.add(mainInfoFieldSetEntry);
			}

			Map<String, List<InfoFieldValue<Object>>>
				infoFieldValuesByInfoFieldId = new HashMap<>();

			InfoItemFieldValuesProvider<JournalArticle>
				infoItemFieldValuesProvider =
					_infoItemServiceRegistry.getFirstInfoItemService(
						InfoItemFieldValuesProvider.class,
						JournalArticle.class.getName());

			InfoItemFieldValues infoItemFieldValues =
				infoItemFieldValuesProvider.getInfoItemFieldValues(
					(JournalArticle)relatedItem);

			int numberOfRepeatableFields = 0;

			List<DDMFormFieldValue> groupDDMFormFieldValues = null;

			if (mainInfoFieldSetEntry instanceof InfoFieldSet) {
				groupDDMFormFieldValues = _getGroupDDMFormFieldValues(
					mainInfoFieldSetEntry.getName(), journalArticle);
			}

			for (InfoFieldSetEntry infoFieldSetEntry : infoFieldSetEntries) {
				List<InfoFieldValue<Object>> infoFieldValues = new ArrayList<>(
					infoItemFieldValues.getInfoFieldValues(
						infoFieldSetEntry.getUniqueId()));

				if (groupDDMFormFieldValues != null) {
					infoFieldValues = _getFirstInfoFieldValues(
						groupDDMFormFieldValues, infoFieldValues,
						infoFieldSetEntry.getName());
				}

				infoFieldValuesByInfoFieldId.put(
					infoFieldSetEntry.getUniqueId(), infoFieldValues);

				numberOfRepeatableFields = Math.max(
					numberOfRepeatableFields, infoFieldValues.size());
			}

			for (int i = 0; i < numberOfRepeatableFields; i++) {
				List<InfoFieldValue<Object>> infoFieldValues =
					new ArrayList<>();

				for (InfoFieldSetEntry infoFieldSetEntry :
						infoFieldSetEntries) {

					List<InfoFieldValue<Object>> currentInfoFieldValues =
						infoFieldValuesByInfoFieldId.get(
							infoFieldSetEntry.getUniqueId());

					InfoFieldValue<Object> infoFieldValue =
						currentInfoFieldValues.get(i);

					if (infoFieldValue == null) {
						continue;
					}

					infoFieldValues.add(infoFieldValue);
				}

				repeatableInfoFieldValues.add(
					new RepeatableInfoFieldValue(
						new InfoItemReference(
							RepeatableInfoFieldValue.class.getName(),
							new RepeatableInfoFieldValueInfoItemIdentifier(
								Collections.singletonList(fieldNames[0]), i,
								new InfoItemReference(
									JournalArticle.class.getName(),
									journalArticle.getResourcePrimKey()))),
						infoFieldValues));
			}

			Pagination pagination = collectionQuery.getPagination();

			repeatableInfoFieldValues = ListUtil.subList(
				repeatableInfoFieldValues, pagination.getStart(),
				pagination.getEnd());

			return InfoPage.of(
				repeatableInfoFieldValues, collectionQuery.getPagination(),
				numberOfRepeatableFields);
		}
		catch (NoSuchFormVariationException noSuchFormVariationException) {
			_log.error(noSuchFormVariationException);

			return InfoPage.of(Collections.emptyList());
		}
	}

	@Override
	public String getLabel(Locale locale) {
		return null;
	}

	private List<InfoFieldValue<Object>> _getFirstInfoFieldValues(
		List<DDMFormFieldValue> groupDDMFormFieldValues,
		List<InfoFieldValue<Object>> infoFieldValues, String name) {

		List<InfoFieldValue<Object>> firstInfoFieldValues = new ArrayList<>();

		int index = 0;

		for (DDMFormFieldValue groupDDMFormFieldValue :
				groupDDMFormFieldValues) {

			Map<String, List<DDMFormFieldValue>> ddmFormFieldValuesMap =
				groupDDMFormFieldValue.getNestedDDMFormFieldValuesMap();

			int count = ListUtil.count(
				ddmFormFieldValuesMap.get(name),
				ddmFormFieldValue -> ddmFormFieldValue.getValue() != null);

			if (count == 0) {
				firstInfoFieldValues.add(null);
			}
			else {
				firstInfoFieldValues.add(infoFieldValues.get(index));
			}

			index += count;
		}

		return firstInfoFieldValues;
	}

	private List<DDMFormFieldValue> _getGroupDDMFormFieldValues(
		String groupName, JournalArticle journalArticle) {

		DDMFormValues ddmFormValues = journalArticle.getDDMFormValues(true);

		Map<String, List<DDMFormFieldValue>> ddmFormFieldValuesMap =
			ddmFormValues.getDDMFormFieldValuesMap(true);

		return ddmFormFieldValuesMap.getOrDefault(
			groupName, Collections.emptyList());
	}

	private static final Log _log = LogFactoryUtil.getLog(
		JournalRepeatableFieldsInfoCollectionProvider.class);

	@Reference
	private InfoItemServiceRegistry _infoItemServiceRegistry;

}