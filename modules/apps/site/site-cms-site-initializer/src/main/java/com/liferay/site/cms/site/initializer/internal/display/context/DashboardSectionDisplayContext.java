/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.cms.site.initializer.internal.display.context;

import com.liferay.depot.service.DepotEntryLocalService;
import com.liferay.document.library.configuration.DLConfiguration;
import com.liferay.frontend.data.set.SystemFDSEntry;
import com.liferay.frontend.data.set.action.FDSItemsActions;
import com.liferay.frontend.data.set.model.FDSActionDropdownItem;
import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.object.service.ObjectDefinitionService;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.json.JSONArray;
import com.liferay.portal.kernel.json.JSONFactoryUtil;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.service.LayoutLocalServiceUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.Portal;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.translation.exporter.TranslationInfoItemFieldValuesExporterRegistry;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author Jürgen Kappler
 */
public class DashboardSectionDisplayContext extends BaseSectionDisplayContext {

	public DashboardSectionDisplayContext(
		String apiURL, DepotEntryLocalService depotEntryLocalService,
		DLConfiguration dlConfiguration, String emptyStateDescriptionKey,
		String emptyStateTitleKey, FDSItemsActions fdsItemsActions,
		GroupLocalService groupLocalService,
		HttpServletRequest httpServletRequest, Language language,
		ObjectDefinitionService objectDefinitionService, Portal portal,
		SystemFDSEntry systemFDSEntry, String titleKey,
		TranslationInfoItemFieldValuesExporterRegistry
			translationInfoItemFieldValuesExporterRegistry) {

		super(
			depotEntryLocalService, dlConfiguration, groupLocalService,
			httpServletRequest, language, objectDefinitionService, portal,
			translationInfoItemFieldValuesExporterRegistry);

		_apiURL = apiURL;
		_emptyStateDescriptionKey = emptyStateDescriptionKey;
		_emptyStateTitleKey = emptyStateTitleKey;
		_fdsItemsActions = fdsItemsActions;
		_systemFDSEntry = systemFDSEntry;
		_titleKey = titleKey;
	}

	@Override
	public String getAPIURL() {
		String additionalAPIURLParameters = getAdditionalAPIURLParameters();

		if (Validator.isNull(additionalAPIURLParameters)) {
			return _apiURL;
		}

		return _apiURL + "?" + additionalAPIURLParameters;
	}

	@Override
	public String getAdditionalAPIURLParameters() {
		return _systemFDSEntry.getAdditionalAPIURLParameters(
			httpServletRequest);
	}

	@Override
	public Map<String, Object> getAdditionalProps() {
		Map<String, Object> additionalProps = super.getAdditionalProps();

		try {
			additionalProps.put("breadcrumbProps", getBreadcrumbProps());
		}
		catch (PortalException portalException) {
			if (_log.isDebugEnabled()) {
				_log.debug(portalException);
			}
		}

		return additionalProps;
	}

	@Override
	public Map<String, Object> getBreadcrumbProps() throws PortalException {
		JSONArray jsonArray = JSONFactoryUtil.createJSONArray();

		addBreadcrumbItem(
			jsonArray, false,
			portal.getLayoutFullURL(
				LayoutLocalServiceUtil.getLayoutByFriendlyURL(
					themeDisplay.getScopeGroupId(), false, "/dashboard"),
				themeDisplay),
			language.get(httpServletRequest, "dashboard"));
		addBreadcrumbItem(
			jsonArray, true, null, language.get(httpServletRequest, _titleKey));

		return HashMapBuilder.<String, Object>put(
			"breadcrumbItems", jsonArray
		).put(
			"hideSpace", true
		).build();
	}

	@Override
	public List<DropdownItem> getBulkActionDropdownItems() {
		return Collections.emptyList();
	}

	@Override
	public Map<String, Object> getEmptyState() {
		return HashMapBuilder.<String, Object>put(
			"description",
			language.get(httpServletRequest, _emptyStateDescriptionKey)
		).put(
			"image", "/states/cms_empty_state.svg"
		).put(
			"title", language.get(httpServletRequest, _emptyStateTitleKey)
		).build();
	}

	@Override
	public List<FDSActionDropdownItem> getFDSActionDropdownItems() {
		return _fdsItemsActions.getFDSActionDropdownItems(httpServletRequest);
	}

	public String getFDSName() {
		return _systemFDSEntry.getName();
	}

	public String getPropsTransformer() {
		return _systemFDSEntry.getPropsTransformer();
	}

	@Override
	protected String getCMSSectionFilterString() {
		throw new UnsupportedOperationException(
			_systemFDSEntry.getName() + " must calculate this");
	}

	private static final Log _log = LogFactoryUtil.getLog(
		DashboardSectionDisplayContext.class);

	private final String _apiURL;
	private final String _emptyStateDescriptionKey;
	private final String _emptyStateTitleKey;
	private final FDSItemsActions _fdsItemsActions;
	private final SystemFDSEntry _systemFDSEntry;
	private final String _titleKey;

}