/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.application.list.taglib.servlet.taglib;

import com.liferay.application.list.taglib.internal.servlet.ServletContextUtil;
import com.liferay.application.list.taglib.internal.util.PanelCategoryUtil;
import com.liferay.portal.kernel.model.Group;
import com.liferay.taglib.util.IncludeTag;

import jakarta.servlet.jsp.PageContext;

/**
 * @author Adolfo Pérez
 */
public class BasePanelTag extends IncludeTag {

	public Group getGroup() {
		return PanelCategoryUtil.getGroup(getRequest());
	}

	@Override
	public void setPageContext(PageContext pageContext) {
		super.setPageContext(pageContext);

		setServletContext(ServletContextUtil.getServletContext());
	}

}