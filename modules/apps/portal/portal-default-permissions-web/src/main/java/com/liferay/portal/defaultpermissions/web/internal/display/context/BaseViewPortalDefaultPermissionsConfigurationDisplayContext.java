/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.defaultpermissions.web.internal.display.context;

import com.liferay.frontend.taglib.clay.servlet.taglib.util.DropdownItem;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.configuration.metatype.annotations.ExtendedObjectClassDefinition;
import com.liferay.portal.defaultpermissions.web.internal.search.PortalDefaultPermissionsSearch;
import com.liferay.portal.defaultpermissions.web.internal.search.PortalDefaultPermissionsSearchEntry;
import com.liferay.portal.kernel.dao.search.DisplayTerms;
import com.liferay.portal.kernel.dao.search.SearchContainer;
import com.liferay.portal.kernel.defaultpermissions.resource.PortalDefaultPermissionsModelResourceRegistry;
import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.portlet.LiferayPortletRequest;
import com.liferay.portal.kernel.portlet.LiferayPortletResponse;
import com.liferay.portal.kernel.portlet.LiferayWindowState;
import com.liferay.portal.kernel.portlet.url.builder.PortletURLBuilder;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.JavaConstants;
import com.liferay.portal.kernel.util.ListUtil;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.PortalUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.portlet.ActionRequest;
import jakarta.portlet.PortletRequest;
import jakarta.portlet.PortletResponse;
import jakarta.portlet.PortletURL;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
 * @author Stefano Motta
 */
public abstract class
	BaseViewPortalDefaultPermissionsConfigurationDisplayContext {

	public BaseViewPortalDefaultPermissionsConfigurationDisplayContext(
		HttpServletRequest httpServletRequest, Language language,
		PortalDefaultPermissionsModelResourceRegistry
			portalDefaultPermissionsModelResourceRegistry,
		ExtendedObjectClassDefinition.Scope scope) {

		this.httpServletRequest = httpServletRequest;

		_language = language;
		_portalDefaultPermissionsModelResourceRegistry =
			portalDefaultPermissionsModelResourceRegistry;
		_scope = scope;

		_liferayPortletRequest = PortalUtil.getLiferayPortletRequest(
			(PortletRequest)httpServletRequest.getAttribute(
				JavaConstants.JAKARTA_PORTLET_REQUEST));
		_liferayPortletResponse = PortalUtil.getLiferayPortletResponse(
			(PortletResponse)httpServletRequest.getAttribute(
				JavaConstants.JAKARTA_PORTLET_RESPONSE));
	}

	public abstract List<DropdownItem> getActionDropdownItems(
		PortalDefaultPermissionsSearchEntry
			portalDefaultPermissionsSearchEntry);

	public SearchContainer<PortalDefaultPermissionsSearchEntry>
		getSearchContainer() {

		if (_searchContainer != null) {
			return _searchContainer;
		}

		SearchContainer<PortalDefaultPermissionsSearchEntry> searchContainer =
			new PortalDefaultPermissionsSearch(
				_liferayPortletRequest, _getPortletURL());

		DisplayTerms searchTerms = searchContainer.getSearchTerms();

		searchContainer.setResultsAndTotal(
			ListUtil.sort(
				_getPortalDefaultPermissionsSearchEntries(
					searchTerms.getKeywords()),
				searchContainer.getOrderByComparator()));

		_searchContainer = searchContainer;

		return _searchContainer;
	}

	protected String getEditURL(String className) {
		return PortletURLBuilder.create(
			PortalUtil.getControlPanelPortletURL(
				httpServletRequest,
				"com_liferay_portlet_configuration_web_portlet_" +
					"PortletConfigurationPortlet",
				ActionRequest.RENDER_PHASE)
		).setMVCRenderCommandName(
			"/configuration/edit_portal_default_permissions_configuration"
		).setParameter(
			"modelResource", className
		).setParameter(
			"scope", _scope
		).setWindowState(
			LiferayWindowState.POP_UP
		).buildString();
	}

	protected final HttpServletRequest httpServletRequest;

	private boolean _contains(String s, String keywords) {
		String delimiter = StringPool.SPACE;

		if (!StringUtil.contains(keywords, StringPool.SPACE)) {
			delimiter = StringPool.BLANK;
		}

		return StringUtil.containsIgnoreCase(s, keywords, delimiter);
	}

	private List<PortalDefaultPermissionsSearchEntry>
		_getPortalDefaultPermissionsSearchEntries(String keywords) {

		ThemeDisplay themeDisplay =
			(ThemeDisplay)_liferayPortletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		return TransformUtil.transform(
			_portalDefaultPermissionsModelResourceRegistry.
				getPortalDefaultPermissionsModelResources(),
			portalDefaultPermissionsModelResource -> {
				if (_scope.equals(ExtendedObjectClassDefinition.Scope.GROUP) &&
					!_scope.equals(
						portalDefaultPermissionsModelResource.getScope())) {

					return null;
				}

				String className =
					portalDefaultPermissionsModelResource.getClassName();
				String label = _language.get(
					themeDisplay.getLocale(),
					portalDefaultPermissionsModelResource.getLabel());

				if (Validator.isNotNull(keywords) &&
					!_contains(className, keywords) &&
					!_contains(label, keywords)) {

					return null;
				}

				return new PortalDefaultPermissionsSearchEntry(
					className, label);
			});
	}

	private PortletURL _getPortletURL() {
		return PortletURLBuilder.createRenderURL(
			_liferayPortletResponse
		).setKeywords(
			() -> {
				String keywords = ParamUtil.getString(
					httpServletRequest, "keywords");

				if (Validator.isNotNull(keywords)) {
					return keywords;
				}

				return null;
			}
		).setParameter(
			"delta",
			() -> {
				String delta = ParamUtil.getString(httpServletRequest, "delta");

				if (Validator.isNotNull(delta)) {
					return delta;
				}

				return null;
			}
		).buildPortletURL();
	}

	private final Language _language;
	private final LiferayPortletRequest _liferayPortletRequest;
	private final LiferayPortletResponse _liferayPortletResponse;
	private final PortalDefaultPermissionsModelResourceRegistry
		_portalDefaultPermissionsModelResourceRegistry;
	private final ExtendedObjectClassDefinition.Scope _scope;
	private SearchContainer<PortalDefaultPermissionsSearchEntry>
		_searchContainer;

}