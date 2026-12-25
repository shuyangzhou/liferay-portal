/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.sales.room.web.internal.fragment.renderer;

import com.liferay.digital.sales.room.web.internal.display.context.ViewAnalyticsNavigationAnalyticsSectionDisplayContext;
import com.liferay.fragment.renderer.FragmentRenderer;
import com.liferay.fragment.renderer.FragmentRendererContext;

import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;

/**
 * @author Gianmarco Brunialti Masera
 */
@Component(service = FragmentRenderer.class)
public class ViewAnalyticsNavigationJSPSectionFragmentRenderer
	extends BaseJSPSectionFragmentRenderer
		<ViewAnalyticsNavigationAnalyticsSectionDisplayContext> {

	@Override
	public String getCollectionKey() {
		return "digital-sales-room-analytics";
	}

	@Override
	public String getKey() {
		return "dsr-view-analytics-navigation";
	}

	@Override
	public String getLabelKey() {
		return "navigation";
	}

	@Override
	protected String getConfigurationPath() {
		return "view_analytics_navigation/dependencies/configuration.json";
	}

	@Override
	protected ViewAnalyticsNavigationAnalyticsSectionDisplayContext
		getDisplayContext(
			FragmentRendererContext fragmentRendererContext,
			HttpServletRequest httpServletRequest) {

		return new ViewAnalyticsNavigationAnalyticsSectionDisplayContext(
			analyticsSettingsManager,
			getConfigurationJSONObject(fragmentRendererContext),
			fragmentEntryConfigurationParser,
			fragmentRendererContext.getFragmentEntryLink(), httpServletRequest);
	}

	@Override
	protected String getJSPPath() {
		return "/view_analytics_navigation.jsp";
	}

}