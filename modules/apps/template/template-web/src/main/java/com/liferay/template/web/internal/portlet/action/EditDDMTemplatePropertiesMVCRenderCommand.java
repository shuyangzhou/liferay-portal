/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.template.web.internal.portlet.action;

import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;
import com.liferay.template.constants.TemplatePortletKeys;

import java.util.Objects;

import org.osgi.service.component.annotations.Component;

/**
 * @author Lourdes Fernández Besada
 */
@Component(
	configurationPid = "com.liferay.dynamic.data.mapping.configuration.DDMWebConfiguration",
	property = {
		"jakarta.portlet.name=" + TemplatePortletKeys.TEMPLATE,
		"mvc.command.name=/template/edit_ddm_template_properties"
	},
	service = MVCRenderCommand.class
)
public class EditDDMTemplatePropertiesMVCRenderCommand
	extends BaseEditDDMTemplateMVCRenderCommand {

	@Override
	protected String getJSPPath(String tabs1) {
		if (Objects.equals(tabs1, "widget-templates")) {
			return "/ddm_template/edit_widget_template_properties.jsp";
		}

		return "/ddm_template/edit_information_template_properties.jsp";
	}

}