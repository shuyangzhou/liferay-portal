/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.analytics.reports.web.internal.util;

import com.liferay.analytics.reports.info.item.ClassNameClassPKInfoItemIdentifier;
import com.liferay.info.item.ClassPKInfoItemIdentifier;
import com.liferay.info.item.InfoItemReference;
import com.liferay.portal.kernel.model.Layout;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.ParamUtil;
import com.liferay.portal.kernel.util.Validator;
import com.liferay.portal.kernel.util.WebKeys;

import jakarta.portlet.BaseURL;

import jakarta.servlet.http.HttpServletRequest;

/**
 * @author Shuyang Zhou
 */
public class InfoItemReferenceUtil {

	public static long getClassPK(HttpServletRequest httpServletRequest) {
		long classPK = ParamUtil.getLong(httpServletRequest, "classPK");

		if (classPK == 0) {
			ThemeDisplay themeDisplay =
				(ThemeDisplay)httpServletRequest.getAttribute(
					WebKeys.THEME_DISPLAY);

			return themeDisplay.getPlid();
		}

		return classPK;
	}

	public static InfoItemReference getInfoItemReference(
		HttpServletRequest httpServletRequest) {

		String className = ParamUtil.getString(httpServletRequest, "className");

		if (Validator.isNull(className)) {
			className = Layout.class.getName();
		}

		String classTypeName = ParamUtil.getString(
			httpServletRequest, "classTypeName");

		if (Validator.isNull(classTypeName)) {
			return new InfoItemReference(
				className, getClassPK(httpServletRequest));
		}

		return new InfoItemReference(
			className,
			new ClassNameClassPKInfoItemIdentifier(
				classTypeName, getClassPK(httpServletRequest)));
	}

	public static <T extends BaseURL> T setParameters(
		T baseURL, InfoItemReference infoItemReference) {

		baseURL.setParameter("className", infoItemReference.getClassName());

		if (infoItemReference.getInfoItemIdentifier() instanceof
				ClassNameClassPKInfoItemIdentifier
					classNameClassPKInfoItemIdentifier) {

			baseURL.setParameter(
				"classPK",
				String.valueOf(
					classNameClassPKInfoItemIdentifier.getClassPK()));
			baseURL.setParameter(
				"classTypeName",
				classNameClassPKInfoItemIdentifier.getClassName());
		}
		else if (infoItemReference.getInfoItemIdentifier() instanceof
					ClassPKInfoItemIdentifier classPKInfoItemIdentifier) {

			baseURL.setParameter(
				"classPK",
				String.valueOf(classPKInfoItemIdentifier.getClassPK()));
		}

		return baseURL;
	}

}