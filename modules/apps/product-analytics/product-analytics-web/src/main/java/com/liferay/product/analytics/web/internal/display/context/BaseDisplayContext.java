/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.product.analytics.web.internal.display.context;

import com.liferay.configuration.admin.constants.ConfigurationAdminPortletKeys;
import com.liferay.portal.configuration.module.configuration.ConfigurationProviderUtil;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;
import com.liferay.product.analytics.web.internal.configuration.ProductAnalyticsConfiguration;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Christopher Kian
 */
public abstract class BaseDisplayContext {

	public BaseDisplayContext(HttpServletRequest httpServletRequest) {
		productAnalyticsConfiguration = _getProductAnalyticsConfiguration(
			httpServletRequest);
	}

	public int getConsentRenewalPeriod() {
		return productAnalyticsConfiguration.consentRenewalPeriod();
	}

	public long getLastModified() {
		return productAnalyticsConfiguration.lastModified();
	}

	protected ProductAnalyticsConfiguration productAnalyticsConfiguration;

	private ProductAnalyticsConfiguration _getProductAnalyticsConfiguration(
		HttpServletRequest httpServletRequest) {

		try {
			ThemeDisplay themeDisplay =
				(ThemeDisplay)httpServletRequest.getAttribute(
					WebKeys.THEME_DISPLAY);

			String portletId = themeDisplay.getPpid();

			if (portletId.equals(
					ConfigurationAdminPortletKeys.INSTANCE_SETTINGS)) {

				return ConfigurationProviderUtil.getCompanyConfiguration(
					ProductAnalyticsConfiguration.class,
					themeDisplay.getCompanyId());
			}
			else if (portletId.equals(
						ConfigurationAdminPortletKeys.SITE_SETTINGS)) {

				return ConfigurationProviderUtil.getGroupConfiguration(
					ProductAnalyticsConfiguration.class,
					themeDisplay.getScopeGroupId());
			}

			return ConfigurationProviderUtil.getSystemConfiguration(
				ProductAnalyticsConfiguration.class);
		}
		catch (Exception exception) {
			_log.error(exception);

			return null;
		}
	}

	private static final Log _log = LogFactoryUtil.getLog(
		BaseDisplayContext.class);

}