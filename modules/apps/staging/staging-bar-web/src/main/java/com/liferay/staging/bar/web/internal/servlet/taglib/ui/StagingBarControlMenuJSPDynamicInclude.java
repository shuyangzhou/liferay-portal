/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.staging.bar.web.internal.servlet.taglib.ui;

import com.liferay.portal.kernel.servlet.taglib.BaseJSPDynamicInclude;
import com.liferay.portal.kernel.servlet.taglib.DynamicInclude;
import com.liferay.staging.bar.web.internal.util.StagingBarControlMenuUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.osgi.service.component.annotations.Component;

/**
 * @author Chema Balsas
 */
@Component(
	property = "dynamic.include.key=com.liferay.product.navigation.taglib#/page.jsp#post",
	service = DynamicInclude.class
)
public class StagingBarControlMenuJSPDynamicInclude
	extends BaseJSPDynamicInclude {

	@Override
	public void include(
			HttpServletRequest httpServletRequest,
			HttpServletResponse httpServletResponse, String key)
		throws IOException {

		if (!StagingBarControlMenuUtil.isShow(httpServletRequest)) {
			return;
		}

		super.include(httpServletRequest, httpServletResponse, key);
	}

	@Override
	protected String getJspPath() {
		return "/dynamic_include/entry.jsp";
	}

}