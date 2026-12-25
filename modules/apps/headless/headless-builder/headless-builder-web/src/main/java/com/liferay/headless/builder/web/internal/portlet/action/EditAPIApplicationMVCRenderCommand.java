/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.headless.builder.web.internal.portlet.action;

import com.liferay.headless.builder.web.internal.constants.HeadlessBuilderPortletKeys;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;

import jakarta.portlet.RenderRequest;
import jakarta.portlet.RenderResponse;

import org.osgi.service.component.annotations.Component;

/**
 * @author Carlos Montenegro
 */
@Component(
	property = {
		"jakarta.portlet.name=" + HeadlessBuilderPortletKeys.HEADLESS_BUILDER,
		"mvc.command.name=/headless_builder/edit_api_application"
	},
	service = MVCRenderCommand.class
)
public class EditAPIApplicationMVCRenderCommand implements MVCRenderCommand {

	@Override
	public String render(
		RenderRequest renderRequest, RenderResponse renderResponse) {

		return "/headless_builder/edit_api_application.jsp";
	}

}