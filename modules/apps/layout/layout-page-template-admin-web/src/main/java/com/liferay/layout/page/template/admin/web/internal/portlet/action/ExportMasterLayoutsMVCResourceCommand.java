/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.layout.page.template.admin.web.internal.portlet.action;

import com.liferay.layout.page.template.admin.constants.LayoutPageTemplateAdminPortletKeys;
import com.liferay.layout.page.template.constants.LayoutPageTemplateEntryTypeConstants;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCResourceCommand;

import org.osgi.service.component.annotations.Component;

/**
 * @author Rubén Pulido
 */
@Component(
	property = {
		"jakarta.portlet.name=" + LayoutPageTemplateAdminPortletKeys.LAYOUT_PAGE_TEMPLATES,
		"mvc.command.name=/layout_page_template_admin/export_master_layouts"
	},
	service = MVCResourceCommand.class
)
public class ExportMasterLayoutsMVCResourceCommand
	extends BaseExportLayoutPageTemplateEntriesMVCResourceCommand {

	@Override
	protected String getFileNamePrefix() {
		return "master-pages-";
	}

	@Override
	protected int getLayoutPageTemplateEntryType() {
		return LayoutPageTemplateEntryTypeConstants.MASTER_LAYOUT;
	}

	@Override
	protected String getSingleEntryFileNamePrefix() {
		return "master-page-";
	}

}