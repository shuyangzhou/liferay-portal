/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.exportimport.kernel.lar;

import jakarta.portlet.PortletPreferences;

/**
 * @author Eduardo García
 */
public class DefaultConfigurationPortletDataHandler
	extends BasePortletDataHandler {

	public DefaultConfigurationPortletDataHandler() {
		setDataLevel(DataLevel.PORTLET_INSTANCE);
	}

	@Override
	public PortletPreferences deleteData(
		PortletDataContext portletDataContext, String portletId,
		PortletPreferences portletPreferences) {

		return null;
	}

	@Override
	public String exportData(
		PortletDataContext portletDataContext, String portletId,
		PortletPreferences portletPreferences) {

		return null;
	}

	@Override
	public long getExportModelCount(ManifestSummary manifestSummary) {
		return 0;
	}

	@Override
	public PortletPreferences importData(
		PortletDataContext portletDataContext, String portletId,
		PortletPreferences portletPreferences, String data) {

		return null;
	}

}