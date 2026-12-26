/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.dynamic.data.mapping.web.internal.search;

import com.liferay.portal.kernel.dao.search.DisplayTerms;
import com.liferay.portal.kernel.util.ParamUtil;

import jakarta.portlet.PortletRequest;

/**
 * @author Eduardo Lundgren
 */
public class TemplateDisplayTerms extends DisplayTerms {

	public static final String TYPE = "type";

	public TemplateDisplayTerms(PortletRequest portletRequest) {
		super(portletRequest);

		type = ParamUtil.getString(portletRequest, TYPE);
	}

	public String getType() {
		return type;
	}

	protected String type;

}