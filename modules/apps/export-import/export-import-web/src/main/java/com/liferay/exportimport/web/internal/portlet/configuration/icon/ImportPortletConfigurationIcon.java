/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.exportimport.web.internal.portlet.configuration.icon;

import com.liferay.portal.kernel.language.Language;
import com.liferay.portal.kernel.portlet.configuration.icon.PortletConfigurationIcon;

import jakarta.portlet.PortletRequest;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/**
 * @author Jaime León Rosado
 */
@Component(service = PortletConfigurationIcon.class)
public class ImportPortletConfigurationIcon
	extends BaseExportImportPortletConfigurationIcon {

	@Override
	public String getIconCssClass() {
		return "import";
	}

	@Override
	public String getMessage(PortletRequest portletRequest) {
		return _language.get(getLocale(portletRequest), "import");
	}

	@Override
	public boolean hasSeparator() {
		return true;
	}

	@Override
	protected String getMVCPath() {
		return "/revamp/import/view_import.jsp";
	}

	@Reference
	private Language _language;

}