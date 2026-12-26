/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.digital.sales.room.web.internal.fragment.renderer;

import com.liferay.digital.sales.room.web.internal.display.context.ViewAnalyticsEngagementChartAnalyticsSectionDisplayContext;
import com.liferay.fragment.renderer.FragmentRenderer;
import com.liferay.fragment.renderer.FragmentRendererContext;

import jakarta.servlet.http.HttpServletRequest;

import org.osgi.service.component.annotations.Component;

/**
 * @author Gianmarco Brunialti Masera
 */
@Component(service = FragmentRenderer.class)
public class ViewAnalyticsEngagementChartJSPSectionFragmentRenderer
	extends BaseJSPSectionFragmentRenderer
		<ViewAnalyticsEngagementChartAnalyticsSectionDisplayContext> {

	@Override
	public String getCollectionKey() {
		return "digital-sales-room-analytics";
	}

	@Override
	public String getKey() {
		return "dsr-view-analytics-engagement-chart";
	}

	@Override
	public String getLabelKey() {
		return "engagement-chart";
	}

	@Override
	protected String getConfigurationPath() {
		return "view_analytics_engagement_chart/dependencies" +
			"/configuration.json";
	}

	@Override
	protected ViewAnalyticsEngagementChartAnalyticsSectionDisplayContext
		getDisplayContext(
			FragmentRendererContext fragmentRendererContext,
			HttpServletRequest httpServletRequest) {

		return new ViewAnalyticsEngagementChartAnalyticsSectionDisplayContext(
			analyticsSettingsManager,
			getConfigurationJSONObject(fragmentRendererContext),
			fragmentEntryConfigurationParser,
			fragmentRendererContext.getFragmentEntryLink(), httpServletRequest);
	}

	@Override
	protected String getJSPPath() {
		return "/view_analytics_engagement_chart.jsp";
	}

}