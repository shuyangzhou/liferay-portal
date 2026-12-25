/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.web.internal.servlet.taglib;

import com.liferay.portal.kernel.change.tracking.CTRequiredModelException;
import com.liferay.portal.kernel.servlet.taglib.DynamicInclude;

import java.util.Locale;

import org.osgi.service.component.annotations.Component;

/**
 * @author Pei-Jung Lan
 */
@Component(
	property = "dynamic.include.key=/html/common/themes/bottom.jsp#post",
	service = DynamicInclude.class
)
public class CTRequiredModelExceptionDynamicInclude
	extends BaseCTExceptionDynamicInclude {

	@Override
	protected Class<?> getExceptionClass() {
		return CTRequiredModelException.class;
	}

	@Override
	protected String getMessage(Locale locale) {
		return language.get(
			locale,
			"item-cannot-be-deleted-because-it-is-being-modified-in-one-or-" +
				"more-publications");
	}

}