/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.document.library.web.internal.portlet.action;

import com.liferay.document.library.constants.DLPortletKeys;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;

import org.osgi.service.component.annotations.Component;

/**
 * @author Gergely Szalay
 */
@Component(
	property = {
		"jakarta.portlet.name=" + DLPortletKeys.DOCUMENT_LIBRARY_ADMIN,
		"mvc.command.name=/document_library/view_file_entry_usages"
	},
	service = MVCRenderCommand.class
)
public class ViewFileEntryUsagesMVCRenderCommand
	extends BaseFileEntryMVCRenderCommand {

	@Override
	protected String getPath() {
		return "/document_library/view_file_entry_usages.jsp";
	}

}