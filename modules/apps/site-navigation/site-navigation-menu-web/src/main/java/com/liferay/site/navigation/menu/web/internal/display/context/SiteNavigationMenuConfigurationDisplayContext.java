/**
 * SPDX-FileCopyrightText: (c) 2023 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.site.navigation.menu.web.internal.display.context;

import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.site.navigation.constants.SiteNavigationConstants;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Michael Bowerman
 */
public class SiteNavigationMenuConfigurationDisplayContext {

	public SiteNavigationMenuConfigurationDisplayContext(
		HttpServletRequest httpServletRequest,
		SiteNavigationMenuDisplayContext siteNavigationMenuDisplayContext) {

		_httpServletRequest = httpServletRequest;
		_siteNavigationMenuDisplayContext = siteNavigationMenuDisplayContext;
	}

	public String getLayoutsLabel() {
		if (_layoutsLabel != null) {
			return _layoutsLabel;
		}

		ThemeDisplay themeDisplay =
			(ThemeDisplay)_httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		Group scopeGroup = themeDisplay.getScopeGroup();
		Layout layout = themeDisplay.getLayout();

		if (scopeGroup.isPrivateLayoutsEnabled()) {
			if (_siteNavigationMenuDisplayContext.
					hasLayoutPageTemplateEntry() &&
				(scopeGroup.hasPublicLayouts() ||
				 scopeGroup.hasPrivateLayouts())) {

				_layoutsLabel = "pages-hierarchy";
			}
			else if (scopeGroup.hasPublicLayouts() && layout.isPublicLayout()) {
				_layoutsLabel = "public-pages-hierarchy";
			}
			else if (scopeGroup.hasPrivateLayouts() &&
					 layout.isPrivateLayout()) {

				_layoutsLabel = "private-pages-hierarchy";
			}
			else {
				_layoutsLabel = StringPool.BLANK;
			}

			return _layoutsLabel;
		}

		if (scopeGroup.hasPublicLayouts() &&
			(_siteNavigationMenuDisplayContext.hasLayoutPageTemplateEntry() ||
			 layout.isPublicLayout())) {

			_layoutsLabel = "pages-hierarchy";
		}
		else {
			_layoutsLabel = StringPool.BLANK;
		}

		return _layoutsLabel;
	}

	public int getLayoutsValue() {
		if (_layoutsValue != null) {
			return _layoutsValue;
		}

		ThemeDisplay themeDisplay =
			(ThemeDisplay)_httpServletRequest.getAttribute(
				WebKeys.THEME_DISPLAY);

		Group scopeGroup = themeDisplay.getScopeGroup();
		Layout layout = themeDisplay.getLayout();

		if (scopeGroup.isPrivateLayoutsEnabled()) {
			if (!_siteNavigationMenuDisplayContext.
					hasLayoutPageTemplateEntry()) {

				if (scopeGroup.hasPublicLayouts() && layout.isPublicLayout()) {
					_layoutsValue =
						SiteNavigationConstants.TYPE_PUBLIC_PAGES_HIERARCHY;
				}
				else if (scopeGroup.hasPrivateLayouts() &&
						 layout.isPrivateLayout()) {

					_layoutsValue =
						SiteNavigationConstants.TYPE_PRIVATE_PAGES_HIERARCHY;
				}
			}

			if (_layoutsValue == null) {
				_layoutsValue = SiteNavigationConstants.TYPE_DEFAULT;
			}

			return _layoutsValue;
		}

		if (scopeGroup.hasPublicLayouts()) {
			if (_siteNavigationMenuDisplayContext.
					hasLayoutPageTemplateEntry()) {

				_layoutsValue = SiteNavigationConstants.TYPE_DEFAULT;
			}
			else if (layout.isPublicLayout()) {
				_layoutsValue =
					SiteNavigationConstants.TYPE_PUBLIC_PAGES_HIERARCHY;
			}
			else {
				_layoutsValue = SiteNavigationConstants.TYPE_DEFAULT;
			}
		}
		else {
			_layoutsValue = SiteNavigationConstants.TYPE_DEFAULT;
		}

		return _layoutsValue;
	}

	public boolean isLayoutsSelected() {
		if (_layoutsSelected != null) {
			return _layoutsSelected;
		}

		int selectSiteNavigationMenuType =
			_siteNavigationMenuDisplayContext.getSelectSiteNavigationMenuType();

		if (selectSiteNavigationMenuType == getLayoutsValue()) {
			_layoutsSelected = true;
		}
		else {
			_layoutsSelected = false;
		}

		return _layoutsSelected;
	}

	private final HttpServletRequest _httpServletRequest;
	private String _layoutsLabel;
	private Boolean _layoutsSelected;
	private Integer _layoutsValue;
	private final SiteNavigationMenuDisplayContext
		_siteNavigationMenuDisplayContext;

}