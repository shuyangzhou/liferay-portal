/**
 * SPDX-FileCopyrightText: (c) 2025 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.osb.patcher.web.internal.portlet.action;

import com.liferay.osb.patcher.constants.PatcherPortletKeys;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;

import org.osgi.service.component.annotations.Component;

/**
 * @author Eudaldo Alonso
 */
@Component(
	property = {
		"jakarta.portlet.name=" + PatcherPortletKeys.PATCHER,
		"mvc.command.name=/patcher/index_project_versions"
	},
	service = MVCRenderCommand.class
)
public class IndexProjectVersionsMVCRenderCommand
	extends BaseIndexMVCRenderCommand {

	@Override
	protected String getController() {
		return "PROJECT_VERSIONS";
	}

	@Override
	protected String getPath() {
		return "/osb_patcher/views/project_versions/index.jsp";
	}

}