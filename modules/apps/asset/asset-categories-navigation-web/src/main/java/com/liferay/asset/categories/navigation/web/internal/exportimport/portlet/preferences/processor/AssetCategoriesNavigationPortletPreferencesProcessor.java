/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.asset.categories.navigation.web.internal.exportimport.portlet.preferences.processor;

import com.liferay.asset.categories.navigation.constants.AssetCategoriesNavigationPortletKeys;
import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.exportimport.kernel.lar.PortletDataException;
import com.liferay.exportimport.portlet.preferences.processor.Capability;
import com.liferay.exportimport.portlet.preferences.processor.ExportImportPortletPreferencesProcessor;
import com.liferay.exportimport.portlet.preferences.processor.ExportImportPortletPreferencesProcessorHelper;
import com.liferay.exportimport.portlet.preferences.processor.base.BaseExportImportPortletPreferencesProcessor;
import com.liferay.portal.kernel.model.Portlet;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Validator;

import jakarta.portlet.PortletPreferences;
import jakarta.portlet.ReadOnlyException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Máté Thurzó
 */
@Component(
	property = "jakarta.portlet.name=" + AssetCategoriesNavigationPortletKeys.ASSET_CATEGORIES_NAVIGATION,
	service = ExportImportPortletPreferencesProcessor.class
)
public class AssetCategoriesNavigationPortletPreferencesProcessor
	extends BaseExportImportPortletPreferencesProcessor {

	@Override
	public List<Capability> getExportCapabilities() {
		return ListUtil.fromArray(_exportCapability);
	}

	@Override
	public List<Capability> getImportCapabilities() {
		return ListUtil.fromArray(_importCapability);
	}

	@Override
	public void processExportPortletPreferences(
			long companyId, PortletPreferences portletPreferences)
		throws PortletDataException {

		try {
			_updateGroupExternalReferenceCodes(
				portletPreferences,
				groupExternalReferenceCode ->
					_exportImportPortletPreferencesProcessorHelper.
						getGroupExportPortletPreferencesExternalReferenceCode(
							companyId, groupExternalReferenceCode));
		}
		catch (Exception exception) {
			throw new PortletDataException(
				"Unable to update asset categories navigation portlet " +
					"preferences during export",
				exception);
		}
	}

	@Override
	public PortletPreferences processExportPortletPreferences(
			PortletDataContext portletDataContext,
			PortletPreferences portletPreferences)
		throws PortletDataException {

		processExportPortletPreferences(
			portletDataContext.getCompanyId(), portletPreferences);

		return portletPreferences;
	}

	@Override
	public void processImportPortletPreferences(
			long companyId, PortletPreferences portletPreferences)
		throws PortletDataException {

		try {
			_updateGroupExternalReferenceCodes(
				portletPreferences,
				groupExternalReferenceCode ->
					_exportImportPortletPreferencesProcessorHelper.
						getGroupImportPortletPreferencesExternalReferenceCode(
							companyId, groupExternalReferenceCode));
		}
		catch (Exception exception) {
			throw new PortletDataException(
				"Unable to update asset categories navigation portlet " +
					"preferences during import",
				exception);
		}
	}

	@Override
	public PortletPreferences processImportPortletPreferences(
			PortletDataContext portletDataContext,
			PortletPreferences portletPreferences)
		throws PortletDataException {

		try {
			_updateGroupExternalReferenceCodes(
				portletPreferences,
				groupExternalReferenceCode ->
					_exportImportPortletPreferencesProcessorHelper.
						getGroupImportPortletPreferencesExternalReferenceCode(
							portletDataContext, groupExternalReferenceCode));

			return portletPreferences;
		}
		catch (Exception exception) {
			throw new PortletDataException(
				"Unable to update asset categories navigation portlet " +
					"preferences during import",
				exception);
		}
	}

	@Override
	protected String getExportPortletPreferencesValue(
			PortletDataContext portletDataContext, Portlet portlet,
			String className, long primaryKeyLong)
		throws Exception {

		return null;
	}

	@Override
	protected Long getImportPortletPreferencesNewValue(
			PortletDataContext portletDataContext, Class<?> clazz,
			long companyGroupId, Map<Long, Long> primaryKeys,
			String portletPreferencesOldValue)
		throws Exception {

		return null;
	}

	private void _updateGroupExternalReferenceCodes(
			PortletPreferences portletPreferences,
			Function<String, String> groupExternalReferenceCodeFunction)
		throws ReadOnlyException {

		String[] assetVocabularyGroupExternalReferenceCodes =
			portletPreferences.getValues(
				"assetVocabularyGroupExternalReferenceCodes", null);

		if (assetVocabularyGroupExternalReferenceCodes == null) {
			return;
		}

		Map<String, String[]> assetVocabularyExternalReferenceCodesMap =
			new HashMap<>();

		for (String assetVocabularyGroupExternalReferenceCode :
				assetVocabularyGroupExternalReferenceCodes) {

			if (Validator.isNull(assetVocabularyGroupExternalReferenceCode) ||
				assetVocabularyExternalReferenceCodesMap.containsKey(
					assetVocabularyGroupExternalReferenceCode)) {

				continue;
			}

			String[] assetVocabularyExternalReferenceCodes =
				portletPreferences.getValues(
					"assetVocabularyExternalReferenceCodes_" +
						assetVocabularyGroupExternalReferenceCode,
					null);

			if (assetVocabularyExternalReferenceCodes == null) {
				continue;
			}

			assetVocabularyExternalReferenceCodesMap.put(
				assetVocabularyGroupExternalReferenceCode,
				assetVocabularyExternalReferenceCodes);

			portletPreferences.reset(
				"assetVocabularyExternalReferenceCodes_" +
					assetVocabularyGroupExternalReferenceCode);
		}

		List<String> groupExternalReferenceCodes = new ArrayList<>();

		for (String assetVocabularyGroupExternalReferenceCode :
				assetVocabularyGroupExternalReferenceCodes) {

			if (Validator.isNull(assetVocabularyGroupExternalReferenceCode)) {
				groupExternalReferenceCodes.add(
					assetVocabularyGroupExternalReferenceCode);

				continue;
			}

			String[] assetVocabularyExternalReferenceCodes =
				assetVocabularyExternalReferenceCodesMap.get(
					assetVocabularyGroupExternalReferenceCode);

			if (assetVocabularyExternalReferenceCodes == null) {
				continue;
			}

			String newAssetVocabularyGroupExternalReferenceCode =
				groupExternalReferenceCodeFunction.apply(
					assetVocabularyGroupExternalReferenceCode);

			groupExternalReferenceCodes.add(
				newAssetVocabularyGroupExternalReferenceCode);

			portletPreferences.setValues(
				"assetVocabularyExternalReferenceCodes_" +
					newAssetVocabularyGroupExternalReferenceCode,
				assetVocabularyExternalReferenceCodes);
		}

		portletPreferences.setValues(
			"assetVocabularyGroupExternalReferenceCodes",
			ArrayUtil.toStringArray(groupExternalReferenceCodes));
	}

	@Reference(target = "(name=PortletDisplayTemplateExporter)")
	private Capability _exportCapability;

	@Reference
	private ExportImportPortletPreferencesProcessorHelper
		_exportImportPortletPreferencesProcessorHelper;

	@Reference(target = "(name=PortletDisplayTemplateImporter)")
	private Capability _importCapability;

}