/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.commerce.product.content.search.web.internal.frontend.taglib.form.navigator;

import com.liferay.commerce.product.content.search.web.internal.configuration.CPSearchResultsPortletInstanceConfiguration;
import com.liferay.commerce.product.content.search.web.internal.constants.CPSearchResultsConstants;
import com.liferay.frontend.taglib.form.navigator.BaseJSPFormNavigatorEntry;
import com.liferay.portal.configuration.module.configuration.ConfigurationProvider;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.model.User;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.service.ServiceContextThreadLocal;

import java.util.Objects;

import org.osgi.service.component.annotations.Reference;

/**
 * @author Shuyang Zhou
 */
public abstract class BaseSelectionStyleFormNavigatorEntry
	extends BaseJSPFormNavigatorEntry<Void> {

	@Override
	public String getCategoryKey() {
		return CPSearchResultsConstants.CATEGORY_KEY_RENDER_SELECTION;
	}

	@Override
	public String getFormNavigatorId() {
		return CPSearchResultsConstants.FORM_NAVIGATOR_ID_CONFIGURATION;
	}

	@Override
	public boolean isVisible(User user, Void object) {
		ServiceContext serviceContext =
			ServiceContextThreadLocal.getServiceContext();

		try {
			CPSearchResultsPortletInstanceConfiguration
				cpSearchResultsPortletInstanceConfiguration =
					configurationProvider.getPortletInstanceConfiguration(
						CPSearchResultsPortletInstanceConfiguration.class,
						serviceContext.getThemeDisplay());

			return Objects.equals(
				cpSearchResultsPortletInstanceConfiguration.selectionStyle(),
				getSelectionStyle());
		}
		catch (PortalException portalException) {
			if (_log.isDebugEnabled()) {
				_log.debug(portalException);
			}

			return false;
		}
	}

	protected abstract String getSelectionStyle();

	@Reference
	protected ConfigurationProvider configurationProvider;

	private static final Log _log = LogFactoryUtil.getLog(
		BaseSelectionStyleFormNavigatorEntry.class);

}