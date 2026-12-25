/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.asset.tags.navigation.web.internal.exportimport.portlet.preferences.processor;

import com.liferay.asset.tags.navigation.constants.AssetTagsNavigationPortletKeys;
import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.exportimport.kernel.lar.PortletDataException;
import com.liferay.exportimport.portlet.preferences.processor.Capability;
import com.liferay.exportimport.portlet.preferences.processor.ExportImportPortletPreferencesProcessor;
import com.liferay.portal.kernel.model.ClassName;
import com.liferay.portal.kernel.service.ClassNameLocalService;
import com.liferay.portal.kernel.util.GetterUtil;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.Validator;

import jakarta.portlet.PortletPreferences;
import jakarta.portlet.ReadOnlyException;

import java.util.List;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Jürgen Kappler
 */
@Component(
	property = {
		"jakarta.portlet.name=" + AssetTagsNavigationPortletKeys.ASSET_TAGS_CLOUD,
		"jakarta.portlet.name=" + AssetTagsNavigationPortletKeys.ASSET_TAGS_NAVIGATION
	},
	service = ExportImportPortletPreferencesProcessor.class
)
public class AssetTagsNavigationExportImportPortletPreferencesProcessor
	implements ExportImportPortletPreferencesProcessor {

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

		ClassName className = _classNameLocalService.fetchClassName(
			GetterUtil.getLong(
				portletPreferences.getValue("classNameId", null)));

		if (className == null) {
			return;
		}

		_setClassNameId(className.getValue(), portletPreferences);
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

		String classNameId = portletPreferences.getValue("classNameId", null);

		if (Validator.isNull(classNameId) || Validator.isNumber(classNameId) ||
			classNameId.equals("false") || classNameId.equals("true")) {

			return;
		}

		_setClassNameId(
			String.valueOf(_classNameLocalService.getClassNameId(classNameId)),
			portletPreferences);
	}

	@Override
	public PortletPreferences processImportPortletPreferences(
			PortletDataContext portletDataContext,
			PortletPreferences portletPreferences)
		throws PortletDataException {

		processImportPortletPreferences(
			portletDataContext.getCompanyId(), portletPreferences);

		return portletPreferences;
	}

	private void _setClassNameId(
			String classNameId, PortletPreferences portletPreferences)
		throws PortletDataException {

		try {
			portletPreferences.setValue("classNameId", classNameId);
		}
		catch (ReadOnlyException readOnlyException) {
			throw new PortletDataException(
				"Unable to update asset tags navigation portlet preferences",
				readOnlyException);
		}
	}

	@Reference
	private ClassNameLocalService _classNameLocalService;

	@Reference(target = "(name=PortletDisplayTemplateExporter)")
	private Capability _exportCapability;

	@Reference(target = "(name=PortletDisplayTemplateImporter)")
	private Capability _importCapability;

}